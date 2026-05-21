package com.univ.gestiondemandes.model.dao;

import com.univ.gestiondemandes.model.enums.StatutDemande;
import com.univ.gestiondemandes.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class StatsDAOImpl implements StatsDAO {

    private static final String SQL_TOTAL =
        "SELECT COUNT(*) AS n FROM demande d WHERE 1=1 ";

    private static final String SQL_BY_STATUT =
        "SELECT d.statut, COUNT(*) AS n FROM demande d WHERE 1=1 ";

    private static final String SQL_RECLAMATIONS_ACTIVES =
        "SELECT COUNT(*) AS n FROM reclamation WHERE statut IN ('NOUVELLE','EN_TRAITEMENT')";

    private static final String SQL_BY_HANDICAP =
        "SELECT e.type_handicap, COUNT(*) AS n " +
        "FROM demande d JOIN etudiant e ON e.id = d.etudiant_id WHERE 1=1 ";

    private static final String SQL_BY_MONTH =
        "SELECT DATE_FORMAT(d.date_creation, '%Y-%m') AS ym, COUNT(*) AS n " +
        "FROM demande d WHERE 1=1 ";

    @Override
    public int countTotalDemandes(LocalDate from, LocalDate to, String type) throws SQLException {
        StringBuilder sql = new StringBuilder(SQL_TOTAL);
        List<Object> p = new ArrayList<>();
        appendDateAndType(sql, p, from, to, type, "d");
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            bind(ps, p);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("n") : 0;
            }
        }
    }

    @Override
    public List<StatutCount> countByStatut(LocalDate from, LocalDate to, String type) throws SQLException {
        StringBuilder sql = new StringBuilder(SQL_BY_STATUT);
        List<Object> p = new ArrayList<>();
        appendDateAndType(sql, p, from, to, type, "d");
        sql.append("GROUP BY d.statut");

        List<StatutCount> out = new ArrayList<>();
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            bind(ps, p);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new StatutCount(StatutDemande.valueOf(rs.getString("statut")), rs.getInt("n")));
                }
            }
        }
        return out;
    }

    @Override
    public int countReclamationsActives() throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(SQL_RECLAMATIONS_ACTIVES);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt("n") : 0;
        }
    }

    @Override
    public List<HandicapCount> countByHandicap(LocalDate from, LocalDate to, String type) throws SQLException {
        StringBuilder sql = new StringBuilder(SQL_BY_HANDICAP);
        List<Object> p = new ArrayList<>();
        appendDateAndType(sql, p, from, to, type, "d");
        sql.append("GROUP BY e.type_handicap ORDER BY n DESC");

        List<HandicapCount> out = new ArrayList<>();
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            bind(ps, p);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new HandicapCount(rs.getString("type_handicap"), rs.getInt("n")));
                }
            }
        }
        return out;
    }

    @Override
    public List<MonthCount> countByMonth(LocalDate from, LocalDate to, String type) throws SQLException {
        StringBuilder sql = new StringBuilder(SQL_BY_MONTH);
        List<Object> p = new ArrayList<>();
        appendDateAndType(sql, p, from, to, type, "d");
        sql.append("GROUP BY ym ORDER BY ym ASC");

        List<MonthCount> out = new ArrayList<>();
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            bind(ps, p);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new MonthCount(rs.getString("ym"), rs.getInt("n")));
                }
            }
        }
        return out;
    }

    private static void appendDateAndType(StringBuilder sql, List<Object> params,
                                          LocalDate from, LocalDate to, String type, String alias) {
        if (from != null) { sql.append("AND ").append(alias).append(".date_creation >= ? "); params.add(Date.valueOf(from)); }
        if (to != null)   { sql.append("AND ").append(alias).append(".date_creation <= ? "); params.add(Date.valueOf(to)); }
        if (type != null && !type.isBlank()) { sql.append("AND ").append(alias).append(".type = ? "); params.add(type); }
    }

    private static void bind(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
    }
}
