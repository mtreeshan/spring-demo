package com.example.demo.entity;

import lombok.Data;
import java.io.Serializable;

/**
 * 用户消息实体 - 用于RocketMQ消息传递
 */
@Data
public class UserMessage implements Serializable {
    private Long userId;
    private String username;
    private String action; // 如：CREATE, UPDATE, DELETE
    private String message;
}
