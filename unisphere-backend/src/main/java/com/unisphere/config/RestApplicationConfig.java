package com.unisphere.config;

import com.unisphere.security.AuthFilter;
import org.glassfish.jersey.server.ResourceConfig;

/**
 * Configuration principale de Jersey 3.1 pour les services REST (/api/*).
 */
public class RestApplicationConfig extends ResourceConfig {

    public RestApplicationConfig() {
        packages("com.unisphere.service.rest");
        register(CorsFilter.class);
        register(AuthFilter.class);
        register(BusinessExceptionMapper.class);
        register(GenericExceptionMapper.class);
    }
}
