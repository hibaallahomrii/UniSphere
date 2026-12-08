package com.unisphere.model.ai;

public record AiStudyPlanItem(
        int taskId,
        String title,
        String priority,
        String status,
        String dueDate,
        int urgencyScore,
        String recommendedAction
) {
}
