ALTER TABLE sync_runs
ADD COLUMN created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
ADD COLUMN last_checked_at DATETIME(6),
ADD COLUMN connector_state TEXT;

CREATE INDEX idx_sync_runs_status ON sync_runs(status);

UPDATE sync_runs SET status = 'COMPLETED' WHERE status='SUCCESS';

UPDATE sync_runs SET status = 'FAILED' WHERE status='RUNNING';