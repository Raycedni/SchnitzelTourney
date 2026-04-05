-- Gap closure: seed translation keys that frontend $t() calls reference but V3 did not include.
-- Adds 16 missing keys for both German (language_id=1) and English (language_id=2).

-- German translations (language_id=1)
INSERT INTO text_constant (language_id, `key`, value) VALUES
(1, 'auth.skipToAdmin', 'Zum Admin'),
(1, 'admin.nav.language', 'Sprache'),
(1, 'admin.skills.edit', 'Faehigkeit bearbeiten'),
(1, 'admin.translations.filterByLanguage', 'Nach Sprache filtern'),
(1, 'admin.users.addNickname', 'Spitznamen hinzufuegen'),
(1, 'admin.users.edit', 'Benutzer bearbeiten'),
(1, 'admin.users.nameRequired', 'Name ist erforderlich'),
(1, 'common.add', 'Hinzufuegen'),
(1, 'common.all', 'Alle'),
(1, 'common.confirmDelete', 'Wirklich loeschen?'),
(1, 'common.created', 'Erstellt'),
(1, 'common.deleted', 'Geloescht'),
(1, 'common.error', 'Fehler'),
(1, 'common.requiredFields', 'Pflichtfelder benoetigt'),
(1, 'common.saved', 'Gespeichert'),
(1, 'common.upload', 'Hochladen');

-- English translations (language_id=2)
INSERT INTO text_constant (language_id, `key`, value) VALUES
(2, 'auth.skipToAdmin', 'Skip to Admin'),
(2, 'admin.nav.language', 'Language'),
(2, 'admin.skills.edit', 'Edit Skill'),
(2, 'admin.translations.filterByLanguage', 'Filter by Language'),
(2, 'admin.users.addNickname', 'Add Nickname'),
(2, 'admin.users.edit', 'Edit User'),
(2, 'admin.users.nameRequired', 'Name is required'),
(2, 'common.add', 'Add'),
(2, 'common.all', 'All'),
(2, 'common.confirmDelete', 'Really delete?'),
(2, 'common.created', 'Created'),
(2, 'common.deleted', 'Deleted'),
(2, 'common.error', 'Error'),
(2, 'common.requiredFields', 'Required fields missing'),
(2, 'common.saved', 'Saved'),
(2, 'common.upload', 'Upload');
