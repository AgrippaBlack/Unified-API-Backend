CREATE TABLE oauth_state (
    state VARCHAR(64) PRIMARY KEY ,
    user_id BIGINT NOT NULL ,
    tenant_id BIGINT NOT NULL ,
    connector_slug VARCHAR(100) NOT NULL ,
    created_at DATETIME(6) NOT NULL ,
    expires_at DATETIME(6) NOT NULL ,
    consumed BOOLEAN NOT NULL DEFAULT FALSE ,
    consumed_at DATETIME(6),
    INDEX idx_oauth_states_expires_at(expires_at),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (tenant_id) REFERENCES tenants(id)
);

ALTER TABLE connector_definitions
ADD COLUMN oauth_provider VARCHAR(100);