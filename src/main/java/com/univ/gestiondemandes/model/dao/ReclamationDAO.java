package com.univ.gestiondemandes.model.dao;

import com.univ.gestiondemandes.model.entities.Reclamation;
import com.univ.gestiondemandes.model.enums.StatutReclamation;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface ReclamationDAO {

    List<Reclamation> findByEtudiant(int etudiantId) throws SQLException;

    List<Reclamation> findAllForAdmin(StatutReclamation filterStatut) throws SQLException;

    Optional<Reclamation> findById(int id) throws SQLException;

    int insert(Reclamation r) throws SQLException;

    boolean update(Reclamation r) throws SQLException;

    boolean delete(int id) throws SQLException;

    boolean deleteAsAdmin(int id) throws SQLException;

    boolean updateStatut(int id, StatutReclamation nouveau, int adminId) throws SQLException;
}
