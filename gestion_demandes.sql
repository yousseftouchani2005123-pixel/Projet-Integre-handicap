-- =====================================================================
-- Script de création de la base de données
-- Système de gestion des demandes et réclamations (étudiants en situation
-- de handicap)
-- Compatible : XAMPP / MySQL / MariaDB
-- =====================================================================

DROP DATABASE IF EXISTS gestion_demandes;
CREATE DATABASE gestion_demandes
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
USE gestion_demandes;

-- =====================================================================
-- Table : utilisateur  (classe abstraite -> table parent)
-- =====================================================================
CREATE TABLE utilisateur (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    nom         VARCHAR(100) NOT NULL,
    email       VARCHAR(150) NOT NULL UNIQUE,
    login       VARCHAR(50)  NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    type_user   ENUM('ETUDIANT','ADMINISTRATEUR') NOT NULL,
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- =====================================================================
-- Table : etudiant  (hérite de utilisateur)
-- =====================================================================
CREATE TABLE etudiant (
    id              INT PRIMARY KEY,
    num_etudiant    VARCHAR(20)  NOT NULL UNIQUE,
    type_handicap   VARCHAR(100) NOT NULL,
    CONSTRAINT fk_etudiant_utilisateur
        FOREIGN KEY (id) REFERENCES utilisateur(id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =====================================================================
-- Table : administrateur  (hérite de utilisateur)
-- =====================================================================
CREATE TABLE administrateur (
    id      INT PRIMARY KEY,
    poste   VARCHAR(100) NOT NULL,
    CONSTRAINT fk_admin_utilisateur
        FOREIGN KEY (id) REFERENCES utilisateur(id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =====================================================================
-- Table : demande
-- Soumise par un étudiant, validée/gérée par un administrateur
-- =====================================================================
CREATE TABLE demande (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    type            VARCHAR(80)  NOT NULL,
    description     TEXT         NOT NULL,
    date_creation   DATE         NOT NULL DEFAULT (CURRENT_DATE),
    statut          ENUM('EN_ATTENTE','EN_COURS','VALIDEE','REJETEE')
                    NOT NULL DEFAULT 'EN_ATTENTE',
    etudiant_id     INT NOT NULL,
    admin_id        INT NULL,
    CONSTRAINT fk_demande_etudiant
        FOREIGN KEY (etudiant_id) REFERENCES etudiant(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_demande_admin
        FOREIGN KEY (admin_id) REFERENCES administrateur(id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =====================================================================
-- Table : reclamation
-- Saisie par un étudiant, traitée par un administrateur
-- =====================================================================
CREATE TABLE reclamation (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    sujet           VARCHAR(150) NOT NULL,
    contenu         TEXT         NOT NULL,
    date_creation   DATE         NOT NULL DEFAULT (CURRENT_DATE),
    statut          ENUM('NOUVELLE','EN_TRAITEMENT','RESOLUE','CLOTUREE')
                    NOT NULL DEFAULT 'NOUVELLE',
    etudiant_id     INT NOT NULL,
    admin_id        INT NULL,
    CONSTRAINT fk_reclamation_etudiant
        FOREIGN KEY (etudiant_id) REFERENCES etudiant(id)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_reclamation_admin
        FOREIGN KEY (admin_id) REFERENCES administrateur(id)
        ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =====================================================================
-- Table : piece_justificative  (composition avec demande)
-- =====================================================================
CREATE TABLE piece_justificative (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    nom_fichier  VARCHAR(255) NOT NULL,
    url          VARCHAR(500) NOT NULL,
    demande_id   INT NOT NULL,
    CONSTRAINT fk_piece_demande
        FOREIGN KEY (demande_id) REFERENCES demande(id)
        ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

-- =====================================================================
-- Index utiles
-- =====================================================================
CREATE INDEX idx_demande_statut       ON demande(statut);
CREATE INDEX idx_reclamation_statut   ON reclamation(statut);
CREATE INDEX idx_demande_etudiant     ON demande(etudiant_id);
CREATE INDEX idx_reclamation_etudiant ON reclamation(etudiant_id);

-- =====================================================================
-- Données de test (à supprimer en production)
-- Mots de passe en clair pour la démo — à hasher (bcrypt) côté appli
-- =====================================================================

-- Administrateur
INSERT INTO utilisateur (nom, email, login, password, type_user)
VALUES ('Admin Principal', 'admin@univ.ma', 'admin', 'admin123', 'ADMINISTRATEUR');
INSERT INTO administrateur (id, poste)
VALUES (LAST_INSERT_ID(), 'Responsable du service handicap');

-- Étudiant 1
INSERT INTO utilisateur (nom, email, login, password, type_user)
VALUES ('Mohamed Alami', 'm.alami@etu.univ.ma', 'malami', 'pass123', 'ETUDIANT');
INSERT INTO etudiant (id, num_etudiant, type_handicap)
VALUES (LAST_INSERT_ID(), 'E2024001', 'Handicap moteur');

-- Étudiant 2
INSERT INTO utilisateur (nom, email, login, password, type_user)
VALUES ('Sara Bennani', 's.bennani@etu.univ.ma', 'sbennani', 'pass456', 'ETUDIANT');
INSERT INTO etudiant (id, num_etudiant, type_handicap)
VALUES (LAST_INSERT_ID(), 'E2024002', 'Handicap visuel');

-- Demande exemple
INSERT INTO demande (type, description, statut, etudiant_id, admin_id)
VALUES ('Tiers-temps examen',
        'Demande d''un tiers-temps supplémentaire pour les examens du S2.',
        'EN_ATTENTE', 2, 1);

INSERT INTO piece_justificative (nom_fichier, url, demande_id)
VALUES ('certificat_medical.pdf', '/uploads/certificat_medical.pdf', LAST_INSERT_ID());

-- Réclamation exemple
INSERT INTO reclamation (sujet, contenu, statut, etudiant_id, admin_id)
VALUES ('Accès amphi A bloqué',
        'La rampe d''accès est inutilisable depuis 2 semaines.',
        'NOUVELLE', 3, 1);

-- =====================================================================
-- Fin du script
-- =====================================================================
