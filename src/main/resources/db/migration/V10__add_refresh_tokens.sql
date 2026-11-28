CREATE TABLE refresh_tokens (
id BIGINT AUTO_INCREMENT PRIMARY KEY,
token_hash VARCHAR(255) NOT NULL UNIQUE,
user_id BIGINT NOT NULL,
tenant_id BIGINT NOT NULL,
family_id VARCHAR(64) NOT NULL,
parent_id BIGINT NULL,
used BOOLEAN NOT NULL DEFAULT FALSE,
revoked BOOLEAN NOT NULL DEFAULT FALSE,
used_at DATETIME(6) NULL,
revoked_at DATETIME(6) NULL,
revoked_reason VARCHAR(255) NULL,
created_at DATETIME(6) NOT NULL,
expires_at DATETIME(6) NOT NULL,

CONSTRAINT fk_refresh_tokens_user FOREIGN KEY (user_id) REFERENCES users(id),
CONSTRAINT fk_refresh_tokens_tenant FOREIGN KEY (tenant_id) REFERENCES tenants(id),
CONSTRAINT fk_refresh_tokens_parent FOREIGN KEY (parent_id) REFERENCES refresh_tokens(id),

INDEX idx_refresh_tokens_hash (token_hash),
INDEX idx_refresh_tokens_family (family_id),
INDEX idx_refresh_tokens_user (user_id),
INDEX idx_refresh_tokens_expires (expires_at)
);