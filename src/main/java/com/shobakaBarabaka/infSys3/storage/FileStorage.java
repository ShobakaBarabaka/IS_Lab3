package com.shobakaBarabaka.infSys3.storage;

import java.time.Instant;
import java.util.List;


public interface FileStorage {

    record StagedFile(long operationId, Instant lastModified) {}

    void putStaged(long operationId, byte[] content);

    void commit(long operationId);

    void abort(long operationId);

    byte[] readCommitted(long operationId);

    List<StagedFile> listStaged();
}
