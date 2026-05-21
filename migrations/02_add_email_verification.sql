-- =====================================================================
-- Migration 02 : champs additionnels
--   - etudiant.filiere + telephone      (utilises par le profil)
--   - reclamation.priorite              (Faible / Moyenne / Elevee)
--   - reclamation.demande_associee_id   (FK optionnelle vers demande)
--
-- A executer apres la 01 :
--   "C:\xampp\mysql\bin\mysql.exe" -u root gestion_demandes < migrations/02_add_email_verification.sql
-- =====================================================================
USE gestion_demandes;

-- ---------------------------------------------------------------------
-- etudiant : filiere + telephone
-- ---------------------------------------------------------------------
ALTER TABLE etudiant
    ADD COLUMN filiere   VARCHAR(100) NULL AFTER type_handicap,
    ADD COLUMN telephone VARCHAR(20)  NULL AFTER filiere;

-- ---------------------------------------------------------------------
-- reclamation : priorite + demande associee
-- ---------------------------------------------------------------------
ALTER TABLE reclamation
    ADD COLUMN priorite ENUM('FAIBLE','MOYENNE','ELEVEE') NOT NULL DEFAULT 'MOYENNE' AFTER contenu,
    ADD COLUMN demande_associee_id INT NULL AFTER admin_id,
    ADD CONSTRAINT fk_reclamation_demande
        FOREIGN KEY (demande_associee_id) REFERENCES demande(id)
        ON DELETE SET NULL ON UPDATE CASCADE;

-- =====================================================================
-- Fin migration 02
-- =====================================================================
