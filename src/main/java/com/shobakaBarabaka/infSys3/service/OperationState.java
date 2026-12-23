package com.shobakaBarabaka.infSys3.service;

import com.shobakaBarabaka.infSys3.model.FileState;
import com.shobakaBarabaka.infSys3.model.ImportStatus;

public record OperationState(ImportStatus status, FileState fileState, Integer importedCount) {}