package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * Redis服务
 */
@Service
public class RedisService {
    
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 获取缓存值
     */
    public String getString(String key) {
        return stringRedisTemplate.opsForValue().get(key);
    }
    
    /**
     * 设置带过期时间的缓存
     */
    public void setStringWithExpire(String key, String value, long timeout, TimeUnit unit) {
        stringRedisTemplate.opsForValue().set(key, value, timeout, unit);
    }
    
    /**
     * 删除缓存
     */
    public void delete(String key) {
        stringRedisTemplate.delete(key);
    }
    
    /**
     * 获取分布式锁
     */
    public boolean tryLock(String key, String value, long timeout, TimeUnit unit) {
        return Boolean.TRUE.equals(
            stringRedisTemplate.opsForValue().setIfAbsent(key, value, timeout, unit)
        );
    }
    
    /**
     * 释放分布式锁
     */
    public void unlock(String key) {
        stringRedisTemplate.delete(key);
    }
}
