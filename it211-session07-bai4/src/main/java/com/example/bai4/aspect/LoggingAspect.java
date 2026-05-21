package com.example.bai4.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Component
@Aspect
public class LoggingAspect {
    @AfterThrowing("execution(* com.example.bai4.service.ProductService.*(..))")
    public void log(JoinPoint joinPoint) {
        System.out.println("Đang tiến hành ghi log");
    }
}
