package com.example.UnifiedAPI.config;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    @Around("execution(* com.example.UnifiedAPI.service.*.*(..))")
    public Object logServiceMethods(ProceedingJoinPoint joinPoint) throws Throwable
    {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();

        log.info("-> {}.{}() called",className,methodName);

        long startTime = System.currentTimeMillis();

        try {
            Object result = joinPoint.proceed();
            long duration = System.currentTimeMillis()-startTime;
            log.info("->{}.{}() completed in {} ms",className,methodName,duration);
            return result ;
        }
        catch(Exception e)
        {
            long duration = System.currentTimeMillis()-startTime ;
            log.error("x {}.{}() failed in {}ms : {}",className,methodName,duration,e.getMessage());
            throw e ;
        }
    }
}
