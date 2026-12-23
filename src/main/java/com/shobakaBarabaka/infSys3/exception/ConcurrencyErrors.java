package com.shobakaBarabaka.infSys3.exception;

import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.PessimisticLockException;
import org.hibernate.StaleStateException;
import org.springframework.dao.ConcurrencyFailureException;

import java.sql.SQLException;

public final class ConcurrencyErrors {

    private ConcurrencyErrors() {}

    public static boolean isConflict(Throwable error) {
        int depth = 0;
        for (Throwable t = error; t != null && depth < 20; t = t.getCause(), depth++) {
            if (t instanceof ConcurrencyFailureException
                    || t instanceof OptimisticLockException
                    || t instanceof PessimisticLockException
                    || t instanceof StaleStateException) {
                return true;
            }
            if (t instanceof SQLException sql) {
                String state = sql.getSQLState();
                if ("40001".equals(state) || "40P01".equals(state)) {
                    return true;
                }
            }
        }
        return false;
    }
}