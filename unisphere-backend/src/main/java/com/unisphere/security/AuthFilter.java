package com.unisphere.security;

import com.unisphere.business.BusinessException;
import com.unisphere.dao.AuthDAO;
import com.unisphere.dao.JdbcAuthDAO;
import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import java.util.Map;
import java.util.Set;

/**
 * Filtre d'authentification Bearer obligatoire pour toutes les routes REST protégées.
 * N'autorise que les comptes actifs de rôle STUDENT.
 */
@Provider
@Priority(Priorities.AUTHENTICATION)
public class AuthFilter implements ContainerRequestFilter {

    public static final String AUTH_STUDENT_PROPERTY = "unisphere.authenticatedStudent";

    private static final Set<String> PUBLIC_PATHS = Set.of(
            "health",
            "auth/login",
            "auth/register"
    );

    private final AuthDAO authDAO;

    public AuthFilter() {
        this(new JdbcAuthDAO());
    }

    public AuthFilter(AuthDAO authDAO) {
        this.authDAO = authDAO;
    }

    @Override
    public void filter(ContainerRequestContext requestContext) {
        if ("OPTIONS".equalsIgnoreCase(requestContext.getMethod())) {
            return;
        }

        String path = requestContext.getUriInfo().getPath();
        String normalizedPath = path == null ? "" : path.replaceAll("^/+", "").replaceAll("/+$", "");
        if (PUBLIC_PATHS.contains(normalizedPath)) {
            return;
        }

        String authHeader = requestContext.getHeaderString(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            abortUnauthorized(requestContext, "Jeton Bearer manquant.");
            return;
        }

        String token = authHeader.substring("Bearer ".length()).trim();
        TokenService.TokenClaims claims = TokenService.verifyToken(token).orElse(null);
        if (claims == null || !"STUDENT".equalsIgnoreCase(claims.role())) {
            abortUnauthorized(requestContext, "Jeton invalide ou expiré.");
            return;
        }

        AuthenticatedStudent student = authDAO.findActiveStudentById(claims.studentId()).orElse(null);
        if (student == null || !"STUDENT".equalsIgnoreCase(student.role())) {
            abortUnauthorized(requestContext, "Compte étudiant inactif ou non autorisé.");
            return;
        }

        requestContext.setProperty(AUTH_STUDENT_PROPERTY, student);
    }

    public static AuthenticatedStudent requireStudent(ContainerRequestContext requestContext) {
        Object attr = requestContext.getProperty(AUTH_STUDENT_PROPERTY);
        if (attr instanceof AuthenticatedStudent student && "STUDENT".equalsIgnoreCase(student.role())) {
            return student;
        }
        throw new BusinessException("Authentification étudiante requise.", 401);
    }

    private void abortUnauthorized(ContainerRequestContext requestContext, String message) {
        requestContext.abortWith(
                Response.status(Response.Status.UNAUTHORIZED)
                        .type("application/json; charset=UTF-8")
                        .entity(Map.of("error", message, "status", 401))
                        .build()
        );
    }
}
