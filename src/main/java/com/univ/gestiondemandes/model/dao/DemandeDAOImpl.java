package com.univ.gestiondemandes.model.dao;

import com.univ.gestiondemandes.model.entities.Demande;
import com.univ.gestiondemandes.model.enums.Priorite;
import com.univ.gestiondemandes.model.enums.StatutDemande;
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

public class DemandeDAOImpl implements DemandeDAO {

    private static final String COLS =
        "d.id, d.type, d.description, d.date_souhaitee, d.priorite, " +
        "d.date_creation, d.statut, d.etudiant_id, d.admin_id";

    private static final String SQL_FIND_BY_ETUDIANT =
        "SELECT " + COLS + ", " +
        "       (SELECT COUNT(*) FROM piece_justificative p WHERE p.demande_id = d.id) AS pieces_count " +
        "FROM demande d " +
        "WHERE d.etudiant_id = ? " +
        "ORDER BY d.date_creation DESC, d.id DESC";

    private static final String SQL_FIND_BY_ID =
        "SELECT " + COLS + " FROM demande d WHERE d.id = ?";

    private static final String SQL_INSERT =
        "INSERT INTO demande (type, description, date_souhaitee, priorite, statut, etudiant_id, admin_id) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
        "UPDATE demande SET type = ?, description = ?, date_souhaitee = ?, priorite = ? " +
        "WHERE id = ? AND statut = 'EN_ATTENTE'";

    private static final String SQL_DELETE =
        "DELETE FROM demande WHERE id = ? AND statut = 'EN_ATTENTE'";

    private static final String SQL_DELETE_ADMIN =
        "DELETE FROM demande WHERE id = ?";

    private static final String SQL_FIND_ADMIN_BASE =
        "SELECT " + COLS + ", " +
        "       (SELECT COUNT(*) FROM piece_justificative p WHERE p.demande_id = d.id) AS pieces_count, " +
        "       u.nom AS etudiant_nom, e.num_etudiant " +
        "FROM demande d " +
        "JOIN etudiant e    ON e.id = d.etudiant_id " +
        "JOIN utilisateur u ON u.id = e.id ";

    private static final String SQL_UPDATE_STATUT =
        "UPDATE demande SET statut = ?, admin_id = ? WHERE id = ?";

    @Override
    public List<Demande> findByEtudiant(int etudiantId) throws SQLException {
        List<Demande> out = new ArrayList<>();
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_BY_ETUDIANT)) {
            ps.setInt(1, etudiantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Demande d = map(rs);
                    d.setPiecesCount(rs.getInt("pieces_count"));
                    out.add(d);
                }
            }
        }
        return out;
    }

    @Override
    public Optional<Demande> findById(int id) throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public int insert(Demande d) throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, d.getType());
            ps.setString(2, d.getDescription());
            if (d.getDateSouhaitee() == null) ps.setNull(3, Types.DATE);
            else                              ps.setDate(3, Date.valueOf(d.getDateSouhaitee()));
            ps.setString(4, (d.getPriorite() != null ? d.getPriorite() : Priorite.MOYENNE).name());
            ps.setString(5, d.getStatut() != null ? d.getStatut().name() : StatutDemande.EN_ATTENTE.name());
            ps.setInt(6, d.getEtudiantId());
            if (d.getAdminId() == null) ps.setNull(7, Types.INTEGER);
            else                        ps.setInt(7, d.getAdminId());

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("Insert demande : aucun id genere");
    }

    @Override
    public boolean update(Demande d) throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(SQL_UPDATE)) {
            ps.setString(1, d.getType());
            ps.setString(2, d.getDescription());
            if (d.getDateSouhaitee() == null) ps.setNull(3, Types.DATE);
            else                              ps.setDate(3, Date.valueOf(d.getDateSouhaitee()));
            ps.setString(4, (d.getPriorite() != null ? d.getPriorite() : Priorite.MOYENNE).name());
            ps.setInt(5, d.getId());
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
    public List<Demande> findAllForAdmin(DemandeFilter filter) throws SQLException {
        StringBuilder sql = new StringBuilder(SQL_FIND_ADMIN_BASE).append("WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (filter.statut() != null)     { sql.append("AND d.statut = ? ");        params.add(filter.statut().name()); }
        if (filter.type() != null
            && !filter.type().isBlank()) { sql.append("AND d.type = ? ");          params.add(filter.type()); }
        if (filter.etudiantId() != null) { sql.append("AND d.etudiant_id = ? ");   params.add(filter.etudiantId()); }
        if (filter.from() != null)       { sql.append("AND d.date_creation >= ? "); params.add(Date.valueOf(filter.from())); }
        if (filter.to() != null)         { sql.append("AND d.date_creation <= ? "); params.add(Date.valueOf(filter.to())); }
        sql.append("ORDER BY d.date_creation DESC, d.id DESC");

        List<Demande> out = new ArrayList<>();
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) out.add(mapAdmin(rs));
            }
        }
        return out;
    }

    @Override
    public boolean updateStatut(int id, StatutDemande nouveau, int adminId) throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(SQL_UPDATE_STATUT)) {
            ps.setString(1, nouveau.name());
            ps.setInt(2, adminId);
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        }
    }

    private static Demande mapAdmin(ResultSet rs) throws SQLException {
        Demande d = map(rs);
        d.setPiecesCount(rs.getInt("pieces_count"));
        d.setEtudiantNom(rs.getString("etudiant_nom"));
        d.setNumEtudiant(rs.getString("num_etudiant"));
        return d;
    }

    private static Demande map(ResultSet rs) throws SQLException {
        Demande d = new Demande();
        d.setId(rs.getInt("id"));
        d.setType(rs.getString("type"));
        d.setDescription(rs.getString("description"));
        Date ds = rs.getDate("date_souhaitee");
        d.setDateSouhaitee(ds != null ? ds.toLocalDate() : null);
        String p = rs.getString("priorite");
        d.setPriorite(p != null ? Priorite.valueOf(p) : Priorite.MOYENNE);
        Date dt = rs.getDate("date_creation");
        d.setDateCreation(dt != null ? dt.toLocalDate() : null);
        d.setStatut(StatutDemande.valueOf(rs.getString("statut")));
        d.setEtudiantId(rs.getInt("etudiant_id"));
        int adminId = rs.getInt("admin_id");
        d.setAdminId(rs.wasNull() ? null : adminId);
        return d;
    }
}
