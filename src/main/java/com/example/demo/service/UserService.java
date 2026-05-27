package com.example.demo.service;

import com.example.demo.entity.User;
import java.util.List;

/**
 * 用户服务接口
 */
public interface UserService {
    
    User getUserById(Long id);
    
    List<User> getAllUsers();
    
    User createUser(User user);
    
    User updateUser(User user);
    
    boolean deleteUser(Long id);
    
    /**
     * 批量创建用户（演示事务管理）
     */
    void batchCreateUsers(List<User> users);
}
