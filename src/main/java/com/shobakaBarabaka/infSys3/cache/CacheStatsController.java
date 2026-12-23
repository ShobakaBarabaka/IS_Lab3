package com.shobakaBarabaka.infSys3.cache;

import com.shobakaBarabaka.infSys3.model.BookCreature;
import com.shobakaBarabaka.infSys3.model.MagicCity;
import com.shobakaBarabaka.infSys3.model.Ring;
import org.hibernate.stat.CacheRegionStatistics;
import org.hibernate.stat.Statistics;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/cache-stats")
public class CacheStatsController {

    private final CacheStatsControl control;

    public CacheStatsController(CacheStatsControl control) {
        this.control = control;
    }

    @GetMapping
    public Map<String, Object> status() {
        return snapshot();
    }

    @PostMapping
    public Map<String, Object> toggle(@RequestParam boolean enabled) {
        control.setEnabled(enabled);
        return snapshot();
    }

    private Map<String, Object> snapshot() {
        Statistics s = control.statistics();
        long hits = s.getSecondLevelCacheHitCount();
        long misses = s.getSecondLevelCacheMissCount();

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("enabled", control.isEnabled());
        result.put("hits", hits);
        result.put("misses", misses);
        result.put("puts", s.getSecondLevelCachePutCount());
        result.put("hitRatio", hits + misses == 0 ? 0.0 : (double) hits / (hits + misses));

        Map<String, Object> regions = new LinkedHashMap<>();
        for (Class<?> type : List.of(Ring.class, MagicCity.class, BookCreature.class)) {
            try {
                CacheRegionStatistics r = s.getCacheRegionStatistics(type.getName());
                regions.put(type.getSimpleName(), Map.of(
                        "hits", r.getHitCount(), "misses", r.getMissCount(), "puts", r.getPutCount()));
            } catch (RuntimeException ignored) {
            }
        }
        result.put("regions", regions);
        return result;
    }
}