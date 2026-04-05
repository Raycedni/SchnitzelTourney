-- Add seeding strategy and completion mode columns to tournament table
ALTER TABLE tournament
    ADD COLUMN seeding_strategy VARCHAR(20) DEFAULT 'RANDOM',
    ADD COLUMN completion_mode VARCHAR(20) DEFAULT 'AUTO_COMPLETE';
