package com.unisphere.dao;

import com.unisphere.model.study.StudyTask;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcStudyTaskDAO extends BaseDAO implements StudyTaskDAO {

    private static final String BASE_SELECT =
            "SELECT id, title, description, due_date, priority, status, course_id, student_id, created_at, updated_at "
                    + "FROM study_tasks ";

    @Override
    public StudyTask create(StudyTask task) {
        String sql = "INSERT INTO study_tasks (title, description, due_date, priority, status, course_id, student_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindTaskFields(ps, task);
            ps.setInt(7, task.getStudentId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return findById(keys.getInt(1))
                            .orElseThrow(() -> new IllegalStateException("Tâche créée introuvable."));
                }
            }
            throw new IllegalStateException("Impossible de récupérer l'identifiant de la tâche.");
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la création de la tâche.", e);
        }
    }

    @Override
    public Optional<StudyTask> findById(int id) {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(BASE_SELECT + "WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la lecture de la tâche.", e);
        }
    }

    @Override
    public List<StudyTask> findByStudentId(int studentId, String statusFilter, String priorityFilter, Integer courseIdFilter) {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE student_id = ?");
        List<Object> params = new ArrayList<>();
        params.add(studentId);

        if (statusFilter != null && !statusFilter.isBlank()) {
            sql.append(" AND status = ?");
            params.add(statusFilter);
        }
        if (priorityFilter != null && !priorityFilter.isBlank()) {
            sql.append(" AND priority = ?");
            params.add(priorityFilter);
        }
        if (courseIdFilter != null) {
            sql.append(" AND course_id = ?");
            params.add(courseIdFilter);
        }
        sql.append(" ORDER BY due_date IS NULL, due_date ASC, id DESC");

        List<StudyTask> results = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    results.add(mapRow(rs));
                }
            }
            return results;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors du listage des tâches.", e);
        }
    }

    @Override
    public boolean update(StudyTask task) {
        String sql = "UPDATE study_tasks SET title = ?, description = ?, due_date = ?, priority = ?, status = ?, course_id = ? "
                + "WHERE id = ? AND student_id = ?";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            bindTaskFields(ps, task);
            ps.setInt(7, task.getId());
            ps.setInt(8, task.getStudentId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la mise à jour de la tâche.", e);
        }
    }

    @Override
    public boolean updateStatus(int id, int studentId, String status) {
        String sql = "UPDATE study_tasks SET status = ? WHERE id = ? AND student_id = ?";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, id);
            ps.setInt(3, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors du changement de statut.", e);
        }
    }

    @Override
    public boolean delete(int id) {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement("DELETE FROM study_tasks WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la suppression de la tâche.", e);
        }
    }

    private void bindTaskFields(PreparedStatement ps, StudyTask task) throws SQLException {
        ps.setString(1, task.getTitle());
        ps.setString(2, task.getDescription());
        if (task.getDueDate() == null || task.getDueDate().isBlank()) {
            ps.setNull(3, Types.DATE);
        } else {
            ps.setDate(3, Date.valueOf(task.getDueDate()));
        }
        ps.setString(4, task.getPriority());
        ps.setString(5, task.getStatus());
        if (task.getCourseId() == null) {
            ps.setNull(6, Types.INTEGER);
        } else {
            ps.setInt(6, task.getCourseId());
        }
    }

    private StudyTask mapRow(ResultSet rs) throws SQLException {
        Date due = rs.getDate("due_date");
        int courseVal = rs.getInt("course_id");
        Integer courseId = rs.wasNull() ? null : courseVal;
        Timestamp created = rs.getTimestamp("created_at");
        Timestamp updated = rs.getTimestamp("updated_at");

        return new StudyTask(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getString("description"),
                due == null ? null : due.toLocalDate().toString(),
                rs.getString("priority"),
                rs.getString("status"),
                courseId,
                rs.getInt("student_id"),
                created == null ? null : created.toInstant().toString(),
                updated == null ? null : updated.toInstant().toString()
        );
    }
}
