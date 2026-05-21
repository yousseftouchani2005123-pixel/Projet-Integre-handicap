package com.univ.gestiondemandes.model.dao;

import com.univ.gestiondemandes.model.enums.StatutDemande;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface StatsDAO {

    record StatutCount(StatutDemande statut, int count) { }

    record HandicapCount(String typeHandicap, int count) { }

    record MonthCount(String yyyymm, int count) { }

    int countTotalDemandes(LocalDate from, LocalDate to, String type) throws SQLException;

    List<StatutCount> countByStatut(LocalDate from, LocalDate to, String type) throws SQLException;

    int countReclamationsActives() throws SQLException;

    List<HandicapCount> countByHandicap(LocalDate from, LocalDate to, String type) throws SQLException;

    List<MonthCount> countByMonth(LocalDate from, LocalDate to, String type) throws SQLException;
}
