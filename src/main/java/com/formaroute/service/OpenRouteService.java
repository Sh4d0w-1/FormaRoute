package com.formaroute.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

/**
 * Service pour intégrer OpenRouteService API
 * Documentation: https://openrouteservice.org/dev/#/api-docs
 * 
 * Pour utiliser ce service :
 * 1. Créer un compte sur https://openrouteservice.org/
 * 2. Obtenir une clé API gratuite
 * 3. Ajouter dans application.properties : openrouteservice.api.key=votre_cle
 */
@Service
@RequiredArgsConstructor
public class OpenRouteService {
    
    private final RestTemplate restTemplate;
    
    @Value("${openrouteservice.api.key:}")
    private String apiKey;
    
    @Value("${openrouteservice.api.enabled:false}")
    private boolean enabled;
    
    private static final String BASE_URL = "https://api.openrouteservice.org/v2";
    
    /**
     * Calcule l'itinéraire entre deux points en voiture
     */
    public RouteResponse calculerItineraireVoiture(Double lat1, Double lon1, Double lat2, Double lon2) {
        if (!enabled || apiKey == null || apiKey.isEmpty()) {
            return null; // Retourne null si le service n'est pas configuré
        }
        
        String url = UriComponentsBuilder.fromHttpUrl(BASE_URL + "/directions/driving-car")
                .queryParam("api_key", apiKey)
                .queryParam("start", lon1 + "," + lat1)
                .queryParam("end", lon2 + "," + lat2)
                .toUriString();
        
        try {
            return restTemplate.getForObject(url, RouteResponse.class);
        } catch (Exception e) {
            System.err.println("Erreur lors de l'appel à OpenRouteService: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * Calcule l'itinéraire en transport public
     */
    public RouteResponse calculerItineraireTransportPublic(Double lat1, Double lon1, Double lat2, Double lon2) {
        if (!enabled || apiKey == null || apiKey.isEmpty()) {
            return null;
        }
        
        // Note: OpenRouteService nécessite un profil spécifique pour les transports publics
        // Vérifiez la documentation pour le profil exact (varie selon la région)
        String url = UriComponentsBuilder.fromHttpUrl(BASE_URL + "/directions/public-transport")
                .queryParam("api_key", apiKey)
                .queryParam("start", lon1 + "," + lat1)
                .queryParam("end", lon2 + "," + lat2)
                .toUriString();
        
        try {
            return restTemplate.getForObject(url, RouteResponse.class);
        } catch (Exception e) {
            System.err.println("Erreur lors de l'appel à OpenRouteService (transport public): " + e.getMessage());
            return null;
        }
    }
    
    // Classes internes pour mapper la réponse JSON
    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class RouteResponse {
        private List<RouteData> routes;
        
        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class RouteData {
            private RouteSummary summary;
            private RouteGeometry geometry;
        }
        
        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class RouteSummary {
            private Double distance; // en mètres
            private Double duration; // en secondes
        }
        
        @Data
        @JsonIgnoreProperties(ignoreUnknown = true)
        public static class RouteGeometry {
            private List<List<Double>> coordinates;
        }
    }
}

