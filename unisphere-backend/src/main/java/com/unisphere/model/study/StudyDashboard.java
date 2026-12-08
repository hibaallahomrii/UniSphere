package com.unisphere.model.study;

/**
 * Synthèse du tableau de bord académique d'un étudiant (UniStudy).
 */
public record StudyDashboard(
        int totalCourses,
        int totalTasks,
        int todoCount,
        int inProgressCount,
        int doneCount,
        int highPriorityPendingCount,
        int completionRate
) {
}
