package com.unisphere.model.ai;

public record AiRecommendation(
        String type,
        int targetId,
        String title,
        String subtitle,
        int score,
        String reason
) {
}
