package com.shobakaBarabaka.infSys3.storage;

import com.shobakaBarabaka.infSys3.model.FileState;
import com.shobakaBarabaka.infSys3.model.ImportStatus;
import com.shobakaBarabaka.infSys3.service.ImportHistoryService;
import com.shobakaBarabaka.infSys3.service.OperationState;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.ZonedDateTime;
import java.util.Optional;


@Slf4j
@Service
public class ImportRecoveryService {

    private final ImportHistoryService history;
    private final FileStorage storage;
    private final Duration commitGrace;
    private final Duration orphanGrace;
    private final Duration stuckTimeout;

    public ImportRecoveryService(
            ImportHistoryService history,
            FileStorage storage,
            @Value("${app.import.recovery.commit-grace-ms:10000}") long commitGraceMs,
            @Value("${app.import.recovery.orphan-grace-ms:60000}") long orphanGraceMs,
            @Value("${app.import.recovery.stuck-timeout-ms:120000}") long stuckTimeoutMs) {
        this.history = history;
        this.storage = storage;
        this.commitGrace = Duration.ofMillis(commitGraceMs);
        this.orphanGrace = Duration.ofMillis(orphanGraceMs);
        this.stuckTimeout = Duration.ofMillis(stuckTimeoutMs);
    }

    @Scheduled(fixedDelayString = "${app.import.recovery.interval-ms:15000}",
            initialDelayString = "${app.import.recovery.initial-delay-ms:20000}")
    public void recover() {
        step("зависшие операции", this::failStuckOperations);
        step("досрочный commit файлов", this::commitPendingFiles);
        step("очистка staging", this::sweepStaging);
    }

    private void failStuckOperations() {
        int n = history.failStuck(ZonedDateTime.now().minus(stuckTimeout));
        if (n > 0) log.warn("Восстановление: {} зависших операций помечено как FAILED", n);
    }

    private void commitPendingFiles() {
        for (Long id : history.pendingFileIds(ZonedDateTime.now().minus(commitGrace))) {
            try {
                storage.commit(id);
                history.markFileStored(id);
                log.info("Восстановление: зафиксирован файл операции {}", id);
            } catch (StorageUnavailableException e) {
                log.warn("Восстановление: хранилище недоступно, commit операции {} отложен", id);
                return;
            }
        }
    }

    private void sweepStaging() {
        ZonedDateTime threshold = ZonedDateTime.now().minus(orphanGrace);
        for (FileStorage.StagedFile f : storage.listStaged()) {
            if (f.lastModified().isAfter(threshold.toInstant())) continue; // возможно, импорт ещё идёт
            Optional<OperationState> state = history.findState(f.operationId());
            if (shouldAbort(state)) {
                storage.abort(f.operationId());
                log.info("Восстановление: удалён staging-файл операции {}", f.operationId());
            }
        }
    }

    private static boolean shouldAbort(Optional<OperationState> state) {
        if (state.isEmpty()) return true;
        OperationState s = state.get();
        return s.status() == ImportStatus.FAILED
                || (s.status() == ImportStatus.SUCCESS && s.fileState() == FileState.STORED);
    }

    private void step(String name, Runnable action) {
        try {
            action.run();
        } catch (RuntimeException e) {
            log.warn("Восстановление, шаг «{}»: {}", name, e.toString());
        }
    }
}