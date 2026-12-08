package com.unisphere.dao;

import com.unisphere.model.resources.PedagogicalResource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcResourceDAO extends BaseDAO implements ResourceDAO {

    private static final String BASE_SELECT =
            "SELECT r.id, r.title, r.description, r.resource_type, r.subject, r.semester, "
                    + "r.resource_url, r.xml_metadata, r.author_id, r.created_at, "
                    + "s.matricule AS author_matricule, CONCAT(s.first_name, ' ', s.last_name) AS author_name "
                    + "FROM resources r "
                    + "JOIN students s ON r.author_id = s.id AND s.role = 'STUDENT' ";

    @Override
    public PedagogicalResource create(PedagogicalResource resource) {
        String sql = "INSERT INTO resources (title, description, resource_type, subject, semester, resource_url, xml_metadata, author_id) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, resource.getTitle());
            ps.setString(2, resource.getDescription());
            ps.setString(3, resource.getResourceType());
            ps.setString(4, resource.getSubject());
            ps.setInt(5, resource.getSemester());
            ps.setString(6, resource.getResourceUrl());
            ps.setString(7, resource.getXmlMetadata());
            ps.setInt(8, resource.getAuthorId());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return findById(keys.getInt(1))
                            .orElseThrow(() -> new IllegalStateException("Ressource créée introuvable."));
                }
            }
            throw new IllegalStateException("Impossible de récupérer l'identifiant de la ressource.");
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la création de la ressource.", e);
        }
    }

    @Override
    public Optional<PedagogicalResource> findById(int id) {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(BASE_SELECT + "WHERE r.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la lecture de la ressource.", e);
        }
    }

    @Override
    public List<PedagogicalResource> findAll(String typeFilter, String subjectFilter, Integer semesterFilter, String queryFilter) {
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (typeFilter != null && !typeFilter.isBlank()) {
            sql.append(" AND r.resource_type = ?");
            params.add(typeFilter);
        }
        if (subjectFilter != null && !subjectFilter.isBlank()) {
            sql.append(" AND LOWER(r.subject) LIKE ?");
            params.add("%" + subjectFilter.trim().toLowerCase() + "%");
        }
        if (semesterFilter != null) {
            sql.append(" AND r.semester = ?");
            params.add(semesterFilter);
        }
        if (queryFilter != null && !queryFilter.isBlank()) {
            String like = "%" + queryFilter.trim().toLowerCase() + "%";
            sql.append(" AND (LOWER(r.title) LIKE ? OR LOWER(r.description) LIKE ? OR LOWER(r.subject) LIKE ?)");
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY r.id DESC");

        List<PedagogicalResource> results = new ArrayList<>();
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
            throw new IllegalStateException("Erreur base de données lors de la recherche de ressources.", e);
        }
    }

    @Override
    public boolean update(PedagogicalResource resource) {
        String sql = "UPDATE resources SET title = ?, description = ?, resource_type = ?, subject = ?, "
                + "semester = ?, resource_url = ?, xml_metadata = ? WHERE id = ? AND author_id = ?";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, resource.getTitle());
            ps.setString(2, resource.getDescription());
            ps.setString(3, resource.getResourceType());
            ps.setString(4, resource.getSubject());
            ps.setInt(5, resource.getSemester());
            ps.setString(6, resource.getResourceUrl());
            ps.setString(7, resource.getXmlMetadata());
            ps.setInt(8, resource.getId());
            ps.setInt(9, resource.getAuthorId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la mise à jour de la ressource.", e);
        }
    }

    @Override
    public boolean delete(int id) {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement("DELETE FROM resources WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la suppression de la ressource.", e);
        }
    }

    private PedagogicalResource mapRow(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("created_at");
        return new PedagogicalResource(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getString("description"),
                rs.getString("resource_type"),
                rs.getString("subject"),
                rs.getInt("semester"),
                rs.getString("resource_url"),
                rs.getString("xml_metadata"),
                rs.getInt("author_id"),
                rs.getString("author_matricule"),
                rs.getString("author_name"),
                ts == null ? null : ts.toInstant().toString()
        );
    }
}
