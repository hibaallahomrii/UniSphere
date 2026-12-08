package com.unisphere.dao;

import com.unisphere.model.career.InternshipOffer;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLSyntaxErrorException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class JdbcOfferDAO extends BaseDAO implements OfferDAO {

    private static final String V3_SELECT =
            "SELECT id, title, company_name, company_sector, company_website, offer_type, offer_category, domain, "
                    + "location, city, duration_label, description, skills_required, required_level, deadline, status, "
                    + "is_demo, source_note, created_at FROM internship_offers ";

    private static final String V1_SELECT =
            "SELECT id, title, company_name, offer_type, location, description, required_level, deadline, status, created_at "
                    + "FROM internship_offers ";

    @Override
    public List<InternshipOffer> findAll(String offerType, String status, String query) {
        return findFiltered(new SearchCriteria(offerType, null, null, null, null, null, status, query, null));
    }

    @Override
    public List<InternshipOffer> findFiltered(SearchCriteria criteria) {
        try {
            return executeQuery(true, criteria);
        } catch (SQLSyntaxErrorException missingV3Columns) {
            try {
                return executeQuery(false, criteria).stream()
                        .filter(o -> matches(o.getOfferCategory(), criteria == null ? null : criteria.offerCategory()))
                        .filter(o -> containsIgnoreCase(o.getCity(), criteria == null ? null : criteria.city()))
                        .filter(o -> matches(o.getRequiredLevel(), criteria == null ? null : criteria.requiredLevel()))
                        .filter(o -> containsIgnoreCase(o.getCompanyName(), criteria == null ? null : criteria.company()))
                        .toList();
            } catch (SQLException e) {
                throw new IllegalStateException("Erreur base de données lors du listage des offres.", e);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors du listage des offres.", e);
        }
    }

    @Override
    public Optional<InternshipOffer> findById(int id) {
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(V3_SELECT + "WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapV3Row(rs)) : Optional.empty();
            }
        } catch (SQLSyntaxErrorException missingV3Columns) {
            try (Connection connection = getConnection();
                 PreparedStatement ps = connection.prepareStatement(V1_SELECT + "WHERE id = ?")) {
                ps.setInt(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? Optional.of(mapV1Row(rs)) : Optional.empty();
                }
            } catch (SQLException e) {
                throw new IllegalStateException("Erreur base de données lors de la lecture de l'offre.", e);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur base de données lors de la lecture de l'offre.", e);
        }
    }

    private List<InternshipOffer> executeQuery(boolean v3Schema, SearchCriteria criteria) throws SQLException {
        StringBuilder sql = new StringBuilder(v3Schema ? V3_SELECT : V1_SELECT).append("WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (criteria != null) {
            if (isPresent(criteria.offerType())) {
                sql.append(" AND offer_type = ?");
                params.add(criteria.offerType().trim().toUpperCase(Locale.ROOT));
            }
            if (isPresent(criteria.status())) {
                sql.append(" AND status = ?");
                params.add(criteria.status().trim().toUpperCase(Locale.ROOT));
            }
            if (isPresent(criteria.requiredLevel())) {
                sql.append(" AND UPPER(required_level) = ?");
                params.add(criteria.requiredLevel().trim().toUpperCase(Locale.ROOT));
            }
            if (isPresent(criteria.company())) {
                sql.append(" AND LOWER(company_name) LIKE ?");
                params.add("%" + criteria.company().trim().toLowerCase(Locale.ROOT) + "%");
            }
            if (v3Schema) {
                if (isPresent(criteria.offerCategory())) {
                    sql.append(" AND offer_category = ?");
                    params.add(criteria.offerCategory().trim().toUpperCase(Locale.ROOT));
                }
                if (isPresent(criteria.domain())) {
                    sql.append(" AND LOWER(domain) LIKE ?");
                    params.add("%" + criteria.domain().trim().toLowerCase(Locale.ROOT) + "%");
                }
                if (isPresent(criteria.city())) {
                    sql.append(" AND (LOWER(city) LIKE ? OR LOWER(location) LIKE ?)");
                    String likeCity = "%" + criteria.city().trim().toLowerCase(Locale.ROOT) + "%";
                    params.add(likeCity);
                    params.add(likeCity);
                }
            }
            if (isPresent(criteria.query())) {
                String like = "%" + criteria.query().trim().toLowerCase(Locale.ROOT) + "%";
                if (v3Schema) {
                    sql.append(" AND (LOWER(title) LIKE ? OR LOWER(company_name) LIKE ? OR LOWER(description) LIKE ? "
                            + "OR LOWER(domain) LIKE ? OR LOWER(skills_required) LIKE ? OR LOWER(city) LIKE ?)");
                    params.add(like);
                    params.add(like);
                    params.add(like);
                    params.add(like);
                    params.add(like);
                    params.add(like);
                } else {
                    sql.append(" AND (LOWER(title) LIKE ? OR LOWER(company_name) LIKE ? OR LOWER(description) LIKE ?)");
                    params.add(like);
                    params.add(like);
                    params.add(like);
                }
            }
        }

        String sort = criteria == null || criteria.sort() == null ? "" : criteria.sort().trim().toLowerCase(Locale.ROOT);
        switch (sort) {
            case "deadline_desc" -> sql.append(" ORDER BY deadline DESC, id DESC");
            case "company_asc" -> sql.append(" ORDER BY company_name ASC, deadline ASC");
            case "company_desc" -> sql.append(" ORDER BY company_name DESC, deadline ASC");
            default -> sql.append(" ORDER BY deadline ASC, id DESC");
        }

        List<InternshipOffer> list = new ArrayList<>();
        try (Connection connection = getConnection();
             PreparedStatement ps = connection.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(v3Schema ? mapV3Row(rs) : mapV1Row(rs));
                }
            }
            return list;
        }
    }

    private InternshipOffer mapV3Row(ResultSet rs) throws SQLException {
        InternshipOffer offer = mapV1Row(rs);
        offer.setCompanySector(rs.getString("company_sector"));
        offer.setCompanyWebsite(rs.getString("company_website"));
        String category = rs.getString("offer_category");
        offer.setOfferCategory(category != null && !category.isBlank() ? category : offer.getOfferType());
        offer.setDomain(rs.getString("domain"));
        String city = rs.getString("city");
        offer.setCity(city != null && !city.isBlank() ? city : offer.getLocation());
        offer.setDurationLabel(rs.getString("duration_label"));
        offer.setSkillsRequired(rs.getString("skills_required"));
        offer.setDemo(rs.getBoolean("is_demo"));
        offer.setSourceNote(rs.getString("source_note"));
        return offer;
    }

    private InternshipOffer mapV1Row(ResultSet rs) throws SQLException {
        Date deadline = rs.getDate("deadline");
        Timestamp created = rs.getTimestamp("created_at");
        return new InternshipOffer(
                rs.getInt("id"),
                rs.getString("title"),
                rs.getString("company_name"),
                rs.getString("offer_type"),
                rs.getString("location"),
                rs.getString("description"),
                rs.getString("required_level"),
                deadline == null ? null : deadline.toLocalDate().toString(),
                rs.getString("status"),
                created == null ? null : created.toInstant().toString()
        );
    }

    private static boolean isPresent(String value) {
        return value != null && !value.isBlank();
    }

    private static boolean matches(String actual, String expected) {
        if (!isPresent(expected)) {
            return true;
        }
        return actual != null && actual.equalsIgnoreCase(expected.trim());
    }

    private static boolean containsIgnoreCase(String actual, String filter) {
        if (!isPresent(filter)) {
            return true;
        }
        return actual != null && actual.toLowerCase(Locale.ROOT).contains(filter.trim().toLowerCase(Locale.ROOT));
    }
}
