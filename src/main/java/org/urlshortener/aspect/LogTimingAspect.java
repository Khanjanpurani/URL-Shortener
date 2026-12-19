package org.urlshortener.aspect;


import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LogTimingAspect {

    private static final Logger _log = LoggerFactory.getLogger(LogTimingAspect.class);

    @Around("@annotation(org.urlshortener.annotation.LogExecutionTiming)")
    public Object logMethodTime(ProceedingJoinPoint proceedingJoinPoint) throws Throwable {
        String methodName = proceedingJoinPoint.getSignature().toShortString();
        long startTime = System.nanoTime();
        _log.info("entering in method {} at time {}",methodName,startTime);
        try {
           return proceedingJoinPoint.proceed();
        }finally {
            double executionTimeMs = (System.nanoTime() - startTime)/1_000_000.0;
            _log.info("END: {} | Execution Time: {} ms",
                    methodName,
                    String.format("%.3f", executionTimeMs));
        }
    }
}
