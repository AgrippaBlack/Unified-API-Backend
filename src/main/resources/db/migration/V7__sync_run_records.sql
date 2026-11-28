CREATE TABLE sync_run_records (
    id BIGINT NOT NULL AUTO_INCREMENT ,
    sync_run_id BIGINT  NOT NULL ,
    stage VARCHAR(20) NOT NULL ,
    raw_json TEXT NOT NULL ,
    transformed_json TEXT ,
    error_message TEXT ,
    created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at DATETIME(6),
    PRIMARY KEY (id),
    INDEX idx_sync_run_records_run(sync_run_id),
    INDEX idx_sync_run_records_stage(sync_run_id,stage),
    CONSTRAINT tk_sync_run_records_run FOREIGN KEY(sync_run_id) REFERENCES sync_runs(id)
);