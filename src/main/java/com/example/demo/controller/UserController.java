package com.example.demo.controller;

import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    
    @Autowired
    public UserController(UserService userService) {
        this.userService = userService;
    }
    
    /**
     * 查询所有用户 - GET请求
     */
    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        log.info("接收到查询所有用户请求");
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }
    
    /**
     * 根据ID查询用户 - GET请求
     */
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        log.info("接收到查询用户请求，ID: {}", id);
        User user = userService.getUserById(id);
        if (user != null) {
            return ResponseEntity.ok(user);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * 创建用户 - POST请求
     */
    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User user) {
        log.info("接收到创建用户请求: {}", user.getUsername());
        User createdUser = userService.createUser(user);
        return ResponseEntity.ok(createdUser);
    }
    
    /**
     * 更新用户 - PUT请求
     */
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User user) {
        log.info("接收到更新用户请求，ID: {}", id);
        user.setId(id);
        User updatedUser = userService.updateUser(user);
        return ResponseEntity.ok(updatedUser);
    }
    
    /**
     * 删除用户 - DELETE请求
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        log.info("接收到删除用户请求，ID: {}", id);
        boolean deleted = userService.deleteUser(id);
        if (deleted) {
            return ResponseEntity.noContent().build();
        } else {
            return ResponseEntity.notFound().build();
        }
    }
    
    /**
     * 批量创建用户
     */
    @PostMapping("/batch")
    public ResponseEntity<Map<String, Object>> batchCreateUsers(@RequestBody List<User> users) {
        log.info("接收到批量创建用户请求，数量: {}", users.size());
        try {
            userService.batchCreateUsers(users);
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("message", "批量创建成功");
            result.put("count", users.size());
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("批量创建用户失败", e);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "批量创建失败：" + e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }
}
