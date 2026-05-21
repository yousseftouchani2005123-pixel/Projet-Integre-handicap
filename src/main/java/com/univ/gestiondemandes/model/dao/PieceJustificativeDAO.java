package com.univ.gestiondemandes.model.dao;

import com.univ.gestiondemandes.model.entities.PieceJustificative;

import java.sql.SQLException;
import java.util.List;

public interface PieceJustificativeDAO {

    List<PieceJustificative> findByDemande(int demandeId) throws SQLException;

    int insert(PieceJustificative p) throws SQLException;

    boolean delete(int id) throws SQLException;
}
