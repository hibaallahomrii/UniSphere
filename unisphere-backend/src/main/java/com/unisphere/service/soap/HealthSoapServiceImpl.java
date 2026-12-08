package com.unisphere.service.soap;

import jakarta.jws.WebService;

/**
 * Implémentation du service SOAP de test de disponibilité (Phase 1).
 */
@WebService(
        endpointInterface = "com.unisphere.service.soap.HealthSoapService",
        serviceName = "HealthSoapService",
        targetNamespace = "http://soap.service.unisphere.com/"
)
public class HealthSoapServiceImpl implements HealthSoapService {

    @Override
    public String ping() {
        return "UniSphere SOAP Service OK (Jakarta XML Web Services / Tomcat 10.1)";
    }

    @Override
    public String getPlatformInfo() {
        return "UniSphere - One Platform. Every Student Need. (MVP Phase 1)";
    }
}
