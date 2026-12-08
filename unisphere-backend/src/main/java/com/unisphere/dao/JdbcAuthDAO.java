package com.unisphere.dao;

import com.unisphere.security.AuthenticatedStudent;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/**
 * Implémentation JDBC MySQL de {@link AuthDAO}.
 * Filtre systématiquement sur role = 'STUDENT' AND active = TRUE.
 */
public class JdbcAuthDAO extends BaseDAO implements AuthDAO {

    private static final String SELECT_BY_EMAIL =
            "SELECT id, matricule, email, first_name, last_name, major, academic_level, semester, role, password_hash "
                    + "FROM students WHERE email = ? AND role = 'STUDENT' AND active = TRUE";

    private static final String SELECT_BY_ID =
            "SELECT id, matricule, email, first_name, last_name, major, academic_level, semester, role "
                    + "FROM students WHERE id = ? AND role = 'STUDENT' AND active = TRUE";

    @Override
    public Optional<StoredCredentials> findActiveCredentialsByEmail(String email) {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(SELECT_BY_EMAIL)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                AuthenticatedStudent student = mapStudent(rs);
                String hash = rs.getString("password_hash");
                return Optional.of(new StoredCredentials(student, hash));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la vérification de connexion.", e);
        }
    }

    @Override
    public Optional<AuthenticatedStudent> findActiveStudentById(int id) {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapStudent(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la vérification du compte étudiant.", e);
        }
    }

    private AuthenticatedStudent mapStudent(ResultSet rs) throws SQLException {
        return new AuthenticatedStudent(
                rs.getInt("id"),
                rs.getString("matricule"),
                rs.getString("email"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("major"),
                rs.getString("academic_level"),
                rs.getInt("semester"),
                rs.getString("role")
        );
    }
}
