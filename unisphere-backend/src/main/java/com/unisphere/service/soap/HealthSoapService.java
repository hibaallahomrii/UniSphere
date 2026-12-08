package com.unisphere.service.soap;

import jakarta.jws.WebMethod;
import jakarta.jws.WebService;

/**
 * Contrat SOAP minimal de vérification (Phase 1).
 * Permet de valider le déploiement JAX-WS sur Tomcat 10.1 (/ws/health?wsdl).
 */
@WebService(targetNamespace = "http://soap.service.unisphere.com/")
public interface HealthSoapService {

    @WebMethod
    String ping();

    @WebMethod
    String getPlatformInfo();
}
