package com.unisphere.config;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.Map;

/**
 * Convertit toute exception REST/serveur non gérée en réponse JSON propre,
 * sans jamais exposer de trace technique ni de champ sensible (ex: password_hash).
 */
@Provider
public class GenericExceptionMapper implements ExceptionMapper<Throwable> {

    @Override
    public Response toResponse(Throwable exception) {
        if (exception instanceof WebApplicationException wae) {
            int rawStatus = wae.getResponse() != null ? wae.getResponse().getStatus() : 500;
            int status = rawStatus >= 400 ? rawStatus : 400;
            String message = switch (status) {
                case 400 -> "Requête JSON ou paramètres invalides.";
                case 401 -> "Authentification requise.";
                case 403 -> "Accès interdit.";
                case 404 -> "Ressource ou route introuvable.";
                case 405 -> "Méthode HTTP non autorisée.";
                case 415 -> "Type de contenu non supporté (JSON attendu).";
                default -> status >= 500
                        ? "Erreur interne du serveur."
                        : "Requête invalide.";
            };
            return jsonError(status, message);
        }

        if (exception instanceof IllegalArgumentException) {
            return jsonError(400, "Paramètre ou format de données invalide.");
        }

        System.err.println("[UniSphere][REST] Erreur interne (" + exception.getClass().getSimpleName() + ")");
        return jsonError(500, "Une erreur interne est survenue. Veuillez réessayer.");
    }

    private Response jsonError(int status, String message) {
        return Response.status(status)
                .type("application/json; charset=UTF-8")
                .entity(Map.of("error", message, "status", status))
                .build();
    }
}
