package com.library.auth.logging;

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
public class LoggingAuthAspect {

    @Before("execution(* com.library.auth.service..*(..))")
    public void logBefore(JoinPoint joinPoint) {
        log.info(" [AUTH] Вызов метода: {} с аргументами {}", joinPoint.getSignature().toShortString(), joinPoint.getArgs());
    }

    @AfterReturning(pointcut = "execution(* com.library.auth.service..*(..))", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        log.info(" [AUTH] Метод {} успешно выполнен. Результат: {}", joinPoint.getSignature().toShortString(), result);
    }

    @AfterThrowing(pointcut = "execution(* com.library.auth.service..*(..))", throwing = "error")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable error) {
        log.error(" [AUTH] Ошибка в методе {}: {}", joinPoint.getSignature().toShortString(), error.getMessage());
    }
}
