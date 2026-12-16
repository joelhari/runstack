ALTER TABLE activity_record
    DROP COLUMN respiration_rate,
    ADD COLUMN vertical_ratio REAL,
    ADD COLUMN step_length REAL;
