package com.unisphere.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Passerelle serveur sécurisée vers l'API OpenRouter (modèles Claude).
 * La clé API est lue uniquement depuis la variable d'environnement OPENROUTER_API_KEY,
 * sans jamais être exposée au frontend ni journalisée.
 */
public class OpenRouterClient {

    public static final String DEFAULT_BASE_URL = "https://openrouter.ai/api/v1/chat/completions";
    public static final String DEFAULT_MODEL = "anthropic/claude-3.5-sonnet";
    private static final int DEFAULT_TIMEOUT_SECONDS = 25;

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final String apiKey;
    private final String model;
    private final String baseUrl;
    private final Duration timeout;
    private final HttpClient httpClient;

    public record CompletionResult(boolean configured, boolean success, String model, String content, String errorReason) {
    }

    public OpenRouterClient() {
        this(
                resolveEnv("OPENROUTER_API_KEY", null),
                resolveEnv("OPENROUTER_MODEL", DEFAULT_MODEL),
                resolveEnv("OPENROUTER_BASE_URL", DEFAULT_BASE_URL),
                parseTimeout(resolveEnv("OPENROUTER_TIMEOUT_SECONDS", String.valueOf(DEFAULT_TIMEOUT_SECONDS)))
        );
    }

    public OpenRouterClient(String apiKey, String model, String baseUrl, Duration timeout) {
        this(
                apiKey,
                model,
                baseUrl,
                timeout,
                HttpClient.newBuilder()
                        .connectTimeout(timeout == null ? Duration.ofSeconds(DEFAULT_TIMEOUT_SECONDS) : timeout)
                        .build()
        );
    }

    OpenRouterClient(String apiKey, String model, String baseUrl, Duration timeout, HttpClient httpClient) {
        this.apiKey = apiKey == null ? "" : apiKey.trim();
        this.model = (model == null || model.isBlank()) ? DEFAULT_MODEL : model.trim();
        this.baseUrl = (baseUrl == null || baseUrl.isBlank()) ? DEFAULT_BASE_URL : baseUrl.trim();
        this.timeout = timeout == null ? Duration.ofSeconds(DEFAULT_TIMEOUT_SECONDS) : timeout;
        this.httpClient = httpClient;
    }

    public boolean isConfigured() {
        return !apiKey.isBlank();
    }

    public String getModel() {
        return model;
    }

    public CompletionResult askClaude(String systemPrompt, String userPrompt) {
        if (!isConfigured()) {
            return new CompletionResult(
                    false,
                    false,
                    model,
                    null,
                    "Assistant IA non configuré côté serveur (variable OPENROUTER_API_KEY absente)."
            );
        }

        try {
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("model", model);
            body.put("temperature", 0.35);
            body.put("max_tokens", 700);
            body.put("messages", List.of(
                    Map.of("role", "system", "content", systemPrompt),
                    Map.of("role", "user", "content", userPrompt)
            ));

            String jsonBody = OBJECT_MAPPER.writeValueAsString(body);
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(baseUrl))
                    .timeout(timeout)
                    .header("Content-Type", "application/json; charset=UTF-8")
                    .header("Authorization", "Bearer " + apiKey)
                    .header("HTTP-Referer", "https://unisphere.local")
                    .header("X-Title", "UniSphere Student Assistant")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                return new CompletionResult(
                        true,
                        false,
                        model,
                        null,
                        "Le service OpenRouter est momentanément indisponible (code " + response.statusCode() + ")."
                );
            }

            JsonNode root = OBJECT_MAPPER.readTree(response.body());
            JsonNode choices = root.path("choices");
            if (!choices.isArray() || choices.isEmpty()) {
                return new CompletionResult(
                        true,
                        false,
                        model,
                        null,
                        "Réponse vide reçue du modèle configuré."
                );
            }

            String content = choices.get(0).path("message").path("content").asText("").trim();
            if (content.isBlank()) {
                return new CompletionResult(
                        true,
                        false,
                        model,
                        null,
                        "Le modèle n'a retourné aucun texte exploitable."
                );
            }

            return new CompletionResult(true, true, model, content, null);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new CompletionResult(true, false, model, null, "Requête interrompue auprès d'OpenRouter.");
        } catch (IOException | RuntimeException e) {
            return new CompletionResult(
                    true,
                    false,
                    model,
                    null,
                    "Connexion impossible au service d'assistance IA OpenRouter."
            );
        }
    }

    private static String resolveEnv(String key, String fallback) {
        String env = System.getenv(key);
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        String sysProp = System.getProperty(key);
        if (sysProp != null && !sysProp.isBlank()) {
            return sysProp.trim();
        }
        return fallback;
    }

    private static Duration parseTimeout(String raw) {
        try {
            int seconds = Integer.parseInt(raw);
            return Duration.ofSeconds(Math.max(5, Math.min(60, seconds)));
        } catch (NumberFormatException e) {
            return Duration.ofSeconds(DEFAULT_TIMEOUT_SECONDS);
        }
    }
}
