package com.shobakaBarabaka.infSys3.exception;

import com.shobakaBarabaka.infSys3.dto.ImportError;
import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.stream.Collectors;

@Getter
public class ImportValidationException extends RuntimeException {

    private final List<ImportError> errors;

    @Setter
    private Long operationId;

    public ImportValidationException(List<ImportError> errors) {
        super("Файл содержит ошибки");
        this.errors = List.copyOf(errors);
    }

    public static ImportValidationException file(String message) {
        return new ImportValidationException(List.of(new ImportError(0, "file", message)));
    }

    public String summary() {
        String text = errors.stream()
                .limit(5)
                .map(e -> e.row() == 0
                        ? e.message()
                        : "запись " + e.row() + ", " + e.field() + ": " + e.message())
                .collect(Collectors.joining("; "));
        return errors.size() > 5 ? text + " (и ещё " + (errors.size() - 5) + ")" : text;
    }
}
