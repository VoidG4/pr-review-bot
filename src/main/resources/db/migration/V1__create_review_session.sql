CREATE TABLE review_session (
    id          BIGSERIAL PRIMARY KEY,
    code        TEXT        NOT NULL,
    language    VARCHAR(50),
    model       VARCHAR(100) NOT NULL,
    result      TEXT,
    repo        VARCHAR(255),
    pr_number   INTEGER,
    created_at  TIMESTAMP   NOT NULL DEFAULT NOW()
);