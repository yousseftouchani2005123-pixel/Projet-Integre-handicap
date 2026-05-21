package com.univ.gestiondemandes.model.dao;

import com.univ.gestiondemandes.model.entities.PieceJustificative;
import com.univ.gestiondemandes.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PieceJustificativeDAOImpl implements PieceJustificativeDAO {

    private static final String SQL_FIND_BY_DEMANDE =
        "SELECT id, nom_fichier, url, demande_id FROM piece_justificative WHERE demande_id = ? ORDER BY id";

    private static final String SQL_INSERT =
        "INSERT INTO piece_justificative (nom_fichier, url, demande_id) VALUES (?, ?, ?)";

    private static final String SQL_DELETE =
        "DELETE FROM piece_justificative WHERE id = ?";

    @Override
    public List<PieceJustificative> findByDemande(int demandeId) throws SQLException {
        List<PieceJustificative> out = new ArrayList<>();
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_BY_DEMANDE)) {
            ps.setInt(1, demandeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(new PieceJustificative(
                        rs.getInt("id"),
                        rs.getString("nom_fichier"),
                        rs.getString("url"),
                        rs.getInt("demande_id")
                    ));
                }
            }
        }
        return out;
    }

    @Override
    public int insert(PieceJustificative p) throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(SQL_INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNomFichier());
            ps.setString(2, p.getUrl());
            ps.setInt(3, p.getDemandeId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("Insert piece : aucun id genere");
    }

    @Override
    public boolean delete(int id) throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(SQL_DELETE)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
