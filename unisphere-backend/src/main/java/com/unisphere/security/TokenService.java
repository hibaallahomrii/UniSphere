package com.unisphere.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Optional;

/**
 * Gère la génération et la validation de jetons Bearer signés (HMAC-SHA256).
 * Utilise UNISPHERE_AUTH_SECRET (env ou propriété JVM) ou une clé éphémère aléatoire
 * générée au démarrage si absent, afin de ne jamais conserver de secret codé en dur.
 * N'accepte que les jetons valides portant strictement le rôle STUDENT.
 */
public final class TokenService {

    public static final String ENV_AUTH_SECRET = "UNISPHERE_AUTH_SECRET";
    public static final String PROP_AUTH_SECRET = "unisphere.auth.secret";

    private static final long DEFAULT_TTL_SECONDS = 12L * 3600L;
    private static final byte[] EPHEMERAL_RUNTIME_KEY = generateEphemeralKey();

    private TokenService() {
    }

    private static byte[] generateEphemeralKey() {
        byte[] key = new byte[32];
        new SecureRandom().nextBytes(key);
        return key;
    }

    public static boolean hasConfiguredSecret() {
        String env = System.getenv(ENV_AUTH_SECRET);
        if (env != null && !env.isBlank()) {
            return true;
        }
        String prop = System.getProperty(PROP_AUTH_SECRET);
        return prop != null && !prop.isBlank();
    }

    public static String generateToken(int studentId, String matricule, String email, String role) {
        if (!"STUDENT".equalsIgnoreCase(role)) {
            throw new IllegalArgumentException("Seul le rôle STUDENT est autorisé.");
        }
        if (matricule == null || matricule.contains("|") || email == null || email.contains("|")) {
            throw new IllegalArgumentException("Format matricule ou email invalide pour le jeton.");
        }
        long exp = Instant.now().getEpochSecond() + DEFAULT_TTL_SECONDS;
        String payload = studentId + "|" + matricule + "|" + email + "|STUDENT|" + exp;
        String encodedPayload = Base64.getUrlEncoder().withoutPadding()
                .encodeToString(payload.getBytes(StandardCharsets.UTF_8));
        String signature = sign(encodedPayload);
        return encodedPayload + "." + signature;
    }

    public static Optional<TokenClaims> verifyToken(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        String[] parts = token.split("\\.");
        if (parts.length != 2) {
            return Optional.empty();
        }
        String encodedPayload = parts[0];
        String providedSig = parts[1];
        String expectedSig = sign(encodedPayload);

        if (!MessageDigest.isEqual(
                expectedSig.getBytes(StandardCharsets.UTF_8),
                providedSig.getBytes(StandardCharsets.UTF_8))) {
            return Optional.empty();
        }

        try {
            String decoded = new String(Base64.getUrlDecoder().decode(encodedPayload), StandardCharsets.UTF_8);
            String[] fields = decoded.split("\\|");
            if (fields.length != 5) {
                return Optional.empty();
            }
            int studentId = Integer.parseInt(fields[0]);
            String matricule = fields[1];
            String email = fields[2];
            String role = fields[3];
            long exp = Long.parseLong(fields[4]);

            if (!"STUDENT".equals(role) || Instant.now().getEpochSecond() > exp) {
                return Optional.empty();
            }
            return Optional.of(new TokenClaims(studentId, matricule, email, role));
        } catch (RuntimeException e) {
            return Optional.empty();
        }
    }

    private static String sign(String data) {
        byte[] key = resolveSigningKey();
        return Base64.getUrlEncoder().withoutPadding().encodeToString(PasswordHasher.hmacSha256(key, data));
    }

    private static byte[] resolveSigningKey() {
        String envSecret = System.getenv(ENV_AUTH_SECRET);
        if (envSecret != null && !envSecret.isBlank()) {
            return envSecret.getBytes(StandardCharsets.UTF_8);
        }
        String propSecret = System.getProperty(PROP_AUTH_SECRET);
        if (propSecret != null && !propSecret.isBlank()) {
            return propSecret.getBytes(StandardCharsets.UTF_8);
        }
        return EPHEMERAL_RUNTIME_KEY;
    }

    public record TokenClaims(int studentId, String matricule, String email, String role) {
    }
}
