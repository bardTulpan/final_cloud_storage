ALTER TABLE users
    ADD COLUMN created_at TIMESTAMPTZ;
ALTER TABLE users
    ADD COLUMN updated_at TIMESTAMPTZ;

UPDATE users
SET created_at = now(),
    updated_at = now();

ALTER TABLE users
    ALTER COLUMN created_at SET NOT NULL;
ALTER TABLE users
    ALTER COLUMN updated_at SET NOT NULL;

ALTER TABLE users
    ALTER COLUMN created_at SET DEFAULT now();
ALTER TABLE users
    ALTER COLUMN updated_at SET DEFAULT now();