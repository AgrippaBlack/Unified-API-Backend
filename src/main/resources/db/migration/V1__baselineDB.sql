-- V1__baseline.sql
-- Baseline migration: documents all existing tables.
-- This migration is marked as already applied via Flyway baseline.
-- DO NOT modify this file.

-- Tenants table
CREATE TABLE IF NOT EXISTS tenants (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    slug VARCHAR(255) NOT NULL UNIQUE,
    plan VARCHAR(255),
    created_at DATETIME(6)
    );

-- Users table
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(255),
    tenant_id BIGINT NOT NULL,
    created_at DATETIME(6),
    FOREIGN KEY (tenant_id) REFERENCES tenants(id)
    );

-- Connector Definitions table
CREATE TABLE IF NOT EXISTS connector_definitions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    slug VARCHAR(255) NOT NULL UNIQUE,
    category VARCHAR(255),
    description TEXT,
    auth_type VARCHAR(50) NOT NULL,
    logo_url VARCHAR(500),
    source VARCHAR(255),
    is_public BOOLEAN DEFAULT TRUE,
    tenant_id BIGINT,
    auth_url VARCHAR(500),
    token_url VARCHAR(500),
    scopes VARCHAR(500),
    client_id VARCHAR(255),
    client_secret VARCHAR(255),
    created_at DATETIME(6),
    FOREIGN KEY (tenant_id) REFERENCES tenants(id)
    );

-- Connections table
CREATE TABLE IF NOT EXISTS connections (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    connector_definition_id BIGINT NOT NULL,
    access_token TEXT,
    refresh_token TEXT,
    token_expires_at DATETIME(6),
    status VARCHAR(50) NOT NULL,
    connected_at DATETIME(6),
    FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    FOREIGN KEY (connector_definition_id) REFERENCES connector_definitions(id)
    );

-- Target Endpoints table
CREATE TABLE IF NOT EXISTS target_endpoints (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    type VARCHAR(50) NOT NULL,
    url VARCHAR(500),
    method VARCHAR(10),
    payload_format VARCHAR(50),
    custom_headers TEXT,
    auth_type VARCHAR(50),
    auth_config TEXT,
    file_format VARCHAR(50),
    storage_config TEXT,
    file_name_pattern VARCHAR(255),
    is_validated BOOLEAN DEFAULT FALSE,
    last_validated_at DATETIME(6),
    status VARCHAR(50) NOT NULL,
    created_at DATETIME(6),
    FOREIGN KEY (tenant_id) REFERENCES tenants(id)
    );

-- Pipelines table
CREATE TABLE IF NOT EXISTS pipelines (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tenant_id BIGINT NOT NULL,
    name VARCHAR(255) NOT NULL,
    connection_id BIGINT NOT NULL,
    target_endpoint_id BIGINT,
    entity_type VARCHAR(50) NOT NULL,
    filters TEXT,
    sync_mode VARCHAR(50) NOT NULL,
    schedule_hours INT,
    cron_expressions VARCHAR(255),
    last_synced_at DATETIME(6),
    next_run_at DATETIME(6),
    status VARCHAR(50) NOT NULL,
    current_version INT NOT NULL DEFAULT 1,
    created_at DATETIME(6),
    updated_at DATETIME(6),
    FOREIGN KEY (tenant_id) REFERENCES tenants(id),
    FOREIGN KEY (connection_id) REFERENCES connections(id),
    FOREIGN KEY (target_endpoint_id) REFERENCES target_endpoints(id)
    );

-- Pipeline Schemas table
CREATE TABLE IF NOT EXISTS pipeline_schemas (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pipeline_id BIGINT NOT NULL,
    side VARCHAR(50) NOT NULL,
    discovery_method VARCHAR(50),
    parsed_fields TEXT,
    raw_sample_path VARCHAR(500),
    discovered_at DATETIME(6),
    FOREIGN KEY (pipeline_id) REFERENCES pipelines(id)
    );

-- Field Mappings table
CREATE TABLE IF NOT EXISTS field_mappings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    pipeline_id BIGINT NOT NULL UNIQUE,
    mapping_rules TEXT NOT NULL,
    version INT NOT NULL DEFAULT 1,
    created_at DATETIME(6),
    updated_at DATETIME(6),
    FOREIGN KEY (pipeline_id) REFERENCES pipelines(id)
    );