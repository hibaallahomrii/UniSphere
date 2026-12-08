package com.unisphere.dao;

import com.unisphere.security.AuthenticatedStudent;

import java.util.Optional;

/**
 * Contrat d'accès aux données pour l'authentification stricte des étudiants (rôle STUDENT uniquement).
 */
public interface AuthDAO {

    record StoredCredentials(AuthenticatedStudent student, String passwordHash) {
    }

    Optional<StoredCredentials> findActiveCredentialsByEmail(String email);

    Optional<AuthenticatedStudent> findActiveStudentById(int id);
}
