package com.unisphere.service.rest;

import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HealthResourceTest {

    @Test
    @SuppressWarnings("unchecked")
    void checkHealthShouldExposeV2ModulesAndKeepExpectedKeys() {
        HealthResource upResource = new HealthResource(() -> true);
        Response upResponse = upResource.checkHealth();
        assertEquals(200, upResponse.getStatus());

        Map<String, Object> body = (Map<String, Object>) upResponse.getEntity();
        assertEquals("UniSphere", body.get("platform"));
        assertEquals("One Platform. Every Student Need.", body.get("slogan"));
        assertEquals("UP", body.get("status"));
        assertNotNull(body.get("javaVersion"));
        assertEquals("UP", body.get("database"));

        assertEquals(List.of(
                "UniStudent (SOAP)",
                "UniStudy (REST)",
                "UniResources (REST + XML/XSD/XPath)",
                "UniCareer (REST)",
                "UniCommunity (REST)",
                "UniCampus (REST)",
                "UniSkills (REST)",
                "UniAI (REST + OpenRouter)"
        ), body.get("mvpModules"));
        assertEquals(List.of(), body.get("plannedExtensions"));
        assertTrue(body.keySet().containsAll(List.of(
                "platform", "slogan", "status", "javaVersion", "database", "mvpModules", "plannedExtensions"
        )));

        HealthResource downResource = new HealthResource(() -> false);
        Map<String, Object> downBody = (Map<String, Object>) downResource.checkHealth().getEntity();
        assertEquals("UNREACHABLE", downBody.get("database"));
    }
}
