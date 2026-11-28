CREATE TABLE totp_secrets (
                              id BIGINT AUTO_INCREMENT PRIMARY KEY,
                              user_id BIGINT NOT NULL UNIQUE,
                              secret_encrypted VARCHAR(500) NOT NULL,
                              enabled BOOLEAN NOT NULL DEFAULT FALSE,
                              enabled_at DATETIME(6) NULL,
                              created_at DATETIME(6) NOT NULL,

                              CONSTRAINT fk_totp_secrets_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE recovery_codes (
                                id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                user_id BIGINT NOT NULL,
                                code_hash VARCHAR(255) NOT NULL,
                                used BOOLEAN NOT NULL DEFAULT FALSE,
                                used_at DATETIME(6) NULL,
                                created_at DATETIME(6) NOT NULL,

                                CONSTRAINT fk_recovery_codes_user FOREIGN KEY (user_id) REFERENCES users(id),
                                INDEX idx_recovery_codes_hash (code_hash)
);