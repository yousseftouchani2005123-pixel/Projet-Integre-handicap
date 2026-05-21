-- =====================================================================
-- Migration additive : historique des changements de statut
-- A executer une seule fois sur une BD existante (sans casser les donnees).
--   mysql -u root gestion_demandes < migrations/01_add_historique.sql
-- =====================================================================
USE gestion_demandes;

CREATE TABLE IF NOT EXISTS historique_statut (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    cible_type      ENUM('DEMANDE','RECLAMATION') NOT NULL,
    cible_id        INT NOT NULL,
    ancien_statut   VARCHAR(20),
    nouveau_statut  VARCHAR(20) NOT NULL,
    admin_id        INT NULL,
    commentaire     TEXT,
    date_changement TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_hist_cible (cible_type, cible_id),
    CONSTRAINT fk_hist_admin
        FOREIGN KEY (admin_id) REFERENCES administrateur(id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;
