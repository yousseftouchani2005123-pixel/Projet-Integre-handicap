package com.univ.gestiondemandes.model.dao;

import com.univ.gestiondemandes.model.entities.ChangementStatut;
import com.univ.gestiondemandes.model.enums.CibleHistorique;

import java.sql.SQLException;
import java.util.List;

public interface HistoriqueStatutDAO {

    int insert(ChangementStatut c) throws SQLException;

    List<ChangementStatut> findByCible(CibleHistorique type, int cibleId) throws SQLException;
}
