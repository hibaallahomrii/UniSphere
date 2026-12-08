package com.unisphere.security;

import com.unisphere.business.BusinessException;
import com.unisphere.config.GenericExceptionMapper;
import com.unisphere.dao.AuthDAO;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AuthFilterTest {

    @Test
    void shouldAllowHealthLoginRegisterAndOptionsWithoutToken() {
        AuthFilter filter = new AuthFilter(stubAuthDao(true, "STUDENT"));

        for (String path : new String[]{"health", "/health/", "auth/login", "auth/register"}) {
            FakeContext ctx = new FakeContext("GET", path, null);
            filter.filter(ctx.proxy());
            assertNull(ctx.abortedResponse, "Le chemin public doit passer sans token : " + path);
        }

        FakeContext optionsCtx = new FakeContext("OPTIONS", "study/courses", null);
        filter.filter(optionsCtx.proxy());
        assertNull(optionsCtx.abortedResponse);
    }

    @Test
    void shouldRejectProtectedRoutesWithoutValidActiveStudentBearerToken() {
        AuthFilter activeFilter = new AuthFilter(stubAuthDao(true, "STUDENT"));

        for (String protectedPath : new String[]{"auth/me", "students/me", "study/courses", "resources", "career/offers", "community/posts", "campus/events", "ai/ask"}) {
            FakeContext missingCtx = new FakeContext("GET", protectedPath, null);
            activeFilter.filter(missingCtx.proxy());
            assertNotNull(missingCtx.abortedResponse);
            assertEquals(401, missingCtx.abortedResponse.getStatus());
        }

        String validToken = TokenService.generateToken(1, "UNI-2026-001", "salma@edu", "STUDENT");

        // Jeton valide + étudiant actif -> accès accordé
        FakeContext okCtx = new FakeContext("GET", "study/courses", "Bearer " + validToken);
        activeFilter.filter(okCtx.proxy());
        assertNull(okCtx.abortedResponse);
        AuthenticatedStudent authenticated = AuthFilter.requireStudent(okCtx.proxy());
        assertEquals(1, authenticated.id());
        assertEquals("STUDENT", authenticated.role());

        // Jeton falsifié -> 401
        FakeContext tamperedCtx = new FakeContext("GET", "study/courses", "Bearer " + validToken + "x");
        activeFilter.filter(tamperedCtx.proxy());
        assertNotNull(tamperedCtx.abortedResponse);
        assertEquals(401, tamperedCtx.abortedResponse.getStatus());

        // Compte désactivé en base ou non STUDENT -> 401
        AuthFilter inactiveFilter = new AuthFilter(stubAuthDao(false, "STUDENT"));
        FakeContext inactiveCtx = new FakeContext("GET", "study/courses", "Bearer " + validToken);
        inactiveFilter.filter(inactiveCtx.proxy());
        assertNotNull(inactiveCtx.abortedResponse);
        assertEquals(401, inactiveCtx.abortedResponse.getStatus());

        FakeContext noPropCtx = new FakeContext("GET", "study/courses", null);
        BusinessException unauth = assertThrows(BusinessException.class,
                () -> AuthFilter.requireStudent(noPropCtx.proxy()));
        assertEquals(401, unauth.getStatusCode());
    }

    @Test
    void genericExceptionMapperShouldReturnSafeJsonWithoutSensitiveDetails() {
        GenericExceptionMapper mapper = new GenericExceptionMapper();

        Response notFound = mapper.toResponse(new WebApplicationException(404));
        assertEquals(404, notFound.getStatus());

        Response badJson = mapper.toResponse(new WebApplicationException(400));
        assertEquals(400, badJson.getStatus());

        Response internal = mapper.toResponse(new RuntimeException("SQL failed near password_hash='secret'"));
        assertEquals(500, internal.getStatus());
        String body = String.valueOf(internal.getEntity());
        assertFalse(body.contains("password_hash"));
        assertFalse(body.contains("secret"));
    }

    private AuthDAO stubAuthDao(boolean active, String role) {
        return new AuthDAO() {
            @Override
            public Optional<StoredCredentials> findActiveCredentialsByEmail(String email) {
                return Optional.empty();
            }

            @Override
            public Optional<AuthenticatedStudent> findActiveStudentById(int id) {
                if (!active || !"STUDENT".equals(role)) {
                    return Optional.empty();
                }
                return Optional.of(new AuthenticatedStudent(
                        id, "UNI-2026-00" + id, "salma@edu", "Salma", "Benali", "GL", "ING3", 5, "STUDENT"));
            }
        };
    }

    private static final class FakeContext {
        final String method;
        final String path;
        final String authHeader;
        final Map<String, Object> properties = new HashMap<>();
        Response abortedResponse;

        FakeContext(String method, String path, String authHeader) {
            this.method = method;
            this.path = path;
            this.authHeader = authHeader;
        }

        ContainerRequestContext proxy() {
            UriInfo uriInfo = (UriInfo) Proxy.newProxyInstance(
                    UriInfo.class.getClassLoader(),
                    new Class<?>[]{UriInfo.class},
                    (p, m, args) -> "getPath".equals(m.getName()) ? path : null
            );

            return (ContainerRequestContext) Proxy.newProxyInstance(
                    ContainerRequestContext.class.getClassLoader(),
                    new Class<?>[]{ContainerRequestContext.class},
                    (p, m, args) -> switch (m.getName()) {
                        case "getMethod" -> method;
                        case "getUriInfo" -> uriInfo;
                        case "getHeaderString" -> HttpHeaders.AUTHORIZATION.equalsIgnoreCase((String) args[0]) ? authHeader : null;
                        case "setProperty" -> {
                            properties.put((String) args[0], args[1]);
                            yield null;
                        }
                        case "getProperty" -> properties.get(args[0]);
                        case "abortWith" -> {
                            abortedResponse = (Response) args[0];
                            yield null;
                        }
                        default -> null;
                    }
            );
        }
    }
}
