-- Seed i18n keys for brackets, seeding, and records UI

SET @en_id = (SELECT id FROM language WHERE code = 'en');
SET @de_id = (SELECT id FROM language WHERE code = 'de');

INSERT INTO text_constant (`key`, `value`, language_id) VALUES
-- Bracket generation
('admin.bracket.generate', 'Generate Bracket', @en_id),
('admin.bracket.generate', 'Bracket generieren', @de_id),
('admin.bracket.seedingStrategy', 'Seeding Strategy', @en_id),
('admin.bracket.seedingStrategy', 'Setzstrategie', @de_id),
('admin.bracket.seeding.random', 'Random', @en_id),
('admin.bracket.seeding.random', 'Zufaellig', @de_id),
('admin.bracket.seeding.skillBased', 'Skill-based', @en_id),
('admin.bracket.seeding.skillBased', 'Fertigkeitsbasiert', @de_id),
('admin.bracket.seeding.streakBased', 'Streak-based', @en_id),
('admin.bracket.seeding.streakBased', 'Serienbasiert', @de_id),
('admin.bracket.seeding.noSkillsTooltip', 'Assign skills to this tournament to enable skill-based seeding', @en_id),
('admin.bracket.seeding.noSkillsTooltip', 'Weisen Sie diesem Turnier Faehigkeiten zu, um fertigkeitsbasiertes Setzen zu aktivieren', @de_id),

-- Completion mode
('admin.bracket.completionMode', 'Completion Mode', @en_id),
('admin.bracket.completionMode', 'Abschlussmodus', @de_id),
('admin.bracket.completion.auto', 'Auto-complete', @en_id),
('admin.bracket.completion.auto', 'Automatisch abschliessen', @de_id),
('admin.bracket.completion.manual', 'Manual', @en_id),
('admin.bracket.completion.manual', 'Manuell', @de_id),

-- Match detail
('admin.bracket.matchDetail', 'Match Detail', @en_id),
('admin.bracket.matchDetail', 'Spieldetail', @de_id),
('admin.bracket.selectWinner', 'Select as Winner', @en_id),
('admin.bracket.selectWinner', 'Als Gewinner waehlen', @de_id),
('admin.bracket.score', 'Score (optional)', @en_id),
('admin.bracket.score', 'Ergebnis (optional)', @de_id),
('admin.bracket.matchRecorded', 'Match recorded', @en_id),
('admin.bracket.matchRecorded', 'Spiel aufgezeichnet', @de_id),
('admin.bracket.matchError', 'Could not record match result. Please try again.', @en_id),
('admin.bracket.matchError', 'Spielergebnis konnte nicht aufgezeichnet werden. Bitte versuchen Sie es erneut.', @de_id),

-- Tournament completion
('admin.bracket.completeTournament', 'Complete Tournament', @en_id),
('admin.bracket.completeTournament', 'Turnier abschliessen', @de_id),
('admin.bracket.completeConfirm', 'Complete this tournament? This will finalize all placements and generate records.', @en_id),
('admin.bracket.completeConfirm', 'Dieses Turnier abschliessen? Alle Platzierungen werden finalisiert und Aufzeichnungen erstellt.', @de_id),
('admin.bracket.winner', 'Tournament Winner', @en_id),
('admin.bracket.winner', 'Turniersieger', @de_id),
('admin.bracket.viewRecords', 'View Records', @en_id),
('admin.bracket.viewRecords', 'Aufzeichnungen anzeigen', @de_id),
('admin.bracket.backToTournament', 'Back to Tournament', @en_id),
('admin.bracket.backToTournament', 'Zurueck zum Turnier', @de_id),

-- Bracket deletion
('admin.bracket.deleteBracket', 'Delete Bracket', @en_id),
('admin.bracket.deleteBracket', 'Bracket loeschen', @de_id),
('admin.bracket.deleteConfirm', 'Delete this bracket? All match results will be lost. The tournament will return to Draft status.', @en_id),
('admin.bracket.deleteConfirm', 'Dieses Bracket loeschen? Alle Spielergebnisse gehen verloren. Das Turnier kehrt in den Entwurfsstatus zurueck.', @de_id),

-- Bracket labels
('admin.bracket.bye', 'BYE', @en_id),
('admin.bracket.bye', 'FREILOS', @de_id),
('admin.bracket.round', 'Round {n}', @en_id),
('admin.bracket.round', 'Runde {n}', @de_id),
('admin.bracket.quarterfinals', 'Quarterfinals', @en_id),
('admin.bracket.quarterfinals', 'Viertelfinale', @de_id),
('admin.bracket.semifinals', 'Semifinals', @en_id),
('admin.bracket.semifinals', 'Halbfinale', @de_id),
('admin.bracket.final', 'Final', @en_id),
('admin.bracket.final', 'Finale', @de_id),

-- Bracket empty/error states
('admin.bracket.noBracket', 'No bracket generated', @en_id),
('admin.bracket.noBracket', 'Kein Bracket generiert', @de_id),
('admin.bracket.noBracketHint', 'Add at least 2 participants and click Generate Bracket to begin.', @en_id),
('admin.bracket.noBracketHint', 'Fuegen Sie mindestens 2 Teilnehmer hinzu und klicken Sie auf Bracket generieren, um zu beginnen.', @de_id),
('admin.bracket.generateError', 'Could not generate bracket. Check that the tournament has enough participants and try again.', @en_id),
('admin.bracket.generateError', 'Bracket konnte nicht generiert werden. Pruefen Sie, ob das Turnier genuegend Teilnehmer hat, und versuchen Sie es erneut.', @de_id),

-- Records page
('admin.records.title', 'Records', @en_id),
('admin.records.title', 'Aufzeichnungen', @de_id),
('admin.records.leaderboard', 'Leaderboard', @en_id),
('admin.records.leaderboard', 'Rangliste', @de_id),
('admin.records.noRecords', 'No tournament records yet.', @en_id),
('admin.records.noRecords', 'Noch keine Turnieraufzeichnungen.', @de_id),
('admin.records.placement.first', '1st', @en_id),
('admin.records.placement.first', '1.', @de_id),
('admin.records.placement.second', '2nd', @en_id),
('admin.records.placement.second', '2.', @de_id),
('admin.records.placement.third', '3rd', @en_id),
('admin.records.placement.third', '3.', @de_id),
('admin.records.placement.nth', '{n}th', @en_id),
('admin.records.placement.nth', '{n}.', @de_id),
('admin.records.wins', 'Wins', @en_id),
('admin.records.wins', 'Siege', @de_id),
('admin.records.losses', 'Losses', @en_id),
('admin.records.losses', 'Niederlagen', @de_id),
('admin.records.winRate', 'Win Rate', @en_id),
('admin.records.winRate', 'Siegquote', @de_id),
('admin.records.tournamentsPlayed', 'Tournaments Played', @en_id),
('admin.records.tournamentsPlayed', 'Gespielte Turniere', @de_id),

-- Navigation and user records
('admin.users.records', 'Tournament Records', @en_id),
('admin.users.records', 'Turnieraufzeichnungen', @de_id),
('admin.nav.records', 'Records', @en_id),
('admin.nav.records', 'Aufzeichnungen', @de_id);
