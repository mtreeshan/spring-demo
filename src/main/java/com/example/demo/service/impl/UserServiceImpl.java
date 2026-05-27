package com.example.demo.service.impl;

import com.example.demo.entity.User;
import com.example.demo.mapper.UserMapper;
import com.example.demo.service.RedisService;
import com.example.demo.service.UserService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
public class UserServiceImpl implements UserService {
    
    private final UserMapper userMapper;
    private final RedisService redisService;
    private final ObjectMapper objectMapper;
    

    private static final String USER_CACHE_KEY_PREFIX = "user:";
    private static final long USER_CACHE_EXPIRE_MINUTES = 30;
    
    @Autowired
    public UserServiceImpl(UserMapper userMapper, RedisService redisService, ObjectMapper objectMapper) {
        this.userMapper = userMapper;
        this.redisService = redisService;
        this.objectMapper = objectMapper;
    }
    
    @Override
    public User getUserById(Long id) {
        log.info("查询用户，ID: {}", id);
        String cacheKey = USER_CACHE_KEY_PREFIX + id;
        String cachedUser = redisService.getString(cacheKey);
        if (cachedUser != null) {
            log.info("缓存命中 - ID: {}", id);
            try {
                return objectMapper.readValue(cachedUser, User.class);
            } catch (JsonProcessingException e) {
                log.error("缓存数据反序列化失败", e);
                redisService.unlock(cacheKey);
            }
        }

        log.info("缓存未命中，查询数据库 - ID: {}", id);
        User user = userMapper.selectById(id);
        if (user != null) {
            cacheUser(user);
        }
        
        return user;
    }
    
    /**
     * 将用户信息缓存到Redis
     */
    private void cacheUser(User user) {
        try {
            String cacheKey = USER_CACHE_KEY_PREFIX + user.getId();
            String userJson = objectMapper.writeValueAsString(user);
            redisService.setStringWithExpire(cacheKey, userJson, USER_CACHE_EXPIRE_MINUTES, TimeUnit.MINUTES);
            log.info("用户信息已缓存 - ID: {}, 过期时间: {}分钟", user.getId(), USER_CACHE_EXPIRE_MINUTES);
        } catch (JsonProcessingException e) {
            log.error("缓存用户信息失败", e);
        }
    }
    
    @Override
    public List<User> getAllUsers() {
        log.info("查询所有用户");
        return userMapper.selectAll();
    }
    

    @Override
    @Transactional(rollbackFor = Exception.class)
    public User createUser(User user) {
        log.info("创建用户: {}", user.getUsername());
        // 设置创建时间
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        // 插入用户
        userMapper.insert(user);
        // 创建成功后，预热缓存
        if (user.getId() != null) {
            cacheUser(user);
            log.info("用户创建成功，已预热缓存 - ID: {}", user.getId());
        }
        return user;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public User updateUser(User user) {
        log.info("更新用户，ID: {}", user.getId());
        user.setUpdateTime(LocalDateTime.now());
        userMapper.update(user);
        invalidateUserCache(user.getId());
        log.info("用户更新成功，已删除缓存 - ID: {}", user.getId());
        
        return userMapper.selectById(user.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteUser(Long id) {
        log.info("删除用户，ID: {}", id);
        
        boolean success = userMapper.deleteById(id) > 0;
        
        if (success) {
            invalidateUserCache(id);
            log.info("用户删除成功，已删除缓存 - ID: {}", id);
        }
        
        return success;
    }
    
    /**
     * 使指定用户的缓存失效
     */
    private void invalidateUserCache(Long userId) {
        String cacheKey = USER_CACHE_KEY_PREFIX + userId;
        redisService.unlock(cacheKey);
    }

    @Transactional(rollbackFor = Exception.class)
    public void batchCreateUsers(List<User> users) {
        log.info("批量创建用户，数量: {}", users.size());
        
        for (User user : users) {
            user.setCreateTime(LocalDateTime.now());
            user.setUpdateTime(LocalDateTime.now());
            userMapper.insert(user);

        }
        
        log.info("批量创建用户成功");
    }
}
