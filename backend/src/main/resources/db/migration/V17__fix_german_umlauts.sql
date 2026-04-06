-- Fix German translations: replace ae/ue/oe ASCII substitutes with proper umlauts

SET @de_id = (SELECT id FROM language WHERE code = 'de');

-- V3 fixes
UPDATE text_constant SET value = 'Löschen' WHERE `key` = 'common.delete' AND language_id = @de_id AND value = 'Loeschen';
UPDATE text_constant SET value = 'Bestätigen' WHERE `key` = 'common.confirm' AND language_id = @de_id AND value = 'Bestaetigen';
UPDATE text_constant SET value = 'Zurück' WHERE `key` = 'common.back' AND language_id = @de_id AND value = 'Zurueck';
UPDATE text_constant SET value = 'Schlüssel' WHERE `key` = 'admin.translations.key' AND language_id = @de_id AND value = 'Schluessel';

-- V4 fixes
UPDATE text_constant SET value = 'Spitznamen hinzufügen' WHERE `key` = 'admin.users.addNickname' AND language_id = @de_id AND value = 'Spitznamen hinzufuegen';
UPDATE text_constant SET value = 'Hinzufügen' WHERE `key` = 'common.add' AND language_id = @de_id AND value = 'Hinzufuegen';
UPDATE text_constant SET value = 'Wirklich löschen?' WHERE `key` = 'common.confirmDelete' AND language_id = @de_id AND value = 'Wirklich loeschen?';
UPDATE text_constant SET value = 'Gelöscht' WHERE `key` = 'common.deleted' AND language_id = @de_id AND value = 'Geloescht';
UPDATE text_constant SET value = 'Pflichtfelder benötigt' WHERE `key` = 'common.requiredFields' AND language_id = @de_id AND value = 'Pflichtfelder benoetigt';

-- V6 fixes
UPDATE text_constant SET value = 'Zurück zum Entwurf' WHERE `key` = 'admin.tournaments.revertToDraft' AND language_id = @de_id AND value = 'Zurueck zum Entwurf';
UPDATE text_constant SET value = 'Möchten Sie dieses Turnier wirklich löschen? Alle Teilnehmer werden entfernt.' WHERE `key` = 'admin.tournaments.confirmDelete' AND language_id = @de_id AND value = 'Moechten Sie dieses Turnier wirklich loeschen? Alle Teilnehmer werden entfernt.';
UPDATE text_constant SET value = 'Als Doppel einfügen' WHERE `key` = 'admin.tournaments.insertAsDouble' AND language_id = @de_id AND value = 'Als Doppel einfuegen';
UPDATE text_constant SET value = 'Teilnehmerliste ist gesperrt, während das Turnier aktiv ist. Kehren Sie zum Entwurf zurück, um Änderungen vorzunehmen.' WHERE `key` = 'admin.tournaments.participantFrozen' AND language_id = @de_id AND value = 'Teilnehmerliste ist gesperrt, waehrend das Turnier aktiv ist. Kehren Sie zum Entwurf zurueck, um Aenderungen vorzunehmen.';
UPDATE text_constant SET value = 'Dieses Turnier ist abgeschlossen. Die Teilnehmerliste ist endgültig.' WHERE `key` = 'admin.tournaments.tournamentComplete' AND language_id = @de_id AND value = 'Dieses Turnier ist abgeschlossen. Die Teilnehmerliste ist endgueltig.';
UPDATE text_constant SET value = 'Diese Statusänderung ist nicht erlaubt. Prüfen Sie den aktuellen Status und versuchen Sie einen gültigen Übergang.' WHERE `key` = 'admin.tournaments.invalidTransition' AND language_id = @de_id AND value = 'Diese Statusaenderung ist nicht erlaubt. Pruefen Sie den aktuellen Status und versuchen Sie einen gueltigen Übergang.';

-- V11 fixes
UPDATE text_constant SET value = 'Zufällig' WHERE `key` = 'admin.bracket.seeding.random' AND language_id = @de_id AND value = 'Zufaellig';
UPDATE text_constant SET value = 'Weisen Sie diesem Turnier Fähigkeiten zu, um fertigkeitsbasiertes Setzen zu aktivieren' WHERE `key` = 'admin.bracket.seeding.noSkillsTooltip' AND language_id = @de_id AND value = 'Weisen Sie diesem Turnier Faehigkeiten zu, um fertigkeitsbasiertes Setzen zu aktivieren';
UPDATE text_constant SET value = 'Als Gewinner wählen' WHERE `key` = 'admin.bracket.selectWinner' AND language_id = @de_id AND value = 'Als Gewinner waehlen';
UPDATE text_constant SET value = 'Zurück zum Turnier' WHERE `key` = 'admin.bracket.backToTournament' AND language_id = @de_id AND value = 'Zurueck zum Turnier';
UPDATE text_constant SET value = 'Bracket löschen' WHERE `key` = 'admin.bracket.deleteBracket' AND language_id = @de_id AND value = 'Bracket loeschen';
UPDATE text_constant SET value = 'Dieses Bracket löschen? Alle Spielergebnisse gehen verloren. Das Turnier kehrt in den Entwurfsstatus zurück.' WHERE `key` = 'admin.bracket.deleteConfirm' AND language_id = @de_id AND value = 'Dieses Bracket loeschen? Alle Spielergebnisse gehen verloren. Das Turnier kehrt in den Entwurfsstatus zurueck.';
UPDATE text_constant SET value = 'Fügen Sie mindestens 2 Teilnehmer hinzu und klicken Sie auf Bracket generieren, um zu beginnen.' WHERE `key` = 'admin.bracket.noBracketHint' AND language_id = @de_id AND value = 'Fuegen Sie mindestens 2 Teilnehmer hinzu und klicken Sie auf Bracket generieren, um zu beginnen.';
UPDATE text_constant SET value = 'Bracket konnte nicht generiert werden. Prüfen Sie, ob das Turnier genügend Teilnehmer hat, und versuchen Sie es erneut.' WHERE `key` = 'admin.bracket.generateError' AND language_id = @de_id AND value = 'Bracket konnte nicht generiert werden. Pruefen Sie, ob das Turnier genuegend Teilnehmer hat, und versuchen Sie es erneut.';

-- V16 fixes
UPDATE text_constant SET value = 'Fähigkeiten' WHERE `key` = 'admin.users.skills' AND language_id = @de_id AND value = 'Faehigkeiten';
UPDATE text_constant SET value = 'Fähigkeit hinzufügen' WHERE `key` = 'admin.users.addSkill' AND language_id = @de_id AND value = 'Faehigkeit hinzufuegen';
UPDATE text_constant SET value = 'Noch keine Fähigkeiten zugewiesen' WHERE `key` = 'admin.users.noSkills' AND language_id = @de_id AND value = 'Noch keine Faehigkeiten zugewiesen';
UPDATE text_constant SET value = 'Fähigkeitsgewichtung' WHERE `key` = 'admin.tournaments.skillWeights' AND language_id = @de_id AND value = 'Faehigkeitsgewichtung';
UPDATE text_constant SET value = 'Gewichtungen müssen 100% ergeben' WHERE `key` = 'admin.tournaments.weightMustBe100' AND language_id = @de_id AND value = 'Gewichtungen muessen 100% ergeben';
