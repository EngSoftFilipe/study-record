CREATE TABLE study_session(
    id UUID NOT NULL,
    date DATE NOT NULL,
    minutes INTEGER NOT NULL,
    note VARCHAR(500),

    CONSTRAINT pk_study_session PRIMARY KEY (id),
    CONSTRAINT ck_study_session_minutes CHECK (minutes BETWEEN 0 AND 1440)
);