-- Seed missing i18n keys discovered by UX audit

-- English
INSERT INTO text_constant (`key`, language_id, value) VALUES
('admin.bracket.title', (SELECT id FROM language WHERE code = 'en'), 'Bracket'),
('admin.bracket.viewBracket', (SELECT id FROM language WHERE code = 'en'), 'View Bracket'),
('admin.bracket.draw', (SELECT id FROM language WHERE code = 'en'), 'Draw'),
('admin.bracket.drawHint', (SELECT id FROM language WHERE code = 'en'), 'This match ended in a draw'),
('admin.bracket.recordDraw', (SELECT id FROM language WHERE code = 'en'), 'Record as Draw'),
('admin.bracket.completion.autoComplete', (SELECT id FROM language WHERE code = 'en'), 'Auto-complete'),
('admin.records.user', (SELECT id FROM language WHERE code = 'en'), 'User'),
('format.finalMatch', (SELECT id FROM language WHERE code = 'en'), 'Final Match'),
('format.initialChallenge', (SELECT id FROM language WHERE code = 'en'), 'Initial Challenge'),
('format.matchList', (SELECT id FROM language WHERE code = 'en'), 'Match List'),
('format.matchMatrix', (SELECT id FROM language WHERE code = 'en'), 'Match Matrix'),
('format.player', (SELECT id FROM language WHERE code = 'en'), 'Player');

-- German
INSERT INTO text_constant (`key`, language_id, value) VALUES
('admin.bracket.title', (SELECT id FROM language WHERE code = 'de'), 'Bracket'),
('admin.bracket.viewBracket', (SELECT id FROM language WHERE code = 'de'), 'Bracket anzeigen'),
('admin.bracket.draw', (SELECT id FROM language WHERE code = 'de'), 'Unentschieden'),
('admin.bracket.drawHint', (SELECT id FROM language WHERE code = 'de'), 'Dieses Spiel endete unentschieden'),
('admin.bracket.recordDraw', (SELECT id FROM language WHERE code = 'de'), 'Als Unentschieden werten'),
('admin.bracket.completion.autoComplete', (SELECT id FROM language WHERE code = 'de'), 'Automatisch abschliessen'),
('admin.records.user', (SELECT id FROM language WHERE code = 'de'), 'Benutzer'),
('format.finalMatch', (SELECT id FROM language WHERE code = 'de'), 'Endspiel'),
('format.initialChallenge', (SELECT id FROM language WHERE code = 'de'), 'Erste Herausforderung'),
('format.matchList', (SELECT id FROM language WHERE code = 'de'), 'Spielliste'),
('format.matchMatrix', (SELECT id FROM language WHERE code = 'de'), 'Spielmatrix'),
('format.player', (SELECT id FROM language WHERE code = 'de'), 'Spieler');
