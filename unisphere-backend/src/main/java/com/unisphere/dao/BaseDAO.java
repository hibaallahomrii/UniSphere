package com.unisphere.dao;

import com.unisphere.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Classe socle pour les DAO JDBC afin de mutualiser l'accès aux connexions MySQL.
 */
public abstract class BaseDAO {

    protected Connection getConnection() throws SQLException {
        return DatabaseConfig.getConnection();
    }
}
