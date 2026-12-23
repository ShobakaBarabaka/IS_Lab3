ALTER TABLE import_operation
    ADD COLUMN file_state VARCHAR(20) NOT NULL DEFAULT 'NONE'
        CHECK (file_state IN ('NONE', 'PENDING', 'STORED'));

CREATE INDEX idx_import_file_pending ON import_operation (finished_at)
    WHERE status = 'SUCCESS' AND file_state = 'PENDING';
CREATE INDEX idx_import_in_progress ON import_operation (started_at)
    WHERE status = 'IN_PROGRESS';