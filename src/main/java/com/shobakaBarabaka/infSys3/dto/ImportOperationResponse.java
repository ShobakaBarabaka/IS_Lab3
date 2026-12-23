package com.shobakaBarabaka.infSys3.dto;

import com.shobakaBarabaka.infSys3.model.FileState;
import com.shobakaBarabaka.infSys3.model.ImportStatus;

import java.time.ZonedDateTime;

public record ImportOperationResponse(
        Long id,
        ImportStatus status,
        String username,
        Integer importedCount,
        String fileName,
        ZonedDateTime startedAt,
        ZonedDateTime finishedAt,
        String errorMessage,
        FileState fileState
) {}