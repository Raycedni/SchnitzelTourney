-- Phase 3 gap closure: Add three missing i18n keys for tournament UI

SET @en_id = (SELECT id FROM language WHERE code = 'en');
SET @de_id = (SELECT id FROM language WHERE code = 'de');

INSERT INTO text_constant (`key`, `value`, language_id) VALUES
('admin.tournaments.skillCount', 'Skills', @en_id),
('admin.tournaments.skillCount', 'Faehigkeiten', @de_id),
('admin.tournaments.participantCount', 'Participants', @en_id),
('admin.tournaments.participantCount', 'Teilnehmer', @de_id),
('admin.tournaments.createAndAssign', 'Create & Assign', @en_id),
('admin.tournaments.createAndAssign', 'Erstellen & Zuweisen', @de_id);
