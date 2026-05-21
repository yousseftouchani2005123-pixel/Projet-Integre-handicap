-- =====================================================================
-- Migration 04 : ajoute la colonne 'actif' a la table utilisateur
-- Permet a l'admin de valider/desactiver un compte.
-- Tous les comptes existants sont consideres ACTIFS par defaut.
--
-- A executer apres la 03 :
--   "C:\xampp\mysql\bin\mysql.exe" -u root gestion_demandes < migrations/04_add_compte_actif.sql
-- =====================================================================
USE gestion_demandes;

ALTER TABLE utilisateur
    ADD COLUMN actif BOOLEAN NOT NULL DEFAULT TRUE AFTER type_user;

-- Les comptes existants sont actifs
UPDATE utilisateur SET actif = TRUE WHERE actif IS NULL OR actif = FALSE;

CREATE INDEX idx_utilisateur_actif ON utilisateur(actif);

-- =====================================================================
-- Fin migration 04
-- =====================================================================
