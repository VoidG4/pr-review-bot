CREATE TABLE audit_log (
    id          BIGSERIAL PRIMARY KEY,
    action      VARCHAR(100) NOT NULL,
    repo        VARCHAR(255),
    pr_number   INTEGER,
    model       VARCHAR(100),
    duration_ms BIGINT,
    status      VARCHAR(50),
    created_at  TIMESTAMP NOT NULL DEFAULT NOW()
);