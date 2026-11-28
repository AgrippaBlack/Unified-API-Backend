-- V2__create_sync_runs_table.sql

CREATE TABLE IF NOT EXISTS sync_runs (
  id BIGINT AUTO_INCREMENT PRIMARY KEY ,
  pipeline_id BIGINT NOT NULL ,
  status VARCHAR(50) NOT NULL ,
  started_at DATETIME(6),
  completed_at DATETIME(6),
  records_fetched INT DEFAULT 0,
  records_delivered INT DEFAULT 0 ,
  records_failed INT DEFAULT 0,
  error_message TEXT ,
  mapping_version INT NOT NULL ,
  FOREIGN KEY (pipeline_id) REFERENCES pipelines(id)
);