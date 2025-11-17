package com.formaroute.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

/**
 * Service de géocodage utilisant Nominatim (OpenStreetMap)
 * Documentation: https://nominatim.org/release-docs/develop/api/Search/
 * 
 * Gratuit et sans clé API nécessaire, mais avec limitations de taux.
 * Pour production, considérez utiliser une instance Nominatim dédiée.
 */
@Service
@RequiredArgsConstructor
public class GeocodingService {
    
    private final RestTemplate restTemplate;
    
    private static final String NOMINATIM_URL = "https://nominatim.openstreetmap.org/search";
    
    /**
     * Convertit une adresse en coordonnées GPS (géocodage)
     * @param address Adresse à géocoder (ex: "Caen, Normandie, France")
     * @return Coordonnées GPS (latitude, longitude) ou null si non trouvé
     */
    public Coordinates geocodeAddress(String address) {
        String url = UriComponentsBuilder.fromHttpUrl(NOMINATIM_URL)
                .queryParam("q", address)
                .queryParam("format", "json")
                .queryParam("limit", "1")
                .queryParam("addressdetails", "1")
                .toUriString();
        
        try {
            // Ajouter un délai pour respecter les limites de taux (1 requête/seconde)
            Thread.sleep(1000);
            
            NominatimResponse[] responses = restTemplate.getForObject(url, NominatimResponse[].class);
            
            if (responses != null && responses.length > 0) {
                NominatimResponse response = responses[0];
                return new Coordinates(
                    Double.parseDouble(response.lat),
                    Double.parseDouble(response.lon)
                );
            }
        } catch (Exception e) {
            System.err.println("Erreur lors du géocodage: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Convertit des coordonnées GPS en adresse (géocodage inverse)
     * @param latitude Latitude
     * @param longitude Longitude
     * @return Adresse formatée ou null si non trouvé
     */
    public String reverseGeocode(Double latitude, Double longitude) {
        String url = UriComponentsBuilder.fromHttpUrl("https://nominatim.openstreetmap.org/reverse")
                .queryParam("lat", latitude)
                .queryParam("lon", longitude)
                .queryParam("format", "json")
                .toUriString();
        
        try {
            Thread.sleep(1000); // Respecter les limites de taux
            
            ReverseGeocodeResponse response = restTemplate.getForObject(url, ReverseGeocodeResponse.class);
            
            if (response != null && response.address != null) {
                return formatAddress(response.address);
            }
        } catch (Exception e) {
            System.err.println("Erreur lors du géocodage inverse: " + e.getMessage());
        }
        
        return null;
    }
    
    private String formatAddress(Address address) {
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

