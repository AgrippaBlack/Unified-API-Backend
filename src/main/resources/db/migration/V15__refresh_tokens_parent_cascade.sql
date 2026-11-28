ALTER TABLE refresh_tokens
DROP FOREIGN KEY fk_refresh_tokens_parent;

ALTER TABLE refresh_tokens
    ADD CONSTRAINT fk_refresh_tokens_parent
        FOREIGN KEY (parent_id) REFERENCES refresh_tokens(id)
            ON DELETE SET NULL;