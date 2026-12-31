ALTER TABLE users
    RENAME COLUMN username TO email;

ALTER TABLE users
    ALTER COLUMN email TYPE VARCHAR(255);

ALTER TABLE users
    RENAME CONSTRAINT uk_users_username TO uk_users_email;