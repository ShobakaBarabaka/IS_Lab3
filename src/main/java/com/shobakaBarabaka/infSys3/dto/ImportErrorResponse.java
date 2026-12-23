package com.shobakaBarabaka.infSys3.dto;

import java.time.Instant;
import java.util.List;

public record ImportErrorResponse(
        int status,
        String message,
        List<ImportError> errors,
        Long operationId,
        Instant timestamp
) {}
