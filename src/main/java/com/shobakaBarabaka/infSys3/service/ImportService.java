package com.shobakaBarabaka.infSys3.service;

import com.shobakaBarabaka.infSys3.dto.ImportResultResponse;
import com.shobakaBarabaka.infSys3.exception.BadRequestException;
import com.shobakaBarabaka.infSys3.exception.ConcurrencyErrors;
import com.shobakaBarabaka.infSys3.exception.ImportValidationException;
import com.shobakaBarabaka.infSys3.fault.FaultInjector;
import com.shobakaBarabaka.infSys3.fault.FaultPoint;
import com.shobakaBarabaka.infSys3.model.ImportStatus;
import com.shobakaBarabaka.infSys3.storage.FileStorage;
import com.shobakaBarabaka.infSys3.storage.StorageUnavailableException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Optional;


@Slf4j
@Service
@RequiredArgsConstructor
public class ImportService {

    private static final long MAX_BYTES = 5L * 1024 * 1024;

    private final ImportExecutor executor;
    private final ImportHistoryService history;
    private final ConflictRetry retry;
    private final FileStorage storage;
    private final FaultInjector faults;
    public record StoredFile(String fileName, byte[] content) {}

    public ImportResultResponse importFile(MultipartFile file, String username) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Файл не выбран или пуст");
        }
        if (file.getSize() > MAX_BYTES) {
            throw new BadRequestException("Файл слишком большой (не более 5 МБ)");
        }
        byte[] content;
        try {
            content = file.getBytes();
        } catch (IOException e) {
            throw new BadRequestException("Не удалось прочитать файл");
        }

        Long operationId = history.start(username, file.getOriginalFilename());

        int count;
        try {
            storage.putStaged(operationId, content);
            faults.hit(FaultPoint.AFTER_STAGE);
            count = retry.run(() -> executor.run(operationId, content));
        } catch (ImportValidationException e) {
            abortQuietly(operationId);
            finishFailed(operationId, e.summary());
            e.setOperationId(operationId);
            throw e;
        } catch (StorageUnavailableException e) {
            finishFailed(operationId, "Файловое хранилище недоступно, импорт отменён");
            throw e;
        } catch (RuntimeException e) {
            Optional<OperationState> state = readState(operationId);
            if (state.isPresent() && state.get().status() == ImportStatus.SUCCESS) {
                log.warn("Операция {}: БД зафиксировала импорт, несмотря на ошибку {}", operationId, e.toString());
                completeFile(operationId);
                return new ImportResultResponse(operationId, state.get().importedCount());
            }
            if (state.isPresent() || e instanceof CannotCreateTransactionException) {
                abortQuietly(operationId);
            }
            String reason = ConcurrencyErrors.isConflict(e)
                    ? "Конфликт одновременных изменений, повторите импорт"
                    : "Внутренняя ошибка при импорте";
            finishFailed(operationId, reason);
            throw e;
        }

        completeFile(operationId);
        return new ImportResultResponse(operationId, count);
    }

    public StoredFile download(Long operationId, String username, boolean admin) {
        ImportHistoryService.DownloadRef ref = history.fileForDownload(operationId, username, admin);
        byte[] content = storage.readCommitted(ref.id());
        String name = ref.fileName() != null ? ref.fileName() : "import-" + ref.id() + ".json";
        return new StoredFile(name, content);
    }

    private void completeFile(Long operationId) {
        try {
            faults.hit(FaultPoint.AFTER_DB_COMMIT);
            storage.commit(operationId);
            history.markFileStored(operationId);
        } catch (RuntimeException e) {
            log.warn("Операция {}: фаза commit файла не завершена, её доведёт восстановление: {}",
                    operationId, e.toString());
        }
    }

    private void abortQuietly(Long operationId) {
        try {
            storage.abort(operationId);
        } catch (RuntimeException e) {
            log.warn("Операция {}: staging-файл не удалён, его уберёт восстановление: {}",
                    operationId, e.toString());
        }
    }


    private void finishFailed(Long operationId, String reason) {
        try {
            history.finish(operationId, ImportStatus.FAILED, null, reason);
        } catch (RuntimeException e) {
            log.warn("Операция {}: не удалось записать FAILED, её закроет восстановление: {}",
                    operationId, e.toString());
        }
    }

    private Optional<OperationState> readState(Long operationId) {
        try {
            return history.findState(operationId);
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }
}