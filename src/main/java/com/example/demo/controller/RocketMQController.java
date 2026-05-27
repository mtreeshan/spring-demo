package com.example.demo.controller;

import com.example.demo.entity.UserMessage;
import com.example.demo.service.RocketMQService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * RocketMQ控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/mq")
public class RocketMQController {
    
    @Autowired
    private RocketMQService rocketMQService;
    
    /**
     * 发送消息
     */
    @PostMapping("/send")
    public ResponseEntity<Map<String, Object>> sendMessage(@RequestBody UserMessage message) {
        log.info("接收到发送消息请求");
        rocketMQService.sendMessage("default_topic", message);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "消息发送成功");
        return ResponseEntity.ok(result);
    }
    
    /**
     * 发送带Tag的消息
     */
    @PostMapping("/send-with-tag")
    public ResponseEntity<Map<String, Object>> sendMessageWithTag(
            @RequestBody UserMessage message,
            @RequestParam String tag) {
        log.info("接收到发送带Tag消息请求, Tag: {}", tag);
        rocketMQService.sendMessageWithTag("default_topic", tag, message);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "消息发送成功");
        return ResponseEntity.ok(result);
    }
}
