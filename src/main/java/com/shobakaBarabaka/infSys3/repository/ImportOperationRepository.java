package com.shobakaBarabaka.infSys3.repository;

import com.shobakaBarabaka.infSys3.model.FileState;
import com.shobakaBarabaka.infSys3.model.ImportOperation;
import com.shobakaBarabaka.infSys3.model.ImportStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.ZonedDateTime;
import java.util.List;

public interface ImportOperationRepository extends JpaRepository<ImportOperation, Long> {

    @Override
    @EntityGraph(attributePaths = "user")
    Page<ImportOperation> findAll(Pageable pageable);

    @EntityGraph(attributePaths = "user")
    Page<ImportOperation> findByUserUsername(String username, Pageable pageable);

    List<ImportOperation> findByStatusAndStartedAtBefore(ImportStatus status, ZonedDateTime startedBefore);

    List<ImportOperation> findByStatusAndFileStateAndFinishedAtBefore(
            ImportStatus status, FileState fileState, ZonedDateTime finishedBefore);
}