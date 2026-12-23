package com.shobakaBarabaka.infSys3.fault;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class FaultInjector {

    private volatile FaultPoint point;

    public FaultInjector(@Value("${app.fault.point:NONE}") FaultPoint initial) {
        this.point = initial;
    }

    public void hit(FaultPoint where) {
        if (where != FaultPoint.NONE && point == where) {
            throw new IllegalStateException("Внедрённый сбой в точке " + where);
        }
    }

    public FaultPoint current() {
        return point;
    }

    public void set(FaultPoint point) {
        this.point = point;
    }
}