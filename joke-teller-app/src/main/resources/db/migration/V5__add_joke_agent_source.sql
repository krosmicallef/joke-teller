ALTER TABLE jokes_history
    ADD COLUMN source VARCHAR(16) NULL;

UPDATE jokes_history
SET source = 'CHATGPT'
WHERE source IS NULL;

ALTER TABLE jokes_history
    MODIFY COLUMN source VARCHAR(16) NOT NULL;
