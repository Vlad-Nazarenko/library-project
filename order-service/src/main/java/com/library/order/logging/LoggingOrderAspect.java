package com.library.order.logging;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class LoggingOrderAspect {

    @Before("execution(* com.library.order.service..*(..))")
    public void logBefore(JoinPoint joinPoint) {
        log.info(" [ORDER] Вызов метода: {} с аргументами {}", joinPoint.getSignature().toShortString(), joinPoint.getArgs());
    }

    @AfterReturning(pointcut = "execution(* com.library.order.service..*(..))", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        log.info(" [ORDER] Метод {} успешно выполнен. Результат: {}", joinPoint.getSignature().toShortString(), result);
    }

    @AfterThrowing(pointcut = "execution(* com.library.order.service..*(..))", throwing = "error")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable error) {
        log.error(" [ORDER] Ошибка в методе {}: {}", joinPoint.getSignature().toShortString(), error.getMessage());
    }
}
