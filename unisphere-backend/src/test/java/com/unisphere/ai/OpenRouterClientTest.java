package com.unisphere.ai;

import org.junit.jupiter.api.Test;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLParameters;
import java.io.IOException;
import java.net.Authenticator;
import java.net.CookieHandler;
import java.net.ProxySelector;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpHeaders;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpenRouterClientTest {

    @Test
    void missingApiKeyShouldReportUnconfiguredAndNeverFakeAnswer() {
        OpenRouterClient client = new OpenRouterClient("", OpenRouterClient.DEFAULT_MODEL,
                OpenRouterClient.DEFAULT_BASE_URL, Duration.ofSeconds(10));

        assertFalse(client.isConfigured());
        OpenRouterClient.CompletionResult result = client.askClaude("system", "question");
        assertFalse(result.configured());
        assertFalse(result.success());
        assertNull(result.content());
        assertTrue(result.errorReason().contains("OPENROUTER_API_KEY"));
    }

    @Test
    void validResponseShouldExtractModelContentAndErrorsShouldNeverLeakApiKey() {
        String fakeSecret = "sk-or-secret-do-not-leak-999";
        HttpClient okStub = stubHttpClient(200, """
                {
                  "choices": [
                    {
                      "message": {
                        "role": "assistant",
                        "content": "Planifie deux créneaux de 45 minutes sur les statistiques."
                      }
                    }
                  ]
                }
                """);
        OpenRouterClient okClient = new OpenRouterClient(
                fakeSecret, OpenRouterClient.DEFAULT_MODEL, OpenRouterClient.DEFAULT_BASE_URL, Duration.ofSeconds(10), okStub);
        assertTrue(okClient.isConfigured());
        OpenRouterClient.CompletionResult okRes = okClient.askClaude("system", "prompt");
        assertTrue(okRes.success());
        assertEquals("Planifie deux créneaux de 45 minutes sur les statistiques.", okRes.content());

        HttpClient errStub = stubHttpClient(503, "{\"error\":\"upstream\"}");
        OpenRouterClient errClient = new OpenRouterClient(
                fakeSecret, OpenRouterClient.DEFAULT_MODEL, OpenRouterClient.DEFAULT_BASE_URL, Duration.ofSeconds(10), errStub);
        OpenRouterClient.CompletionResult errRes = errClient.askClaude("system", "prompt");
        assertTrue(errRes.configured());
        assertFalse(errRes.success());
        assertFalse(errRes.errorReason().contains(fakeSecret));
    }

    private static HttpClient stubHttpClient(int statusCode, String body) {
        return new HttpClient() {
            @Override public Optional<CookieHandler> cookieHandler() { return Optional.empty(); }
            @Override public Optional<Duration> connectTimeout() { return Optional.of(Duration.ofSeconds(5)); }
            @Override public Redirect followRedirects() { return Redirect.NEVER; }
            @Override public Optional<ProxySelector> proxy() { return Optional.empty(); }
            @Override public SSLContext sslContext() { return null; }
            @Override public SSLParameters sslParameters() { return null; }
            @Override public Optional<Authenticator> authenticator() { return Optional.empty(); }
            @Override public Version version() { return Version.HTTP_1_1; }
            @Override public Optional<Executor> executor() { return Optional.empty(); }

            @Override
            @SuppressWarnings("unchecked")
            public <T> HttpResponse<T> send(HttpRequest request, HttpResponse.BodyHandler<T> handler)
                    throws IOException {
                return (HttpResponse<T>) new HttpResponse<String>() {
                    @Override public int statusCode() { return statusCode; }
                    @Override public HttpRequest request() { return request; }
                    @Override public Optional<HttpResponse<String>> previousResponse() { return Optional.empty(); }
                    @Override public HttpHeaders headers() { return HttpHeaders.of(Map.of(), (k, v) -> true); }
                    @Override public String body() { return body; }
                    @Override public Optional<javax.net.ssl.SSLSession> sslSession() { return Optional.empty(); }
                    @Override public URI uri() { return request.uri(); }
                    @Override public Version version() { return Version.HTTP_1_1; }
                };
            }

            @Override
            public <T> CompletableFuture<HttpResponse<T>> sendAsync(HttpRequest request, HttpResponse.BodyHandler<T> handler) {
                throw new UnsupportedOperationException();
            }

            @Override
            public <T> CompletableFuture<HttpResponse<T>> sendAsync(HttpRequest request,
                    HttpResponse.BodyHandler<T> handler, HttpResponse.PushPromiseHandler<T> pushPromiseHandler) {
                throw new UnsupportedOperationException();
            }
        };
    }
}
