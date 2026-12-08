package com.unisphere.dao;

import com.unisphere.business.BusinessException;
import com.unisphere.model.career.JobApplication;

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

public class JdbcApplicationDAO extends BaseDAO implements ApplicationDAO {

    private static final String BASE_SELECT =
            "SELECT a.id, a.student_id, a.offer_id, a.status, a.motivation_note, a.applied_at, "
                    + "o.title AS offer_title, o.company_name, o.offer_type "
                    + "FROM applications a "
                    + "JOIN internship_offers o ON a.offer_id = o.id ";

    @Override
    public JobApplication create(int studentId, int offerId, String status, String motivationNote) {
        String sql = "INSERT INTO applications (student_id, offer_id, status, motivation_note) VALUES (?, ?, ?, ?)";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, studentId);
            ps.setInt(2, offerId);
            ps.setString(3, status);
            ps.setString(4, motivationNote);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return findById(keys.getInt(1))
                            .orElseThrow(() -> new IllegalStateException("Candidature créée introuvable."));
                }
            }
            throw new IllegalStateException("Impossible de récupérer l'identifiant de la candidature.");
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new BusinessException("Vous avez déjà postulé à cette offre.", 409);
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la candidature.", e);
        }
    }

    @Override
    public Optional<JobApplication> findById(int id) {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(BASE_SELECT + "WHERE a.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la lecture de la candidature.", e);
        }
    }

    @Override
    public List<JobApplication> findByStudentId(int studentId) {
        List<JobApplication> list = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(BASE_SELECT + "WHERE a.student_id = ? ORDER BY a.applied_at DESC")) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors du listage des candidatures.", e);
        }
    }

    @Override
    public boolean existsByStudentAndOffer(int studentId, int offerId) {
        String sql = "SELECT 1 FROM applications WHERE student_id = ? AND offer_id = ? LIMIT 1";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, offerId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la vérification de candidature.", e);
        }
    }

    @Override
    public boolean delete(int id) {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement("DELETE FROM applications WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de l'annulation de candidature.", e);
        }
    }

    private JobApplication mapRow(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("applied_at");
        return new JobApplication(
                rs.getInt("id"),
                rs.getInt("student_id"),
                rs.getInt("offer_id"),
                rs.getString("offer_title"),
                rs.getString("company_name"),
                rs.getString("offer_type"),
                rs.getString("status"),
                rs.getString("motivation_note"),
                ts == null ? null : ts.toInstant().toString()
        );
    }
}
