package com.unisphere.config;

import com.unisphere.business.BusinessException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.Map;

/**
 * Convertit proprement les {@link BusinessException} en réponses JSON avec code HTTP adapté.
 */
@Provider
public class BusinessExceptionMapper implements ExceptionMapper<BusinessException> {

    @Override
    public Response toResponse(BusinessException exception) {
        int status = exception.getStatusCode() >= 400 ? exception.getStatusCode() : 400;
        return Response.status(status)
                .type("application/json; charset=UTF-8")
                .entity(Map.of("error", exception.getMessage(), "status", status))
                .build();
    }
}
