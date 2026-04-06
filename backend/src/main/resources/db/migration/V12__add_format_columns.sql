-- Add tournament format and bracket reset support

ALTER TABLE tournament
    ADD COLUMN format VARCHAR(30) DEFAULT 'SINGLE_ELIMINATION',
    ADD COLUMN bracket_reset_enabled BOOLEAN DEFAULT FALSE;

ALTER TABLE bracket_match
    ADD COLUMN bracket_side VARCHAR(20) DEFAULT 'MAIN',
    ADD COLUMN loser_next_match_id BIGINT,
    ADD COLUMN loser_next_match_slot INT,
    ADD CONSTRAINT fk_bm_loser_next_match
        FOREIGN KEY (loser_next_match_id) REFERENCES bracket_match(id) ON DELETE SET NULL;
