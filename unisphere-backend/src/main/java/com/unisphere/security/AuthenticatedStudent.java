package com.unisphere.security;

/**
 * Représentation en session de l'étudiant authentifié (jamais de passwordHash).
 */
public record AuthenticatedStudent(
        int id,
        String matricule,
        String email,
        String firstName,
        String lastName,
        String major,
        String academicLevel,
        int semester,
        String role
) {
}
