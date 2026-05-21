package com.univ.gestiondemandes.service;

import com.univ.gestiondemandes.model.dao.StatsDAO;
import com.univ.gestiondemandes.model.dao.StatsDAOImpl;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class StatsService {

    private final StatsDAO dao;

    public StatsService()                     { this(new StatsDAOImpl()); }
    public StatsService(StatsDAO dao)         { this.dao = dao; }

    public int total(LocalDate from, LocalDate to, String type) throws SQLException {
        return dao.countTotalDemandes(from, to, type);
    }

    public List<StatsDAO.StatutCount> parStatut(LocalDate from, LocalDate to, String type) throws SQLException {
        return dao.countByStatut(from, to, type);
    }

    public int reclamationsActives() throws SQLException {
        return dao.countReclamationsActives();
    }

    public List<StatsDAO.HandicapCount> parHandicap(LocalDate from, LocalDate to, String type) throws SQLException {
        return dao.countByHandicap(from, to, type);
    }

    public List<StatsDAO.MonthCount> parMois(LocalDate from, LocalDate to, String type) throws SQLException {
        return dao.countByMonth(from, to, type);
    }
}
