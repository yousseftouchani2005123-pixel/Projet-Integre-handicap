-- =====================================================================
-- Migration 03 : ajoute date_souhaitee + priorite a la table demande
-- (alignement sur les maquettes Figma : champs visibles dans le wizard
-- de Nouvelle demande, etapes 2 et 4 du formulaire).
--
-- A executer apres la 01 (historique) et la 02 (email + filiere + ...) :
--   mysql -u root gestion_demandes < migrations/03_add_demande_fields.sql
-- =====================================================================
USE gestion_demandes;

ALTER TABLE demande
    ADD COLUMN date_souhaitee DATE NULL AFTER description,
    ADD COLUMN priorite ENUM('FAIBLE','MOYENNE','ELEVEE') NOT NULL DEFAULT 'MOYENNE' AFTER date_souhaitee;

-- Index utile pour le filtre admin par priorite
CREATE INDEX idx_demande_priorite ON demande(priorite);

-- =====================================================================
-- Fin migration 03
-- =====================================================================
