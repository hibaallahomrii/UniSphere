package com.unisphere.dao;

import com.unisphere.business.BusinessException;
import com.unisphere.model.student.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implémentation JDBC MySQL de {@link StudentDAO}.
 * Toutes les requêtes utilisent PreparedStatement et ne sélectionnent jamais password_hash.
 * Les consultations, modifications et désactivations excluent systématiquement les comptes ADMIN.
 */
public class JdbcStudentDAO extends BaseDAO implements StudentDAO {

    private static final String BASE_SELECT =
            "SELECT id, matricule, first_name, last_name, email, major, academic_level, "
                    + "semester, role, active, created_at, updated_at FROM students ";

    private static final String INSERT_SQL =
            "INSERT INTO students (matricule, first_name, last_name, email, password_hash, "
                    + "major, academic_level, semester, role, active) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'STUDENT', ?)";

    private static final String UPDATE_SQL =
            "UPDATE students SET matricule = ?, first_name = ?, last_name = ?, email = ?, "
                    + "major = ?, academic_level = ?, semester = ? "
                    + "WHERE id = ? AND role = 'STUDENT'";

    private static final String DEACTIVATE_SQL =
            "UPDATE students SET active = FALSE WHERE id = ? AND role = 'STUDENT'";

    @Override
    public Student create(Student student, String passwordHash) {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, student.getMatricule());
            ps.setString(2, student.getFirstName());
            ps.setString(3, student.getLastName());
            ps.setString(4, student.getEmail());
            ps.setString(5, passwordHash);
            ps.setString(6, student.getMajor());
            ps.setString(7, student.getAcademicLevel());
            ps.setInt(8, student.getSemester());
            ps.setBoolean(9, student.isActive());

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int generatedId = keys.getInt(1);
                    return findStudentById(generatedId)
                            .orElseThrow(() -> new IllegalStateException("Étudiant créé mais introuvable après insertion."));
                }
            }
            throw new IllegalStateException("Impossible de récupérer l'identifiant généré pour l'étudiant.");
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new BusinessException("Un compte avec ce matricule ou cet email existe déjà.", 409);
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la création de l'étudiant.", e);
        }
    }

    @Override
    public Optional<Student> findStudentById(int id) {
        String sql = BASE_SELECT + "WHERE id = ? AND role = 'STUDENT'";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la recherche de l'étudiant.", e);
        }
    }

    @Override
    public Optional<Student> findStudentByMatricule(String matricule) {
        String sql = BASE_SELECT + "WHERE matricule = ? AND role = 'STUDENT'";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, matricule);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la recherche par matricule.", e);
        }
    }

    @Override
    public List<Student> findAllStudents(boolean activeOnly) {
        String sql = activeOnly
                ? BASE_SELECT + "WHERE role = 'STUDENT' AND active = TRUE ORDER BY id"
                : BASE_SELECT + "WHERE role = 'STUDENT' ORDER BY id";

        List<Student> students = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                students.add(mapRow(rs));
            }
            return students;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors du listage des étudiants.", e);
        }
    }

    @Override
    public boolean updateStudent(Student student) {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(UPDATE_SQL)) {

            ps.setString(1, student.getMatricule());
            ps.setString(2, student.getFirstName());
            ps.setString(3, student.getLastName());
            ps.setString(4, student.getEmail());
            ps.setString(5, student.getMajor());
            ps.setString(6, student.getAcademicLevel());
            ps.setInt(7, student.getSemester());
            ps.setInt(8, student.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new BusinessException("Un autre compte utilise déjà ce matricule ou cet email.", 409);
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la modification de l'étudiant.", e);
        }
    }

    @Override
    public boolean deactivateStudent(int id) {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(DEACTIVATE_SQL)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la désactivation de l'étudiant.", e);
        }
    }

    @Override
    public boolean existsByMatricule(String matricule, Integer excludeId) {
        return existsByColumn("matricule", matricule, excludeId);
    }

    @Override
    public boolean existsByEmail(String email, Integer excludeId) {
        return existsByColumn("email", email, excludeId);
    }

    private boolean existsByColumn(String columnName, String value, Integer excludeId) {
        String sql = excludeId == null
                ? "SELECT 1 FROM students WHERE " + columnName + " = ? LIMIT 1"
                : "SELECT 1 FROM students WHERE " + columnName + " = ? AND id <> ? LIMIT 1";

        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, value);
            if (excludeId != null) {
                ps.setInt(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la vérification d'unicité.", e);
        }
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        return new Student(
                rs.getInt("id"),
                rs.getString("matricule"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("email"),
                rs.getString("major"),
                rs.getString("academic_level"),
                rs.getInt("semester"),
                rs.getString("role"),
                rs.getBoolean("active"),
                formatTimestamp(rs.getTimestamp("created_at")),
                formatTimestamp(rs.getTimestamp("updated_at"))
        );
    }

    private String formatTimestamp(Timestamp timestamp) {
        return timestamp == null ? null : timestamp.toInstant().toString();
    }
}
