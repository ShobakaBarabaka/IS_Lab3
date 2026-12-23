package com.shobakaBarabaka.infSys3.service;

import com.shobakaBarabaka.infSys3.dto.ChangeEvent;
import com.shobakaBarabaka.infSys3.dto.ImportOperationResponse;
import com.shobakaBarabaka.infSys3.dto.PageResponse;
import com.shobakaBarabaka.infSys3.exception.NotFoundException;
import com.shobakaBarabaka.infSys3.model.AppUser;
import com.shobakaBarabaka.infSys3.model.ImportOperation;
import com.shobakaBarabaka.infSys3.model.ImportStatus;
import com.shobakaBarabaka.infSys3.repository.AppUserRepository;
import com.shobakaBarabaka.infSys3.repository.ImportOperationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.shobakaBarabaka.infSys3.model.FileState;
import java.util.Optional;

import java.time.ZonedDateTime;
import com.shobakaBarabaka.infSys3.exception.ConflictException;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ImportHistoryService {
    public record DownloadRef(Long id, String fileName) {}
    private final ImportOperationRepository operations;
    private final AppUserRepository users;
    private final ApplicationEventPublisher events;

    @Transactional
    public Long start(String username, String fileName) {
        AppUser user = users.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));

        ImportOperation op = new ImportOperation();
        op.setUser(user);
        op.setStatus(ImportStatus.IN_PROGRESS);
        op.setFileName(truncate(fileName, 255));
        op.setStartedAt(ZonedDateTime.now());
        operations.save(op);

        events.publishEvent(new ChangeEvent("import", "CREATED", op.getId()));
        return op.getId();
    }

    @Transactional
    public void finish(Long id, ImportStatus status, Integer importedCount, String error) {
        ImportOperation op = operations.findById(id)
                .orElseThrow(() -> new NotFoundException("Операция импорта не найдена"));
        op.setStatus(status);
        op.setImportedCount(status == ImportStatus.SUCCESS ? importedCount : null);
        op.setErrorMessage(truncate(error, 2000));
        op.setFinishedAt(ZonedDateTime.now());

        events.publishEvent(new ChangeEvent("import", "UPDATED", id));
    }

    @Transactional
    public void markFileStored(Long id) {
        ImportOperation op = operations.findById(id)
                .orElseThrow(() -> new NotFoundException("Операция импорта не найдена"));
        if (op.getFileState() == FileState.PENDING) {
            op.setFileState(FileState.STORED);
            events.publishEvent(new ChangeEvent("import", "UPDATED", id));
        }
    }

    @Transactional(readOnly = true)
    public Optional<OperationState> findState(Long id) {
        return operations.findById(id)
                .map(o -> new OperationState(o.getStatus(), o.getFileState(), o.getImportedCount()));
    }


    @Transactional
    public int failStuck(ZonedDateTime startedBefore) {
        List<ImportOperation> stuck =
                operations.findByStatusAndStartedAtBefore(ImportStatus.IN_PROGRESS, startedBefore);
        for (ImportOperation op : stuck) {
            op.setStatus(ImportStatus.FAILED);
            op.setImportedCount(null);
            op.setErrorMessage("Операция прервана: сбой во время импорта");
            op.setFinishedAt(ZonedDateTime.now());
            events.publishEvent(new ChangeEvent("import", "UPDATED", op.getId()));
        }
        return stuck.size();
    }

    @Transactional(readOnly = true)
    public List<Long> pendingFileIds(ZonedDateTime finishedBefore) {
        return operations
                .findByStatusAndFileStateAndFinishedAtBefore(
                        ImportStatus.SUCCESS, FileState.PENDING, finishedBefore)
                .stream().map(ImportOperation::getId).toList();
    }

    @Transactional(readOnly = true)
    public DownloadRef fileForDownload(Long id, String username, boolean admin) {
        ImportOperation op = operations.findById(id)
                .orElseThrow(() -> new NotFoundException("Операция импорта не найдена"));
        if (!admin && !op.getUser().getUsername().equals(username)) {
            throw new NotFoundException("Операция импорта не найдена");
        }
        return switch (op.getFileState()) {
            case NONE -> throw new NotFoundException("Для этой операции файл не сохранялся");
            case PENDING -> throw new ConflictException("Файл ещё сохраняется, повторите через несколько секунд");
            case STORED -> new DownloadRef(op.getId(), op.getFileName());
        };
    }

    @Transactional(readOnly = true)
    public PageResponse<ImportOperationResponse> history(String username, boolean admin,
                                                         int page, int size) {
        Pageable pageable = PageRequest.of(
                Math.max(page, 0), Math.min(Math.max(size, 1), 100),
                Sort.by(Sort.Direction.DESC, "id"));

        Page<ImportOperation> result = admin
                ? operations.findAll(pageable)
                : operations.findByUserUsername(username, pageable);
        return PageResponse.from(result.map(this::toResponse));
    }

    private ImportOperationResponse toResponse(ImportOperation o) {
        return new ImportOperationResponse(
                o.getId(), o.getStatus(), o.getUser().getUsername(), o.getImportedCount(),
                o.getFileName(), o.getStartedAt(), o.getFinishedAt(), o.getErrorMessage(),
                o.getFileState());
    }

    private static String truncate(String text, int max) {
        if (text == null) return null;
        return text.length() <= max ? text : text.substring(0, max);
    }
}