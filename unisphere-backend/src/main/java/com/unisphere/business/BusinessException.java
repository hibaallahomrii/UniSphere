package com.unisphere.business;

/**
 * Exception métier générique utilisée par la couche Business pour signaler
 * des violations de règles (doublons, validation XSD, éligibilité, etc.).
 */
public class BusinessException extends RuntimeException {

    private final int statusCode;

    public BusinessException(String message) {
        this(message, 400);
    }

    public BusinessException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public BusinessException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = 400;
    }

    public int getStatusCode() {
        return statusCode;
    }
}
