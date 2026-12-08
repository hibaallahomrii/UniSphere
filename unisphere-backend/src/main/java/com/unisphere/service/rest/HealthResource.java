package com.unisphere.service.rest;

import com.unisphere.config.DatabaseConfig;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;

/**
 * Endpoint REST de santé (/api/health) pour vérifier Tomcat 10.1, Jersey 3.1 et MySQL 8.4.
 */
@Path("/health")
public class HealthResource {

    private final BooleanSupplier dbReachableSupplier;

    public HealthResource() {
        this(DatabaseConfig::isDatabaseReachable);
    }

    HealthResource(BooleanSupplier dbReachableSupplier) {
        this.dbReachableSupplier = dbReachableSupplier;
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response checkHealth() {
        boolean dbReachable = dbReachableSupplier.getAsBoolean();

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("platform", "UniSphere");
        payload.put("slogan", "One Platform. Every Student Need.");
        payload.put("status", "UP");
        payload.put("javaVersion", System.getProperty("java.version"));
        payload.put("database", dbReachable ? "UP" : "UNREACHABLE");
        payload.put("mvpModules", List.of(
                "UniStudent (SOAP)",
                "UniStudy (REST)",
                "UniResources (REST + XML/XSD/XPath)",
                "UniCareer (REST)",
                "UniCommunity (REST)",
                "UniCampus (REST)",
                "UniSkills (REST)",
                "UniAI (REST + OpenRouter)"
        ));
        payload.put("plannedExtensions", List.of());

        return Response.ok(payload).build();
    }
}
