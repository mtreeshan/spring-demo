package com.example.demo.mq;

import com.example.demo.entity.UserMessage;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Service;

/**
 * RocketMQ消费者
 */
@Slf4j
@Service
@RocketMQMessageListener(
    topic = "default_topic",
    consumerGroup = "user-consumer-group"
)
public class UserConsumer implements RocketMQListener<UserMessage> {
    /**
     * 消费消息
     */
    @Override
    public void onMessage(UserMessage message) {
        log.info("===== 接收到RocketMQ消息 =====");
        log.info("用户ID: {}", message.getUserId());
        log.info("用户名: {}", message.getUsername());
        log.info("操作: {}", message.getAction());
        log.info("消息内容: {}", message.getMessage());
        log.info("===== 消息消费完成 =====");
    }
}
