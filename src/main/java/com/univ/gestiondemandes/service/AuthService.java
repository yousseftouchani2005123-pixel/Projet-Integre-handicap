package com.univ.gestiondemandes.service;

import com.univ.gestiondemandes.model.dao.UtilisateurDAO;
import com.univ.gestiondemandes.model.dao.UtilisateurDAOImpl;
import com.univ.gestiondemandes.model.entities.Utilisateur;
import com.univ.gestiondemandes.util.PasswordHasher;
import com.univ.gestiondemandes.util.Validators;

import java.sql.SQLException;
import java.util.Optional;

public class AuthService {

    private final UtilisateurDAO dao;

    public AuthService() {
        this(new UtilisateurDAOImpl());
    }

    public AuthService(UtilisateurDAO dao) {
        this.dao = dao;
    }

    public Optional<Utilisateur> authenticate(String login, String password) throws SQLException {
        if (Validators.isBlank(login) || Validators.isBlank(password)) {
            return Optional.empty();
        }
        Optional<Utilisateur> user = dao.findByLogin(login.trim());
        return verifyPassword(user, password);
    }

    public Optional<Utilisateur> authenticateByEmail(String email, String password) throws SQLException {
        if (Validators.isBlank(email) || Validators.isBlank(password)) {
            return Optional.empty();
        }
        Optional<Utilisateur> user = dao.findByEmail(email.trim());
        return verifyPassword(user, password);
    }

    private Optional<Utilisateur> verifyPassword(Optional<Utilisateur> user, String password) {
        if (user.isEmpty()) return Optional.empty();
        Utilisateur u = user.get();
        if (!PasswordHasher.verify(password, u.getPassword())) return Optional.empty();

        if (!u.isActif()) {
            throw new AccountInactiveException();
        }
        return user;
    }
}
