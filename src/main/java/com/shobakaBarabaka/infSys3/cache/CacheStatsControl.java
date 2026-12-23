package com.shobakaBarabaka.infSys3.cache;

import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicBoolean;

@Component
public class CacheStatsControl {

    private final Statistics statistics;
    private final AtomicBoolean enabled = new AtomicBoolean();

    public CacheStatsControl(EntityManagerFactory emf,
                             @Value("${app.cache-stats.enabled:false}") boolean initial) {
        this.statistics = emf.unwrap(SessionFactory.class).getStatistics();
        setEnabled(initial);
    }

    public boolean isEnabled() {
        return enabled.get();
    }

    public void setEnabled(boolean value) {
        if (value && !enabled.get()) {
            statistics.clear();
        }
        statistics.setStatisticsEnabled(value);
        enabled.set(value);
    }

    public Statistics statistics() {
        return statistics;
    }
}