package com.univ.gestiondemandes.model.dao;

import com.univ.gestiondemandes.model.entities.Demande;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface DemandeDAO {

    List<Demande> findByEtudiant(int etudiantId) throws SQLException;

    List<Demande> findAllForAdmin(DemandeFilter filter) throws SQLException;

    boolean updateStatut(int id, com.univ.gestiondemandes.model.enums.StatutDemande nouveau, int adminId) throws SQLException;

    Optional<Demande> findById(int id) throws SQLException;

    int insert(Demande d) throws SQLException;

    boolean update(Demande d) throws SQLException;

    boolean delete(int id) throws SQLException;

    boolean deleteAsAdmin(int id) throws SQLException;
}
