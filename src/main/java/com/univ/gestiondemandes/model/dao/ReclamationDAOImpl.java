package com.univ.gestiondemandes.model.dao;

import com.univ.gestiondemandes.model.entities.Reclamation;
import com.univ.gestiondemandes.model.enums.StatutReclamation;
import com.univ.gestiondemandes.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReclamationDAOImpl implements ReclamationDAO {

    private static final String COLS =
        "r.id, r.sujet, r.contenu, r.date_creation, r.statut, r.etudiant_id, r.admin_id";

    private static final String SQL_FIND_BY_ETUDIANT =
        "SELECT " + COLS + " FROM reclamation r " +
        "WHERE r.etudiant_id = ? " +
        "ORDER BY r.date_creation DESC, r.id DESC";

    private static final String SQL_FIND_ALL_ADMIN_BASE =
        "SELECT " + COLS + ", u.nom AS etudiant_nom, e.num_etudiant " +
        "FROM reclamation r " +
        "JOIN etudiant e   ON e.id = r.etudiant_id " +
        "JOIN utilisateur u ON u.id = e.id ";

    private static final String SQL_FIND_BY_ID =
        "SELECT " + COLS + " FROM reclamation r WHERE r.id = ?";

    private static final String SQL_INSERT =
        "INSERT INTO reclamation (sujet, contenu, statut, etudiant_id, admin_id) VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
        "UPDATE reclamation SET sujet = ?, contenu = ? " +
        "WHERE id = ? AND statut = 'NOUVELLE'";

    private static final String SQL_DELETE =
        "DELETE FROM reclamation WHERE id = ? AND statut = 'NOUVELLE'";

    private static final String SQL_DELETE_ADMIN =
        "DELETE FROM reclamation WHERE id = ?";

    private static final String SQL_UPDATE_STATUT =
        "UPDATE reclamation SET statut = ?, admin_id = ? WHERE id = ?";

    @Override
    public List<Reclamation> findByEtudiant(int etudiantId) throws SQLException {
        List<Reclamation> out = new ArrayList<>();
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_BY_ETUDIANT)) {
            ps.setInt(1, etudiantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(map(rs, false));
            }
        }
        return out;
    }

    @Override
    public List<Reclamation> findAllForAdmin(StatutReclamation filterStatut) throws SQLException {
        StringBuilder sql = new StringBuilder(SQL_FIND_ALL_ADMIN_BASE);
        if (filterStatut != null) sql.append("WHERE r.statut = ? ");
        sql.append("ORDER BY r.date_creation DESC, r.id DESC");

        List<Reclamation> out = new ArrayList<>();
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            if (filterStatut != null) ps.setString(1, filterStatut.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(map(rs, true));
            }
        }
        return out;
    }

    @Override
    public Optional<Reclamation> findById(int id) throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs, false)) : Optional.empty();
            }
        }
    }

    @Override
    public int insert(Reclamation r) throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, r.getSujet());
            ps.setString(2, r.getContenu());
            ps.setString(3, r.getStatut() != null ? r.getStatut().name() : StatutReclamation.NOUVELLE.name());
            ps.setInt(4, r.getEtudiantId());
            if (r.getAdminId() == null) ps.setNull(5, Types.INTEGER);
            else                        ps.setInt(5, r.getAdminId());

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("Insert reclamation : aucun id genere");
    }

    @Override
    public boolean update(Reclamation r) throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, r.getSujet());
            ps.setString(2, r.getContenu());
            ps.setInt(3, r.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(SQL_DELETE)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteAsAdmin(int id) throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(SQL_DELETE_ADMIN)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updateStatut(int id, StatutReclamation nouveau, int adminId) throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(SQL_UPDATE_STATUT)) {
            ps.setString(1, nouveau.name());
            ps.setInt(2, adminId);
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        }
    }

    private static Reclamation map(ResultSet rs, boolean withJoin) throws SQLException {
        Reclamation r = new Reclamation();
        r.setId(rs.getInt("id"));
        r.setSujet(rs.getString("sujet"));
        r.setContenu(rs.getString("contenu"));
        Date dt = rs.getDate("date_creation");
        r.setDateCreation(dt != null ? dt.toLocalDate() : null);
        r.setStatut(StatutReclamation.valueOf(rs.getString("statut")));
        r.setEtudiantId(rs.getInt("etudiant_id"));
        int adminId = rs.getInt("admin_id");
        r.setAdminId(rs.wasNull() ? null : adminId);
        if (withJoin) {
            r.setEtudiantNom(rs.getString("etudiant_nom"));
            r.setNumEtudiant(rs.getString("num_etudiant"));
        }
        return r;
    }
}
