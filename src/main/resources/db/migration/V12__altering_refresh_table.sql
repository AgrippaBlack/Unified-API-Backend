ALTER TABLE refresh_tokens
    CHANGE COLUMN lastr_used_at last_used_at DATETIME(6) NULL;