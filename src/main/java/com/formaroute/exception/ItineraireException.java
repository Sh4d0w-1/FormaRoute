package com.formaroute.exception;

public class ItineraireException extends RuntimeException {
    public ItineraireException(String message) {
        super(message);
    }
    
    public ItineraireException(String message, Throwable cause) {
        super(message, cause);
    }
}

