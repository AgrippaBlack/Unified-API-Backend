ALTER TABLE refresh_tokens
    ADD COLUMN user_agent VARCHAR(500) NULL AFTER family_id,
    ADD COLUMN ip_address VARCHAR(45) NULL AFTER user_agent,
    ADD COLUMN browser_name VARCHAR(50) NULL AFTER ip_address,
    ADD COLUMN os_name VARCHAR(50) NULL AFTER browser_name,
    ADD COLUMN device_type VARCHAR(30) NULL AFTER os_name ,
    ADD COLUMN lastr_used_at DATETIME(6) NULL AFTER expires_at;