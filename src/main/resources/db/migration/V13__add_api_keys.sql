CREATE TABLE api_keys(
    id BIGINT AUTO_INCREMENT PRIMARY KEY ,
    user_id BIGINT NOT NULL ,
    tenant_id BIGINT NOT NULL ,
    name VARCHAR(100) NOT NULL ,
    key_hash VARCHAR(255) NOT NULL UNIQUE ,
    key_prefix VARCHAR(30) NOT NULL ,
    last_used_at DATETIME(6) NULL ,
    expires_at DATETIME(6) NULL ,
    revoked BOOLEAN NOT NULL DEFAULT FALSE ,
    revoked_at DATETIME(6) NULL ,
    created_at DATETIME(6) NOT NULL ,

    CONSTRAINT fk_api_keys_user FOREIGN KEY (user_id)
                     REFERENCES users(id),
    CONSTRAINT fk_api_keys_tenant FOREIGN KEY (tenant_id)
                     REFERENCES tenants(id),

    INDEX idx_api_keys_hash (key_hash),
    INDEX idx_api_keys_user (user_id),
    INDEX idx_api_keys_prefix (key_prefix)
);