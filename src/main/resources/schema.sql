-- Older databases created the category column as an H2 ENUM, which cannot
-- accept categories added later (for example CHA_SNACKS). Converting it to
-- VARCHAR keeps existing rows and lets any future category be saved.
ALTER TABLE IF EXISTS expenses ALTER COLUMN category TYPE VARCHAR(30);
