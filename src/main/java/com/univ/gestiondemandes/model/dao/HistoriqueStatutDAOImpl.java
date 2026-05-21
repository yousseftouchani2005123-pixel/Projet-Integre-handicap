package com.univ.gestiondemandes.model.dao;

import com.univ.gestiondemandes.model.entities.ChangementStatut;
import com.univ.gestiondemandes.model.enums.CibleHistorique;
import com.univ.gestiondemandes.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class HistoriqueStatutDAOImpl implements HistoriqueStatutDAO {

    private static final String SQL_INSERT =
        "INSERT INTO historique_statut (cible_type, cible_id, ancien_statut, nouveau_statut, admin_id, commentaire) " +
        "VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SQL_FIND_BY_CIBLE =
        "SELECT h.id, h.cible_type, h.cible_id, h.ancien_statut, h.nouveau_statut, " +
        "       h.admin_id, h.commentaire, h.date_changement, u.nom AS admin_nom " +
        "FROM historique_statut h " +
        "LEFT JOIN administrateur a ON a.id = h.admin_id " +
        "LEFT JOIN utilisateur u    ON u.id = a.id " +
        "WHERE h.cible_type = ? AND h.cible_id = ? " +
        "ORDER BY h.date_changement DESC, h.id DESC";

    @Override
    public int insert(ChangementStatut c) throws SQLException {
        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getCibleType().name());
            ps.setInt(2, c.getCibleId());
            if (c.getAncienStatut() == null) ps.setNull(3, Types.VARCHAR);
            else                              ps.setString(3, c.getAncienStatut());
            ps.setString(4, c.getNouveauStatut());
            if (c.getAdminId() == null) ps.setNull(5, Types.INTEGER);
            else                         ps.setInt(5, c.getAdminId());
            if (c.getCommentaire() == null || c.getCommentaire().isBlank()) ps.setNull(6, Types.VARCHAR);
            else                                                            ps.setString(6, c.getCommentaire());

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("Insert historique : aucun id genere");
    }

    @Override
    public List<ChangementStatut> findByCible(CibleHistorique type, int cibleId) throws SQLException {
        List<ChangementStatut> out = new ArrayList<>();
        try (Connection conn = DBConnection.get();
             PreparedStatement ps = conn.prepareStatement(SQL_FIND_BY_CIBLE)) {
            ps.setString(1, type.name());
            ps.setInt(2, cibleId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ChangementStatut c = new ChangementStatut();
                    c.setId(rs.getInt("id"));
                    c.setCibleType(CibleHistorique.valueOf(rs.getString("cible_type")));
                    c.setCibleId(rs.getInt("cible_id"));
                    c.setAncienStatut(rs.getString("ancien_statut"));
                    c.setNouveauStatut(rs.getString("nouveau_statut"));
                    int adm = rs.getInt("admin_id");
                    c.setAdminId(rs.wasNull() ? null : adm);
                    c.setCommentaire(rs.getString("commentaire"));
                    Timestamp ts = rs.getTimestamp("date_changement");
                    c.setDateChangement(ts != null ? ts.toLocalDateTime() : null);
                    c.setAdminNom(rs.getString("admin_nom"));
                    out.add(c);
                }
            }
        }
        return out;
    }
}
