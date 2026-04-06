CREATE TABLE tournament_skill_weight (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    tournament_id BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,
    weight INT NOT NULL DEFAULT 100,
    CONSTRAINT fk_tsw_tournament FOREIGN KEY (tournament_id) REFERENCES tournament(id) ON DELETE CASCADE,
    CONSTRAINT fk_tsw_skill FOREIGN KEY (skill_id) REFERENCES skill(id) ON DELETE CASCADE,
    UNIQUE KEY uk_tsw_tournament_skill (tournament_id, skill_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
