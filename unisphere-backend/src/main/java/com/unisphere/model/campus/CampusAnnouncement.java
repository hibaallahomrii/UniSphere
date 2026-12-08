package com.unisphere.model.campus;

public record CampusAnnouncement(
        int id,
        String title,
        String content,
        String category,
        String publishedAt
) {
}
