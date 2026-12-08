package com.unisphere.dao;

import com.unisphere.model.campus.CampusAnnouncement;
import com.unisphere.model.campus.CampusEvent;
import com.unisphere.model.campus.CampusServiceItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcCampusDAO extends BaseDAO implements CampusDAO {

    @Override
    public List<CampusAnnouncement> findAllAnnouncements() {
        String sql = "SELECT id, title, content, category, published_at FROM campus_announcements ORDER BY published_at DESC";
        List<CampusAnnouncement> list = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("published_at");
                list.add(new CampusAnnouncement(
                        rs.getInt("id"),
                        rs.getString("title"),
                        rs.getString("content"),
                        rs.getString("category"),
                        ts == null ? null : ts.toInstant().toString()
                ));
            }
            return list;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la lecture des annonces.", e);
        }
    }

    @Override
    public List<CampusServiceItem> findAllServices() {
        String sql = "SELECT id, name, category, location, hours, contact_email, description FROM campus_services ORDER BY id";
        List<CampusServiceItem> list = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new CampusServiceItem(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("category"),
                        rs.getString("location"),
                        rs.getString("hours"),
                        rs.getString("contact_email"),
                        rs.getString("description")
                ));
            }
            return list;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la lecture des services campus.", e);
        }
    }

    @Override
    public List<CampusEvent> findAllEvents(int studentId) {
        String sql = "SELECT e.id, e.title, e.event_date, e.location, e.category, e.capacity, e.description, "
                + "(SELECT COUNT(*) FROM campus_event_registrations r WHERE r.event_id = e.id) AS registered_count, "
                + "EXISTS(SELECT 1 FROM campus_event_registrations r2 WHERE r2.event_id = e.id AND r2.student_id = ?) AS registered_by_me "
                + "FROM campus_events e ORDER BY e.event_date ASC";
        List<CampusEvent> list = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapEvent(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la lecture des événements.", e);
        }
    }

    @Override
    public Optional<CampusEvent> findEventById(int eventId, int studentId) {
        String sql = "SELECT e.id, e.title, e.event_date, e.location, e.category, e.capacity, e.description, "
                + "(SELECT COUNT(*) FROM campus_event_registrations r WHERE r.event_id = e.id) AS registered_count, "
                + "EXISTS(SELECT 1 FROM campus_event_registrations r2 WHERE r2.event_id = e.id AND r2.student_id = ?) AS registered_by_me "
                + "FROM campus_events e WHERE e.id = ?";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapEvent(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la lecture de l'événement.", e);
        }
    }

    @Override
    public boolean registerForEvent(int eventId, int studentId) {
        String sql = "INSERT IGNORE INTO campus_event_registrations (event_id, student_id) VALUES (?, ?)";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, eventId);
            ps.setInt(2, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de l'inscription à l'événement.", e);
        }
    }

    @Override
    public boolean unregisterFromEvent(int eventId, int studentId) {
        String sql = "DELETE FROM campus_event_registrations WHERE event_id = ? AND student_id = ?";
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setInt(1, eventId);
            ps.setInt(2, studentId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la désinscription de l'événement.", e);
        }
    }

    private CampusEvent mapEvent(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("event_date");
        return new CampusEvent(
                rs.getInt("id"),
                rs.getString("title"),
                ts == null ? null : ts.toInstant().toString(),
                rs.getString("location"),
                rs.getString("category"),
                rs.getInt("capacity"),
                rs.getString("description"),
                rs.getInt("registered_count"),
                rs.getBoolean("registered_by_me")
        );
    }
}
