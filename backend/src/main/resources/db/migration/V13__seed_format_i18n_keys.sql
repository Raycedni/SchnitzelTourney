-- Seed i18n keys for tournament format UI

SET @en_id = (SELECT id FROM language WHERE code = 'en');
SET @de_id = (SELECT id FROM language WHERE code = 'de');

INSERT INTO text_constant (`key`, `value`, language_id) VALUES
-- Format names
('format.singleElimination', 'Single Elimination', @en_id),
('format.singleElimination', 'Einfache K.O.-Runde', @de_id),
('format.doubleElimination', 'Double Elimination', @en_id),
('format.doubleElimination', 'Doppelte K.O.-Runde', @de_id),
('format.consolation', 'Consolation Bracket', @en_id),
('format.consolation', 'Trostrunde', @de_id),
('format.roundRobin', 'Round Robin', @en_id),
('format.roundRobin', 'Jeder gegen Jeden', @de_id),
('format.kingOfTheHill', 'King of the Hill', @en_id),
('format.kingOfTheHill', 'King of the Hill', @de_id),
('format.stepladder', 'Stepladder', @en_id),
('format.stepladder', 'Stufenleiter', @de_id),

-- Format labels
('format.label', 'Tournament Format', @en_id),
('format.label', 'Turnierformat', @de_id),
('format.bracketReset', 'Bracket Reset', @en_id),
('format.bracketReset', 'Bracket-Reset', @de_id),
('format.bracketResetHint', 'If losers bracket winner wins Grand Final, a reset match occurs', @en_id),
('format.bracketResetHint', 'Wenn der Verlierer-Bracket-Gewinner das Grand Final gewinnt, gibt es ein Reset-Match', @de_id),

-- Standings
('format.standings', 'Standings', @en_id),
('format.standings', 'Tabelle', @de_id),
('format.wins', 'Wins', @en_id),
('format.wins', 'Siege', @de_id),
('format.losses', 'Losses', @en_id),
('format.losses', 'Niederlagen', @de_id),
('format.draws', 'Draws', @en_id),
('format.draws', 'Unentschieden', @de_id),
('format.points', 'Points', @en_id),
('format.points', 'Punkte', @de_id),
('format.rank', 'Rank', @en_id),
('format.rank', 'Rang', @de_id),

-- Format-specific terms
('format.defense', 'Defense', @en_id),
('format.defense', 'Verteidigung', @de_id),
('format.draw', 'Draw', @en_id),
('format.draw', 'Unentschieden', @de_id),
('format.grandFinal', 'Grand Final', @en_id),
('format.grandFinal', 'Grand Final', @de_id),
('format.winnersBracket', 'Winners Bracket', @en_id),
('format.winnersBracket', 'Gewinner-Bracket', @de_id),
('format.losersBracket', 'Losers Bracket', @en_id),
('format.losersBracket', 'Verlierer-Bracket', @de_id),
('format.consolationMatch', '3rd Place Match', @en_id),
('format.consolationMatch', 'Spiel um Platz 3', @de_id);
