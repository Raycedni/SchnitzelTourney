-- Remove duplicate tournament participants (keep lowest id per tournament_id + user_id pair)
DELETE tp1 FROM tournament_participant tp1
INNER JOIN tournament_participant tp2
ON tp1.tournament_id = tp2.tournament_id AND tp1.user_id = tp2.user_id AND tp1.id > tp2.id;

-- Add unique constraint to prevent future duplicates
ALTER TABLE tournament_participant ADD CONSTRAINT uq_tournament_user UNIQUE (tournament_id, user_id);
