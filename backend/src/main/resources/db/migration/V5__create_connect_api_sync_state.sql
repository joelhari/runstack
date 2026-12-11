CREATE TABLE connect_api_sync_state (
    id SMALLINT PRIMARY KEY,
    last_successful_sync_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    CONSTRAINT ck_connect_api_sync_state_singleton CHECK (id = 1)
);

INSERT INTO connect_api_sync_state (id, last_successful_sync_at)
VALUES (1, TIMESTAMP '2026-10-01 00:00:00');
