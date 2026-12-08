package com.unisphere.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Centralise la configuration et l'ouverture des connexions JDBC vers MySQL 8.4.
 */
public final class DatabaseConfig {

    private static final String PROPERTIES_FILE = "db.properties";
    private static final Properties PROPERTIES = new Properties();

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Pilote JDBC MySQL introuvable dans le classpath.", e);
        }

        try (InputStream input = DatabaseConfig.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE)) {
            if (input != null) {
                PROPERTIES.load(input);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de lire le fichier " + PROPERTIES_FILE, e);
        }
    }

    private DatabaseConfig() {
    }

    public static Connection getConnection() throws SQLException {
        String url = resolveSetting("UNISPHERE_DB_URL", "db.url");
        String user = resolveSetting("UNISPHERE_DB_USER", "db.user");
        String password = resolveSetting("UNISPHERE_DB_PASSWORD", "db.password");
        return DriverManager.getConnection(url, user, password);
    }

    public static boolean isDatabaseReachable() {
        try (Connection connection = getConnection()) {
            return connection != null && connection.isValid(2);
        } catch (SQLException e) {
            return false;
        }
    }

    private static String resolveSetting(String envKey, String propKey) {
        String envValue = System.getenv(envKey);
        if (envValue != null && !envValue.isBlank()) {
            return envValue;
        }
        return PROPERTIES.getProperty(propKey, "");
    }
}
