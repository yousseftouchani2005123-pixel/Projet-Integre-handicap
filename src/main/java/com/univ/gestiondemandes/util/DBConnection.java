package com.univ.gestiondemandes.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class DBConnection {

    private static final Logger LOGGER = Logger.getLogger(DBConnection.class.getName());

    private static Connection connection;

    private static final String URL      = ConfigLoader.get("db.url");
    private static final String USER     = ConfigLoader.get("db.user");
    private static final String PASSWORD = ConfigLoader.get("db.password", "");

    static {
        try {

            Class.forName("org.mariadb.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "Driver MariaDB absent du classpath", e);
        }
    }

    private DBConnection() { }

    public static Connection get() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return connection;
    }

    public static void shutdown() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                }
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Echec fermeture connexion", e);
            }
        }
    }
}
