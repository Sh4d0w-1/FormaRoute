package com.formaroute.service;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.formaroute.exception.ItineraireException;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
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
 * 3. Ajouter dans application.yml : openrouteservice.api.key=votre_cle
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OpenRouteService {
    
    private final RestTemplate restTemplate;
    
    @Value("${openrouteservice.api.key:}")
    private String apiKey;
    
    @Value("${openrouteservice.api.enabled:false}")
    private boolean enabled;
    
    @Value("${openrouteservice.api.timeout:5000}")
    private int timeout;
    
    @Value("${openrouteservice.api.base-url:https://api.openrouteservice.org/v2}")
    private String baseUrl;
    
    /**
     * Calcule l'itinéraire entre deux points avec un mode de transport spécifique
     * 
     * @param lat1 Latitude du point de départ
     * @param lon1 Longitude du point de départ
     * @param lat2 Latitude du point d'arrivée
     * @param lon2 Longitude du point d'arrivée
     * @param mode Mode de transport : driving-car, cycling-regular, foot-walking, public-transport
     * @return RouteResponse avec les informations de l'itinéraire
     * @throws ItineraireException en cas d'erreur (timeout, 4xx, 5xx)
     */
    public RouteResponse getRouteInfo(Double lat1, Double lon1, Double lat2, Double lon2, String mode) {
        if (!enabled || apiKey == null || apiKey.isEmpty()) {
            log.debug("OpenRouteService désactivé ou clé API manquante");
            return null;
        }
        
        // Valider les coordonnées
        if (lat1 == null || lon1 == null || lat2 == null || lon2 == null) {
            throw new ItineraireException("Coordonnées invalides");
        }
        
        // Valider le mode
        String profile = mapModeToProfile(mode);
        if (profile == null) {
            throw new ItineraireException("Mode de transport non supporté: " + mode);
        }
        
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/directions/" + profile)
                .queryParam("api_key", apiKey)
                .queryParam("start", lon1 + "," + lat1)
                .queryParam("end", lon2 + "," + lat2)
                .toUriString();
        
        try {
            log.debug("Appel OpenRouteService: mode={}, start=({},{}), end=({},{})", mode, lat1, lon1, lat2, lon2);
            RouteResponse response = restTemplate.getForObject(url, RouteResponse.class);
            
            if (response == null || response.getRoutes() == null || response.getRoutes().isEmpty()) {
                log.warn("Aucun itinéraire trouvé pour mode={}, start=({},{}), end=({},{})", mode, lat1, lon1, lat2, lon2);
                throw new ItineraireException("Aucun itinéraire trouvé");
            }
            
            log.info("Itinéraire calculé avec succès: mode={}, distance={}m, durée={}s", 
                    mode, 
                    response.getRoutes().get(0).getSummary().getDistance(),
                    response.getRoutes().get(0).getSummary().getDuration());
            
            return response;
            
        } catch (ResourceAccessException e) {
            log.error("Timeout lors de l'appel à OpenRouteService après {}ms: {}", timeout, e.getMessage());
            throw new ItineraireException("Timeout lors du calcul de l'itinéraire", e);
            
        } catch (HttpClientErrorException e) {
            int statusCode = e.getStatusCode().value();
            log.error("Erreur HTTP {} lors de l'appel à OpenRouteService: {}", statusCode, e.getMessage());
            
            if (statusCode == 400) {
                throw new ItineraireException("Requête invalide (coordonnées ou paramètres incorrects)", e);
            } else if (statusCode == 401 || statusCode == 403) {
                throw new ItineraireException("Clé API invalide ou expirée", e);
            } else if (statusCode == 404) {
                throw new ItineraireException("Aucun itinéraire trouvé pour ces coordonnées", e);
            } else {
                throw new ItineraireException("Erreur client HTTP " + statusCode, e);
            }
            
        } catch (HttpServerErrorException e) {
            int statusCode = e.getStatusCode().value();
            log.error("Erreur serveur HTTP {} lors de l'appel à OpenRouteService: {}", statusCode, e.getMessage());
            throw new ItineraireException("Erreur serveur OpenRouteService (HTTP " + statusCode + ")", e);
            
        } catch (Exception e) {
            log.error("Erreur inattendue lors de l'appel à OpenRouteService: {}", e.getMessage(), e);
            throw new ItineraireException("Erreur lors du calcul de l'itinéraire: " + e.getMessage(), e);
        }
    }
    
    /**
     * Mappe le mode de transport vers le profil OpenRouteService
     */
    private String mapModeToProfile(String mode) {
        if (mode == null) {
            return "driving-car";
        }
        
        return switch (mode.toLowerCase()) {
            case "driving-car", "voiture", "car" -> "driving-car";
            case "cycling-regular", "velo", "bike" -> "cycling-regular";
            case "foot-walking", "marche", "walking" -> "foot-walking";
            case "public-transport", "transport-public", "transit" -> "public-transport";
            default -> null;
        };
    }
    
    /**
     * Calcule l'itinéraire entre deux points en voiture (méthode de compatibilité)
     */
    public RouteResponse calculerItineraireVoiture(Double lat1, Double lon1, Double lat2, Double lon2) {
        return getRouteInfo(lat1, lon1, lat2, lon2, "driving-car");
    }
    
    /**
     * Calcule l'itinéraire en transport public (méthode de compatibilité)
     */
    public RouteResponse calculerItineraireTransportPublic(Double lat1, Double lon1, Double lat2, Double lon2) {
        return getRouteInfo(lat1, lon1, lat2, lon2, "public-transport");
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

