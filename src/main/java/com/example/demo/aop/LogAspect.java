package com.example.demo.aop;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

/**
 * AOP切面类
 */
@Slf4j
@Aspect
@Component
public class LogAspect {

    @Pointcut("execution(* com.example.demo.controller.*.*(..))")
    public void controllerPointcut() {
    }
    
    /**
     * 前置通知：在方法执行前执行
     */
    @Before("controllerPointcut()")
    public void beforeMethod() {
        log.info("===== 前置通知：方法执行前 =====");
    }
    
    /**
     * 后置通知：在方法执行后执行
     */
    @After("controllerPointcut()")
    public void afterMethod() {
        log.info("===== 后置通知：方法执行后 =====");
    }
    
    /**
     * 环绕通知：在方法执行前后都可以执行
     */
    @Around("controllerPointcut()")
    public Object aroundMethod(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        
        // 获取方法名
        String methodName = joinPoint.getSignature().getName();
        log.info("环绕通知 - 方法开始执行: {}, 参数: {}", methodName, joinPoint.getArgs());
        
        try {
            // 执行目标方法
            Object result = joinPoint.proceed();
            
            long endTime = System.currentTimeMillis();
            log.info("环绕通知 - 方法执行完成: {}, 耗时: {}ms", methodName, (endTime - startTime));
            
            return result;
        } catch (Throwable e) {
            log.error("环绕通知 - 方法执行异常: {}, 异常信息: {}", methodName, e.getMessage());
            throw e;
        }
    }
}
