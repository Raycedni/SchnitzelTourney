-- Seed i18n keys for skill proficiency management and tournament skill weights

-- English
INSERT INTO text_constant (`key`, language_id, value) VALUES
('admin.users.skills', (SELECT id FROM language WHERE code = 'en'), 'Skills'),
('admin.users.addSkill', (SELECT id FROM language WHERE code = 'en'), 'Add Skill'),
('admin.users.noSkills', (SELECT id FROM language WHERE code = 'en'), 'No skills assigned yet'),
('admin.skills.userRatings', (SELECT id FROM language WHERE code = 'en'), 'User Ratings'),
('admin.skills.addUser', (SELECT id FROM language WHERE code = 'en'), 'Add User'),
('admin.skills.noUserRatings', (SELECT id FROM language WHERE code = 'en'), 'No user ratings yet'),
('admin.skills.rating', (SELECT id FROM language WHERE code = 'en'), 'Rating'),
('admin.tournaments.skillWeights', (SELECT id FROM language WHERE code = 'en'), 'Skill Weights'),
('admin.tournaments.weightTotal', (SELECT id FROM language WHERE code = 'en'), 'Total'),
('admin.tournaments.weightMustBe100', (SELECT id FROM language WHERE code = 'en'), 'Weights must add up to 100%');

-- German
INSERT INTO text_constant (`key`, language_id, value) VALUES
('admin.users.skills', (SELECT id FROM language WHERE code = 'de'), 'Faehigkeiten'),
('admin.users.addSkill', (SELECT id FROM language WHERE code = 'de'), 'Faehigkeit hinzufuegen'),
('admin.users.noSkills', (SELECT id FROM language WHERE code = 'de'), 'Noch keine Faehigkeiten zugewiesen'),
('admin.skills.userRatings', (SELECT id FROM language WHERE code = 'de'), 'Benutzerbewertungen'),
('admin.skills.addUser', (SELECT id FROM language WHERE code = 'de'), 'Benutzer hinzufuegen'),
('admin.skills.noUserRatings', (SELECT id FROM language WHERE code = 'de'), 'Noch keine Benutzerbewertungen'),
('admin.skills.rating', (SELECT id FROM language WHERE code = 'de'), 'Bewertung'),
('admin.tournaments.skillWeights', (SELECT id FROM language WHERE code = 'de'), 'Faehigkeitsgewichtung'),
('admin.tournaments.weightTotal', (SELECT id FROM language WHERE code = 'de'), 'Gesamt'),
('admin.tournaments.weightMustBe100', (SELECT id FROM language WHERE code = 'de'), 'Gewichtungen muessen 100% ergeben');
