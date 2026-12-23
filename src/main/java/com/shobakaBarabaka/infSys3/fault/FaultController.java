package com.shobakaBarabaka.infSys3.fault;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;


@RestController
@RequestMapping("/api/admin/fault")
@ConditionalOnProperty(name = "app.fault.enabled", havingValue = "true")
public class FaultController {

    private final FaultInjector injector;

    public FaultController(FaultInjector injector) {
        this.injector = injector;
    }

    @GetMapping
    public Map<String, Object> get() {
        return Map.of("point", injector.current());
    }

    @PostMapping
    public Map<String, Object> set(@RequestParam FaultPoint point) {
        injector.set(point);
        return Map.of("point", injector.current());
    }
}