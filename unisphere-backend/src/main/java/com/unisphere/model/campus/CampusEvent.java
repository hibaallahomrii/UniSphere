package com.unisphere.model.campus;

public record CampusEvent(
        int id,
        String title,
        String eventDate,
        String location,
        String category,
        int capacity,
        String description,
        int registeredCount,
        boolean registeredByMe
) {
}
