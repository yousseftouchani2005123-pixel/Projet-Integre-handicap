package com.univ.gestiondemandes.model.dao;

import com.univ.gestiondemandes.model.entities.Administrateur;
import com.univ.gestiondemandes.model.entities.Etudiant;
import com.univ.gestiondemandes.model.entities.Utilisateur;
import com.univ.gestiondemandes.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UtilisateurDAOImpl implements UtilisateurDAO {

    private static final String COLS =
        "u.id, u.nom, u.email, u.login, u.password, u.type_user, u.actif, u.date_creation, " +
        "e.num_etudiant, e.type_handicap, e.filiere, e.telephone, a.poste";

    private static final String SQL_FIND_BY_LOGIN =
        "SELECT " + COLS + " FROM utilisateur u " +
        "LEFT JOIN etudiant e       ON e.id = u.id " +
        "LEFT JOIN administrateur a ON a.id = u.id " +
        "WHERE u.login = ?";

    private static final String SQL_FIND_BY_EMAIL =
        "SELECT " + COLS + " FROM utilisateur u " +
        "LEFT JOIN etudiant e       ON e.id = u.id " +
        "LEFT JOIN administrateur a ON a.id = u.id " +
        "WHERE LOWER(u.email) = LOWER(?)";

    private static final String SQL_FIND_BY_ID =
        "SELECT " + COLS + " FROM utilisateur u " +
        "LEFT JOIN etudiant e       ON e.id = u.id " +
        "LEFT JOIN administrateur a ON a.id = u.id " +
        "WHERE u.id = ?";

    private static final String SQL_FIND_ALL =
        "SELECT " + COLS + " FROM utilisateur u " +
        "LEFT JOIN etudiant e       ON e.id = u.id " +
        "LEFT JOIN administrateur a ON a.id = u.id " +
        "ORDER BY u.type_user DESC, u.nom ASC";

    private static final String SQL_EXISTS_EMAIL =
        "SELECT 1 FROM utilisateur WHERE LOWER(email) = LOWER(?) LIMIT 1";

    private static final String SQL_EXISTS_LOGIN =
        "SELECT 1 FROM utilisateur WHERE login = ? LIMIT 1";

    private static final String SQL_EXISTS_NUM_ETUDIANT =
        "SELECT 1 FROM etudiant WHERE num_etudiant = ? LIMIT 1";

    private static final String SQL_INSERT_UTILISATEUR =
        "INSERT INTO utilisateur (nom, email, login, password, type_user, actif) VALUES (?, ?, ?, ?, ?, ?)";

    private static final String SQL_INSERT_ETUDIANT =
        "INSERT INTO etudiant (id, num_etudiant, type_handicap, filiere, telephone) VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_INSERT_ADMIN =
        "INSERT INTO administrateur (id, poste) VALUES (?, ?)";

    private static final String SQL_UPDATE_USER =
        "UPDATE utilisateur SET nom = ?, email = ?, login = ? WHERE id = ?";

    private static final String SQL_UPDATE_ETUDIANT =
        "UPDATE etudiant SET num_etudiant = ?, type_handicap = ?, filiere = ?, telephone = ? WHERE id = ?";

    private static final String SQL_UPDATE_ADMIN =
        "UPDATE administrateur SET poste = ? WHERE id = ?";

    private static final String SQL_DELETE_USER =
        "DELETE FROM utilisateur WHERE id = ?";

    private static final String SQL_SET_ACTIF =
        "UPDATE utilisateur SET actif = ? WHERE id = ?";

    private static final String SQL_FIND_ALL_CREDENTIALS =
        "SELECT id, password FROM utilisateur";

    private static final String SQL_UPDATE_PASSWORD =
        "UPDATE utilisateur SET password = ? WHERE id = ?";

    private static final String SQL_FIND_ALL_ETUDIANTS_INFO =
        "SELECT u.id, u.nom, e.num_etudiant " +
        "FROM utilisateur u JOIN etudiant e ON e.id = u.id " +
        "ORDER BY u.nom";

    @Override
    public Optional<Utilisateur> findByLogin(String login) throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_BY_LOGIN)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public Optional<Utilisateur> findByEmail(String email) throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_BY_EMAIL)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public Optional<Utilisateur> findById(int id) throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    @Override
    public List<Utilisateur> findAll() throws SQLException {
        List<Utilisateur> out = new ArrayList<>();
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.add(map(rs));
        }
        return out;
    }

    @Override
    public boolean existsByEmail(String email) throws SQLException { return existsByColumn(SQL_EXISTS_EMAIL, email); }
    @Override
    public boolean existsByLogin(String login) throws SQLException { return existsByColumn(SQL_EXISTS_LOGIN, login); }
    @Override
    public boolean existsByNumEtudiant(String num) throws SQLException { return existsByColumn(SQL_EXISTS_NUM_ETUDIANT, num); }

    private boolean existsByColumn(String sql, String value) throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public int insertEtudiant(Etudiant etudiant, String hashedPassword, boolean actif) throws SQLException {
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try {
                int newId = insertUtilisateur(c, etudiant.getNom(), etudiant.getEmail(),
                    etudiant.getLogin(), hashedPassword, "ETUDIANT", actif);
                try (PreparedStatement ps = c.prepareStatement(SQL_INSERT_ETUDIANT)) {
                    ps.setInt(1, newId);
                    ps.setString(2, etudiant.getNumEtudiant());
                    ps.setString(3, etudiant.getTypeHandicap());
                    ps.setString(4, etudiant.getFiliere());
                    ps.setString(5, etudiant.getTelephone());
                    ps.executeUpdate();
                }
                c.commit();
                return newId;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    @Override
    public int insertAdministrateur(Administrateur admin, String hashedPassword) throws SQLException {
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try {
                int newId = insertUtilisateur(c, admin.getNom(), admin.getEmail(),
                    admin.getLogin(), hashedPassword, "ADMINISTRATEUR", true);
                try (PreparedStatement ps = c.prepareStatement(SQL_INSERT_ADMIN)) {
                    ps.setInt(1, newId);
                    ps.setString(2, admin.getPoste());
                    ps.executeUpdate();
                }
                c.commit();
                return newId;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    private static int insertUtilisateur(Connection c, String nom, String email, String login,
                                          String hashedPwd, String typeUser, boolean actif) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                SQL_INSERT_UTILISATEUR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nom);
            ps.setString(2, email);
            ps.setString(3, login);
            ps.setString(4, hashedPwd);
            ps.setString(5, typeUser);
            ps.setBoolean(6, actif);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (!keys.next()) throw new SQLException("Aucune cle generee pour utilisateur");
                return keys.getInt(1);
            }
        }
    }

    @Override
    public boolean update(Utilisateur u) throws SQLException {
        try (Connection c = DBConnection.get()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(SQL_UPDATE_USER)) {
                    ps.setString(1, u.getNom());
                    ps.setString(2, u.getEmail());
                    ps.setString(3, u.getLogin());
                    ps.setInt(4, u.getId());
                    if (ps.executeUpdate() == 0) {
                        c.rollback();
                        return false;
                    }
                }

                if (u instanceof Etudiant et) {
                    try (PreparedStatement ps = c.prepareStatement(SQL_UPDATE_ETUDIANT)) {
                        ps.setString(1, et.getNumEtudiant());
                        ps.setString(2, et.getTypeHandicap());
                        ps.setString(3, et.getFiliere());
                        ps.setString(4, et.getTelephone());
                        ps.setInt(5, u.getId());
                        ps.executeUpdate();
                    }
                } else if (u instanceof Administrateur ad) {
                    try (PreparedStatement ps = c.prepareStatement(SQL_UPDATE_ADMIN)) {
                        ps.setString(1, ad.getPoste());
                        ps.setInt(2, u.getId());
                        ps.executeUpdate();
                    }
                }
                c.commit();
                return true;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(SQL_DELETE_USER)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean setActif(int id, boolean actif) throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(SQL_SET_ACTIF)) {
            ps.setBoolean(1, actif);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<Credentials> findAllCredentials() throws SQLException {
        List<Credentials> out = new ArrayList<>();
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_ALL_CREDENTIALS);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(new Credentials(rs.getInt("id"), rs.getString("password")));
            }
        }
        return out;
    }

    @Override
    public void updatePassword(int id, String hashedPassword) throws SQLException {
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(SQL_UPDATE_PASSWORD)) {
            ps.setString(1, hashedPassword);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    @Override
    public List<EtudiantInfo> findAllEtudiantsInfo() throws SQLException {
        List<EtudiantInfo> out = new ArrayList<>();
        try (Connection c = DBConnection.get();
             PreparedStatement ps = c.prepareStatement(SQL_FIND_ALL_ETUDIANTS_INFO);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                out.add(new EtudiantInfo(rs.getInt("id"), rs.getString("nom"), rs.getString("num_etudiant")));
            }
        }
        return out;
    }

    private static Utilisateur map(ResultSet rs) throws SQLException {
        String type   = rs.getString("type_user");
        int id        = rs.getInt("id");
        String nom    = rs.getString("nom");
        String email  = rs.getString("email");
        String login  = rs.getString("login");
        String pwd    = rs.getString("password");
        boolean actif = rs.getBoolean("actif");
        Timestamp ts  = rs.getTimestamp("date_creation");
        LocalDateTime created = ts != null ? ts.toLocalDateTime() : null;

        Utilisateur u;
        if ("ETUDIANT".equals(type)) {
            Etudiant e = new Etudiant(id, nom, email, login, pwd, created,
                rs.getString("num_etudiant"),
                rs.getString("type_handicap"));
            e.setFiliere(rs.getString("filiere"));
            e.setTelephone(rs.getString("telephone"));
            u = e;
        } else {
            u = new Administrateur(id, nom, email, login, pwd, created,
                rs.getString("poste"));
        }
        u.setActif(actif);
        return u;
    }
}
