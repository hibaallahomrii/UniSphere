package com.unisphere.dao;

import com.unisphere.model.skills.SkillExchange;
import com.unisphere.model.skills.StudentSkill;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class JdbcSkillsDAO extends BaseDAO implements SkillsDAO {

    private static final String SKILL_SELECT =
            "SELECT sk.id, sk.student_id, CONCAT(s.first_name, ' ', s.last_name) AS student_name, "
                    + "s.matricule AS student_matricule, s.major AS student_major, s.academic_level AS student_level, "
                    + "sk.skill_name, sk.category, sk.direction, sk.proficiency_level, sk.availability, sk.description, sk.created_at "
                    + "FROM student_skills sk "
                    + "JOIN students s ON sk.student_id = s.id AND s.role = 'STUDENT' AND s.active = TRUE ";

    private static final String EXCHANGE_SELECT =
            "SELECT ex.id, ex.requester_id, CONCAT(sr.first_name, ' ', sr.last_name) AS requester_name, sr.matricule AS requester_matricule, "
                    + "ex.provider_id, CONCAT(sp.first_name, ' ', sp.last_name) AS provider_name, sp.matricule AS provider_matricule, "
                    + "ex.offered_skill, ex.requested_skill, ex.message, ex.proposed_schedule, ex.status, "
                    + "ex.rating, ex.review, ex.created_at, ex.updated_at "
                    + "FROM skill_exchanges ex "
                    + "JOIN students sr ON ex.requester_id = sr.id AND sr.role = 'STUDENT' "
                    + "JOIN students sp ON ex.provider_id = sp.id AND sp.role = 'STUDENT' ";

    @Override
    public List<StudentSkill> findSkills(
            String category,
            String direction,
            String level,
            String availability,
            String query,
            Integer studentId
    ) {
        StringBuilder sql = new StringBuilder(SKILL_SELECT).append("WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (category != null && !category.isBlank()) {
            sql.append(" AND sk.category = ?");
            params.add(category);
        }
        if (direction != null && !direction.isBlank()) {
            sql.append(" AND sk.direction = ?");
            params.add(direction);
        }
        if (level != null && !level.isBlank()) {
            sql.append(" AND sk.proficiency_level = ?");
            params.add(level);
        }
        if (availability != null && !availability.isBlank()) {
            sql.append(" AND LOWER(sk.availability) LIKE ?");
            params.add("%" + availability.trim().toLowerCase(Locale.ROOT) + "%");
        }
        if (studentId != null) {
            sql.append(" AND sk.student_id = ?");
            params.add(studentId);
        }
        if (query != null && !query.isBlank()) {
            String like = "%" + query.trim().toLowerCase(Locale.ROOT) + "%";
            sql.append(" AND (LOWER(sk.skill_name) LIKE ? OR LOWER(sk.description) LIKE ? OR LOWER(s.first_name) LIKE ? OR LOWER(s.last_name) LIKE ?)");
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY sk.created_at DESC, sk.id DESC");

        List<StudentSkill> list = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapSkill(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors du listage des compétences.", e);
        }
    }

    @Override
    public Optional<StudentSkill> findSkillById(int id) {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(SKILL_SELECT + "WHERE sk.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapSkill(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la lecture de la compétence.", e);
        }
    }

    @Override
    public StudentSkill createSkill(StudentSkill skill) {
        String sql = "INSERT INTO student_skills (student_id, skill_name, category, direction, proficiency_level, availability, description) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, skill.getStudentId());
            ps.setString(2, skill.getSkillName());
            ps.setString(3, skill.getCategory());
            ps.setString(4, skill.getDirection());
            ps.setString(5, skill.getProficiencyLevel());
            ps.setString(6, skill.getAvailability());
            ps.setString(7, skill.getDescription());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return findSkillById(keys.getInt(1))
                            .orElseThrow(() -> new IllegalStateException("Compétence créée introuvable."));
                }
            }
            throw new IllegalStateException("Impossible de récupérer l'identifiant de la compétence.");
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la création de la compétence.", e);
        }
    }

    @Override
    public boolean deleteSkill(int id) {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement("DELETE FROM student_skills WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la suppression de la compétence.", e);
        }
    }

    @Override
    public List<SkillExchange> findExchangesForStudent(int studentId) {
        String sql = EXCHANGE_SELECT + "WHERE ex.requester_id = ? OR ex.provider_id = ? ORDER BY ex.updated_at DESC, ex.id DESC";
        List<SkillExchange> list = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapExchange(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors du listage des échanges.", e);
        }
    }

    @Override
    public Optional<SkillExchange> findExchangeById(int id) {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(EXCHANGE_SELECT + "WHERE ex.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapExchange(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la lecture de l'échange.", e);
        }
    }

    @Override
    public SkillExchange createExchange(SkillExchange exchange) {
        String sql = "INSERT INTO skill_exchanges (requester_id, provider_id, offered_skill, requested_skill, message, proposed_schedule, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, 'PENDING')";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, exchange.getRequesterId());
            ps.setInt(2, exchange.getProviderId());
            ps.setString(3, exchange.getOfferedSkill());
            ps.setString(4, exchange.getRequestedSkill());
            ps.setString(5, exchange.getMessage());
            ps.setString(6, exchange.getProposedSchedule());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return findExchangeById(keys.getInt(1))
                            .orElseThrow(() -> new IllegalStateException("Échange créé introuvable."));
                }
            }
            throw new IllegalStateException("Impossible de récupérer l'identifiant de l'échange.");
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la création de l'échange.", e);
        }
    }

    @Override
    public boolean updateExchangeStatus(int id, String status) {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement("UPDATE skill_exchanges SET status = ? WHERE id = ?")) {
            ps.setString(1, status);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la mise à jour de l'échange.", e);
        }
    }

    @Override
    public boolean addExchangeReview(int id, int rating, String review) {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement("UPDATE skill_exchanges SET rating = ?, review = ? WHERE id = ?")) {
            ps.setInt(1, rating);
            ps.setString(2, review);
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de l'enregistrement de l'avis.", e);
        }
    }

    private StudentSkill mapSkill(ResultSet rs) throws SQLException {
        Timestamp created = rs.getTimestamp("created_at");
        return new StudentSkill(
                rs.getInt("id"),
                rs.getInt("student_id"),
                rs.getString("student_name"),
                rs.getString("student_matricule"),
                rs.getString("student_major"),
                rs.getString("student_level"),
                rs.getString("skill_name"),
                rs.getString("category"),
                rs.getString("direction"),
                rs.getString("proficiency_level"),
                rs.getString("availability"),
                rs.getString("description"),
                created == null ? null : created.toInstant().toString()
        );
    }

    private SkillExchange mapExchange(ResultSet rs) throws SQLException {
        Timestamp created = rs.getTimestamp("created_at");
        Timestamp updated = rs.getTimestamp("updated_at");
        int rawRating = rs.getInt("rating");
        Integer rating = rs.wasNull() ? null : rawRating;
        return new SkillExchange(
                rs.getInt("id"),
                rs.getInt("requester_id"),
                rs.getString("requester_name"),
                rs.getString("requester_matricule"),
                rs.getInt("provider_id"),
                rs.getString("provider_name"),
                rs.getString("provider_matricule"),
                rs.getString("offered_skill"),
                rs.getString("requested_skill"),
                rs.getString("message"),
                rs.getString("proposed_schedule"),
                rs.getString("status"),
                rating,
                rs.getString("review"),
                created == null ? null : created.toInstant().toString(),
                updated == null ? null : updated.toInstant().toString()
        );
    }
}
