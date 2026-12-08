package com.unisphere.model.campus;

public record CampusServiceItem(
        int id,
        String name,
        String category,
        String location,
        String hours,
        String contactEmail,
        String description
) {
}
