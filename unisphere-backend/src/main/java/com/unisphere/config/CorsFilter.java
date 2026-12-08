package com.unisphere.config;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.container.PreMatching;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

import java.io.IOException;

/**
 * Filtre CORS autorisant le frontend React (http://localhost:5173) à appeler les API REST.
 */
@Provider
@PreMatching
public class CorsFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final String ALLOWED_ORIGIN = "http://localhost:5173";

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        if ("OPTIONS".equalsIgnoreCase(requestContext.getMethod())) {
            Response.ResponseBuilder builder = Response.ok();
            addCorsHeaders(builder);
            requestContext.abortWith(builder.build());
        }
    }

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext)
            throws IOException {
        responseContext.getHeaders().putSingle("Access-Control-Allow-Origin", ALLOWED_ORIGIN);
        responseContext.getHeaders().putSingle("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        responseContext.getHeaders().putSingle("Access-Control-Allow-Headers", "Content-Type, Authorization, Accept");
        responseContext.getHeaders().putSingle("Access-Control-Allow-Credentials", "true");
        if (responseContext.getMediaType() != null
                && "application".equalsIgnoreCase(responseContext.getMediaType().getType())
                && "json".equalsIgnoreCase(responseContext.getMediaType().getSubtype())) {
            responseContext.getHeaders().putSingle("Content-Type", "application/json; charset=UTF-8");
        }
    }

    private void addCorsHeaders(Response.ResponseBuilder builder) {
        builder.header("Access-Control-Allow-Origin", ALLOWED_ORIGIN);
        builder.header("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        builder.header("Access-Control-Allow-Headers", "Content-Type, Authorization, Accept");
        builder.header("Access-Control-Allow-Credentials", "true");
    }
}
