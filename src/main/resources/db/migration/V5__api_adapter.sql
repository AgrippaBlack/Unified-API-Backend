

ALTER TABLE connector_definitions
ADD COLUMN api_adapter VARCHAR(100);

UPDATE connector_definitions
SET api_adapter='mock'
WHERE api_adapter=NULL;