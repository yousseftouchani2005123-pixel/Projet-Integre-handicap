package com.univ.gestiondemandes.model.dao;

import com.univ.gestiondemandes.model.entities.Administrateur;
import com.univ.gestiondemandes.model.entities.Etudiant;
import com.univ.gestiondemandes.model.entities.Utilisateur;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface UtilisateurDAO {

    Optional<Utilisateur> findByLogin(String login) throws SQLException;

    Optional<Utilisateur> findByEmail(String email) throws SQLException;

    boolean existsByEmail(String email) throws SQLException;
    boolean existsByLogin(String login) throws SQLException;
    boolean existsByNumEtudiant(String numEtudiant) throws SQLException;

    Optional<Utilisateur> findById(int id) throws SQLException;

    List<Utilisateur> findAll() throws SQLException;

    int insertEtudiant(Etudiant etudiant, String hashedPassword, boolean actif) throws SQLException;

    int insertAdministrateur(Administrateur admin, String hashedPassword) throws SQLException;

    boolean update(Utilisateur u) throws SQLException;

    boolean delete(int id) throws SQLException;

    boolean setActif(int id, boolean actif) throws SQLException;

    List<Credentials> findAllCredentials() throws SQLException;

    void updatePassword(int id, String hashedPassword) throws SQLException;

    List<EtudiantInfo> findAllEtudiantsInfo() throws SQLException;

    record Credentials(int id, String password) { }

    record EtudiantInfo(int id, String nom, String numEtudiant) {
        public String displayName() { return nom + " (" + numEtudiant + ")"; }
    }
}
