-- Create bracket_match table with self-referencing FK for tree structure
CREATE TABLE bracket_match (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tournament_id BIGINT NOT NULL,
    next_match_id BIGINT,
    next_match_slot INT,
    participant1_id BIGINT,
    participant2_id BIGINT,
    winner_id BIGINT,
    participant1_score INT,
    participant2_score INT,
    round_number INT NOT NULL,
    match_position INT NOT NULL,
    is_bye BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_bm_tournament FOREIGN KEY (tournament_id) REFERENCES tournament(id) ON DELETE CASCADE,
    CONSTRAINT fk_bm_next_match FOREIGN KEY (next_match_id) REFERENCES bracket_match(id) ON DELETE SET NULL,
    CONSTRAINT fk_bm_participant1 FOREIGN KEY (participant1_id) REFERENCES tournament_participant(id) ON DELETE SET NULL,
    CONSTRAINT fk_bm_participant2 FOREIGN KEY (participant2_id) REFERENCES tournament_participant(id) ON DELETE SET NULL,
    CONSTRAINT fk_bm_winner FOREIGN KEY (winner_id) REFERENCES tournament_participant(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
