package com.formaroute.exception;

public class AdresseNonTrouveeException extends RuntimeException {
    public AdresseNonTrouveeException(String adresse) {
        super("Adresse non trouvée: " + adresse);
    }
}

