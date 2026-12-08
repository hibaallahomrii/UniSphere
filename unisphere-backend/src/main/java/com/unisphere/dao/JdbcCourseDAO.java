package com.unisphere.dao;

import com.unisphere.model.study.Course;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcCourseDAO extends BaseDAO implements CourseDAO {

    private static final String BASE_SELECT =
            "SELECT id, code, title, semester, credits, student_id, created_at FROM courses ";

    @Override
    public Course create(Course course) {
        String sql = "INSERT INTO courses (code, title, semester, credits, student_id) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, course.getCode());
            ps.setString(2, course.getTitle());
            ps.setInt(3, course.getSemester());
            ps.setInt(4, course.getCredits());
            ps.setInt(5, course.getStudentId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return findById(keys.getInt(1))
                            .orElseThrow(() -> new IllegalStateException("Cours créé introuvable."));
                }
            }
            throw new IllegalStateException("Impossible de récupérer l'identifiant du cours.");
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la création du cours.", e);
        }
    }

    @Override
    public Optional<Course> findById(int id) {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(BASE_SELECT + "WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la lecture du cours.", e);
        }
    }

    @Override
    public List<Course> findByStudentId(int studentId) {
        List<Course> list = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(BASE_SELECT + "WHERE student_id = ? ORDER BY semester, id")) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors du listage des cours.", e);
        }
    }

    @Override
    public boolean update(Course course) {
        String sql = "UPDATE courses SET code = ?, title = ?, semester = ?, credits = ? WHERE id = ? AND student_id = ?";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, course.getCode());
            ps.setString(2, course.getTitle());
            ps.setInt(3, course.getSemester());
            ps.setInt(4, course.getCredits());
            ps.setInt(5, course.getId());
            ps.setInt(6, course.getStudentId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la mise à jour du cours.", e);
        }
    }

    @Override
    public boolean delete(int id) {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement("DELETE FROM courses WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la suppression du cours.", e);
        }
    }

    private Course mapRow(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("created_at");
        return new Course(
                rs.getInt("id"),
                rs.getString("code"),
                rs.getString("title"),
                rs.getInt("semester"),
                rs.getInt("credits"),
                rs.getInt("student_id"),
                ts == null ? null : ts.toInstant().toString()
        );
    }
}
