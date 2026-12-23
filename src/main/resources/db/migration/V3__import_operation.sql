CREATE TABLE import_operation (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    status          VARCHAR(20) NOT NULL
                    CHECK (status IN ('IN_PROGRESS', 'SUCCESS', 'FAILED')),
    user_id         BIGINT NOT NULL REFERENCES app_user (id),
    imported_count  INTEGER CHECK (imported_count IS NULL OR imported_count >= 0),
    file_name       VARCHAR(255),
    started_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    finished_at     TIMESTAMP WITH TIME ZONE,
    error_message   VARCHAR(2000)
);

CREATE INDEX idx_import_user ON import_operation (user_id);