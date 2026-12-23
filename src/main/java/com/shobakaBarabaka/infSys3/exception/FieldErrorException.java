package com.shobakaBarabaka.infSys3.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.Map;

@Getter
public class FieldErrorException extends RuntimeException {

    private final HttpStatus status;
    private final Map<String, String> fieldErrors;

    public FieldErrorException(HttpStatus status, Map<String, String> fieldErrors) {
        super(fieldErrors.values().stream().findFirst().orElse("Ошибка данных"));
        this.status = status;
        this.fieldErrors = fieldErrors;
    }

    public static FieldErrorException conflict(String field, String message) {
        return new FieldErrorException(HttpStatus.CONFLICT, Map.of(field, message));
    }

    public static FieldErrorException badRequest(String field, String message) {
        return new FieldErrorException(HttpStatus.BAD_REQUEST, Map.of(field, message));
    }
}
