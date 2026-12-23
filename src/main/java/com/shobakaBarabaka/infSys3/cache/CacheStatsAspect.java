package com.shobakaBarabaka.infSys3.cache;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.hibernate.stat.Statistics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class CacheStatsAspect {

    private static final Logger STATS = LoggerFactory.getLogger("l2cache.stats");

    private final CacheStatsControl control;

    public CacheStatsAspect(CacheStatsControl control) {
        this.control = control;
    }

    @Around("within(com.shobakaBarabaka.infSys3.service..*) && execution(public * *(..))")
    public Object logCacheUsage(ProceedingJoinPoint pjp) throws Throwable {
        if (!control.isEnabled()) {
            return pjp.proceed();
        }
        Statistics s = control.statistics();
        long hits = s.getSecondLevelCacheHitCount();
        long misses = s.getSecondLevelCacheMissCount();
        long puts = s.getSecondLevelCachePutCount();
        try {
            return pjp.proceed();
        } finally {
            STATS.info("L2 cache | {}.{} | hits=+{} misses=+{} puts=+{} | total hits={} misses={}",
                    pjp.getSignature().getDeclaringType().getSimpleName(),
                    pjp.getSignature().getName(),
                    s.getSecondLevelCacheHitCount() - hits,
                    s.getSecondLevelCacheMissCount() - misses,
                    s.getSecondLevelCachePutCount() - puts,
                    s.getSecondLevelCacheHitCount(),
                    s.getSecondLevelCacheMissCount());
        }
    }
}