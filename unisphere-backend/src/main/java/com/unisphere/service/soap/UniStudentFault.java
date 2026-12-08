package com.unisphere.service.soap;

import jakarta.xml.ws.WebFault;

/**
 * Exception SOAP métier du service UniStudent.
 */
@WebFault(name = "UniStudentFault", targetNamespace = "http://soap.service.unisphere.com/")
public class UniStudentFault extends Exception {

    private final int statusCode;

    public UniStudentFault(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getFaultInfo() {
        return getMessage();
    }
}
