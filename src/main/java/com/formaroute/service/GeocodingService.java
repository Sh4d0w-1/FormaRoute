package com.formaroute.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.formaroute.exception.AdresseNonTrouveeException;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;
import java.util.Optional;

/**
 * Service de géocodage utilisant Nominatim (OpenStreetMap)
 * Documentation: https://nominatim.org/release-docs/develop/api/Search/
 * 
 * Gratuit et sans clé API nécessaire, mais avec limitations de taux.
 * Pour production, considérez utiliser une instance Nominatim dédiée.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class GeocodingService {
    
    private final RestTemplate restTemplate;
    
    @Value("${nominatim.api.base-url:https://nominatim.openstreetmap.org}")
    private String baseUrl;
    
    @Value("${nominatim.api.timeout:3000}")
    private int timeout;
    
    @Value("${nominatim.api.rate-limit-delay:1000}")
    private long rateLimitDelay;
    
    private static final String SEARCH_ENDPOINT = "/search";
    private static final String REVERSE_ENDPOINT = "/reverse";
    
    /**
     * Convertit une adresse en coordonnées GPS (géocodage)
     * 
     * @param adresse Adresse à géocoder (ex: "Caen, Normandie, France")
     * @return Coordonnées GPS (latitude, longitude)
     * @throws AdresseNonTrouveeException si l'adresse n'est pas trouvée
     */
    public Coordinates geocoderAdresse(String adresse) {
        if (adresse == null || adresse.trim().isEmpty()) {
            throw new AdresseNonTrouveeException("Adresse vide");
        }
        
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl + SEARCH_ENDPOINT)
                .queryParam("q", adresse)
                .queryParam("format", "json")
                .queryParam("limit", "1")
                .queryParam("addressdetails", "1")
                .toUriString();
        
        try {
            // Ajouter un délai pour respecter les limites de taux (1 requête/seconde)
            Thread.sleep(rateLimitDelay);
            
            log.debug("Géocodage de l'adresse: {}", adresse);
            NominatimResponse[] responses = restTemplate.getForObject(url, NominatimResponse[].class);
            
            if (responses != null && responses.length > 0) {
                NominatimResponse response = responses[0];
                Coordinates coords = new Coordinates(
                    Double.parseDouble(response.lat),
                    Double.parseDouble(response.lon)
                );
                log.info("Adresse géocodée avec succès: {} -> ({}, {})", adresse, coords.getLatitude(), coords.getLongitude());
                return coords;
            } else {
                log.warn("Aucun résultat trouvé pour l'adresse: {}", adresse);
                throw new AdresseNonTrouveeException(adresse);
            }
            
        } catch (AdresseNonTrouveeException e) {
            throw e;
            
        } catch (ResourceAccessException e) {
            log.error("Timeout lors du géocodage après {}ms: {}", timeout, e.getMessage());
            throw new AdresseNonTrouveeException(adresse + " (timeout)");
            
        } catch (HttpClientErrorException e) {
            int statusCode = e.getStatusCode().value();
            log.error("Erreur HTTP {} lors du géocodage: {}", statusCode, e.getMessage());
            throw new AdresseNonTrouveeException(adresse + " (erreur HTTP " + statusCode + ")");
            
        } catch (HttpServerErrorException e) {
            int statusCode = e.getStatusCode().value();
            log.error("Erreur serveur HTTP {} lors du géocodage: {}", statusCode, e.getMessage());
            throw new AdresseNonTrouveeException(adresse + " (erreur serveur)");
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Interruption lors du géocodage: {}", e.getMessage());
            throw new AdresseNonTrouveeException(adresse + " (interruption)");
            
        } catch (Exception e) {
            log.error("Erreur inattendue lors du géocodage: {}", e.getMessage(), e);
            throw new AdresseNonTrouveeException(adresse + " (erreur: " + e.getMessage() + ")");
        }
    }
    
    /**
     * Convertit une adresse en coordonnées GPS (géocodage) - version avec Optional
     * 
     * @param adresse Adresse à géocoder
     * @return Optional contenant les coordonnées si trouvées, vide sinon
     */
    public Optional<Coordinates> geocoderAdresseOptional(String adresse) {
        try {
            return Optional.of(geocoderAdresse(adresse));
        } catch (AdresseNonTrouveeException e) {
            return Optional.empty();
        }
    }
    
    /**
     * Convertit une adresse en coordonnées GPS (géocodage) - méthode de compatibilité
     * @deprecated Utiliser geocoderAdresse() à la place
     */
    @Deprecated
    public Coordinates geocodeAddress(String address) {
        return geocoderAdresse(address);
    }
    
    /**
     * Convertit des coordonnées GPS en adresse (géocodage inverse)
     * 
     * @param latitude Latitude
     * @param longitude Longitude
     * @return Adresse formatée
     * @throws AdresseNonTrouveeException si l'adresse n'est pas trouvée
     */
    public String reverseGeocode(Double latitude, Double longitude) {
        if (latitude == null || longitude == null) {
            throw new IllegalArgumentException("Coordonnées invalides");
        }
        
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl + REVERSE_ENDPOINT)
                .queryParam("lat", latitude)
                .queryParam("lon", longitude)
                .queryParam("format", "json")
                .toUriString();
        
        try {
            Thread.sleep(rateLimitDelay); // Respecter les limites de taux
            
            log.debug("Géocodage inverse: ({}, {})", latitude, longitude);
            ReverseGeocodeResponse response = restTemplate.getForObject(url, ReverseGeocodeResponse.class);
            
            if (response != null && response.address != null) {
                String adresse = formatAddress(response.address);
                log.info("Géocodage inverse réussi: ({}, {}) -> {}", latitude, longitude, adresse);
                return adresse;
            } else {
                log.warn("Aucune adresse trouvée pour les coordonnées: ({}, {})", latitude, longitude);
                throw new AdresseNonTrouveeException("Coordonnées (" + latitude + ", " + longitude + ")");
            }
            
        } catch (AdresseNonTrouveeException e) {
            throw e;
            
        } catch (ResourceAccessException e) {
            log.error("Timeout lors du géocodage inverse après {}ms: {}", timeout, e.getMessage());
            throw new AdresseNonTrouveeException("Coordonnées (" + latitude + ", " + longitude + ") - timeout");
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Interruption lors du géocodage inverse: {}", e.getMessage());
            throw new AdresseNonTrouveeException("Coordonnées (" + latitude + ", " + longitude + ") - interruption");
            
        } catch (Exception e) {
            log.error("Erreur lors du géocodage inverse: {}", e.getMessage(), e);
            throw new AdresseNonTrouveeException("Coordonnées (" + latitude + ", " + longitude + ") - erreur: " + e.getMessage());
        }
    }
    
    private String formatAddress(ReverseGeocodeResponse.Address address) {
        StringBuilder sb = new StringBuilder();
        if (address.road != null) sb.append(address.road).append(", ");
        if (address.postcode != null) sb.append(address.postcode).append(" ");
        if (address.city != null) sb.append(address.city);
        else if (address.town != null) sb.append(address.town);
        else if (address.village != null) sb.append(address.village);
        if (address.country != null) sb.append(", ").append(address.country);
        return sb.toString().trim();
    }
    
    // Classes internes pour mapper la réponse JSON
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class NominatimResponse {
        private String lat;
        private String lon;
        @JsonProperty("display_name")
        private String displayName;
    }
    
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ReverseGeocodeResponse {
        private Address address;
        
        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class Address {
            private String road;
            private String postcode;
            private String city;
            private String town;
            private String village;
            private String country;
        }
    }
    
    @Data
    @RequiredArgsConstructor
    public static class Coordinates {
        private final Double latitude;
        private final Double longitude;
    }
}

