package com.univ.gestiondemandes.service;

import com.univ.gestiondemandes.model.dao.UtilisateurDAO;
import com.univ.gestiondemandes.model.dao.UtilisateurDAOImpl;
import com.univ.gestiondemandes.util.PasswordHasher;

import java.sql.SQLException;
import java.util.logging.Logger;

public final class Bootstrap {

    private static final Logger LOGGER = Logger.getLogger(Bootstrap.class.getName());

    private Bootstrap() { }

    public static void hashPlainPasswordsIfNeeded() throws SQLException {
        UtilisateurDAO dao = new UtilisateurDAOImpl();
        int upgraded = 0;
        for (UtilisateurDAO.Credentials row : dao.findAllCredentials()) {
            if (!PasswordHasher.isBcryptHash(row.password())) {
                String hashed = PasswordHasher.hash(row.password());
                dao.updatePassword(row.id(), hashed);
                upgraded++;
            }
        }
        if (upgraded > 0) {
            LOGGER.info("Bootstrap : " + upgraded + " mot(s) de passe en clair migre(s) vers BCrypt.");
        }
    }
}
