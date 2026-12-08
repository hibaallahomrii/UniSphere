package com.unisphere.dao;

import com.unisphere.model.career.InternshipOffer;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

public interface OfferDAO {

    record SearchCriteria(
            String offerType,
            String offerCategory,
            String domain,
            String city,
            String requiredLevel,
            String company,
            String status,
            String query,
            String sort
    ) {
    }

    List<InternshipOffer> findAll(String offerType, String status, String query);

    default List<InternshipOffer> findFiltered(SearchCriteria criteria) {
        if (criteria == null) {
            return findAll(null, null, null);
        }
        return findAll(criteria.offerType(), criteria.status(), criteria.query()).stream()
                .filter(o -> matches(o.getOfferCategory(), criteria.offerCategory()))
                .filter(o -> containsIgnoreCase(o.getDomain(), criteria.domain()))
                .filter(o -> containsIgnoreCase(o.getCity() != null ? o.getCity() : o.getLocation(), criteria.city()))
                .filter(o -> matches(o.getRequiredLevel(), criteria.requiredLevel()))
                .filter(o -> containsIgnoreCase(o.getCompanyName(), criteria.company()))
                .toList();
    }

    Optional<InternshipOffer> findById(int id);

    private static boolean matches(String actual, String expected) {
        if (expected == null || expected.isBlank()) {
            return true;
        }
        return actual != null && actual.equalsIgnoreCase(expected.trim());
    }

    private static boolean containsIgnoreCase(String actual, String filter) {
        if (filter == null || filter.isBlank()) {
            return true;
        }
        return actual != null && actual.toLowerCase(Locale.ROOT).contains(filter.trim().toLowerCase(Locale.ROOT));
    }
}
