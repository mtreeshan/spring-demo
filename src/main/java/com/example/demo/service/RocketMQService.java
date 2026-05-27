package com.example.demo.service;

import com.example.demo.entity.UserMessage;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * RocketMQ生产者服务
 */
@Slf4j
@Service
public class RocketMQService {
    
    @Autowired
    private RocketMQTemplate rocketMQTemplate;
    
    /**
     * 发送消息
     */
    public void sendMessage(String topic, UserMessage message) {
        log.info("发送RocketMQ消息 - Topic: {}, 消息: {}", topic, message);
        rocketMQTemplate.convertAndSend(topic, message);
        log.info("消息发送成功");
    }
    
    /**
     * 发送带Tag的消息
     */
    public void sendMessageWithTag(String topic, String tag, UserMessage message) {
        String destination = topic + ":" + tag;
        log.info("发送RocketMQ消息 - Destination: {}, 消息: {}", destination, message);
        rocketMQTemplate.convertAndSend(destination, message);
        log.info("消息发送成功");
    }
}
