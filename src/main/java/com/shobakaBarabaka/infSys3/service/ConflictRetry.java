package com.shobakaBarabaka.infSys3.service;

import com.shobakaBarabaka.infSys3.exception.ConcurrencyErrors;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Supplier;

@Component
public class ConflictRetry {

    private static final int MAX_ATTEMPTS = 4;

    public <T> T run(Supplier<T> action) {
        for (int attempt = 1; ; attempt++) {
            try {
                return action.get();
            } catch (RuntimeException e) {
                if (!ConcurrencyErrors.isConflict(e) || attempt >= MAX_ATTEMPTS) {
                    throw e;
                }
                pause(attempt);
            }
        }
    }

    private void pause(int attempt) {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextLong(10L * attempt, 40L * attempt));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Повтор операции прерван", e);
        }
    }
}