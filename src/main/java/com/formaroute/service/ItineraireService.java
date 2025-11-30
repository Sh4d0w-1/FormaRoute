package com.formaroute.service;

import com.formaroute.dto.ItineraireDTO;
import com.formaroute.dto.RouteInfoDTO;
import com.formaroute.exception.ItineraireException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ItineraireService {
    
    private final OpenRouteService openRouteService;
    
    /**
     * Calcule les informations d'itinéraire entre deux points GPS avec un mode de transport spécifique
     * 
     * @param latDepart Latitude du point de départ
     * @param lonDepart Longitude du point de départ
     * @param latArrivee Latitude du point d'arrivée
     * @param lonArrivee Longitude du point d'arrivée
     * @param mode Mode de transport : driving-car, cycling-regular, foot-walking, public-transport
     * @return RouteInfoDTO avec distance, durée, mode et géométrie
     * @throws ItineraireException en cas d'erreur
     */
    public RouteInfoDTO getRouteInfo(Double latDepart, Double lonDepart, Double latArrivee, Double lonArrivee, String mode) {
        try {
            OpenRouteService.RouteResponse routeResponse = openRouteService.getRouteInfo(
                    latDepart, lonDepart, latArrivee, lonArrivee, mode);
            
            if (routeResponse != null && routeResponse.getRoutes() != null && !routeResponse.getRoutes().isEmpty()) {
                OpenRouteService.RouteResponse.RouteData route = routeResponse.getRoutes().get(0);
                OpenRouteService.RouteResponse.RouteSummary summary = route.getSummary();
                
                if (summary != null) {
                    double distance = summary.getDistance() / 1000.0; // Convertir mètres en km
                    int duration = (int) Math.round(summary.getDuration() / 60.0); // Convertir secondes en minutes
                    
                    return new RouteInfoDTO(
                            distance,
                            duration,
                            mode,
                            route.getGeometry() != null ? route.getGeometry().getCoordinates() : null
                    );
                }
            }
            
            // Si OpenRouteService retourne null (non configuré), utiliser le fallback
            log.warn("OpenRouteService non disponible, utilisation du calcul approximatif");
            return calculerItineraireApproximatif(latDepart, lonDepart, latArrivee, lonArrivee, mode);
            
        } catch (ItineraireException e) {
            // Si erreur explicite (timeout, 4xx, 5xx), la propager
            throw e;
        } catch (Exception e) {
            // En cas d'erreur inattendue, utiliser le fallback
            log.warn("Erreur lors du calcul d'itinéraire, utilisation du fallback: {}", e.getMessage());
            return calculerItineraireApproximatif(latDepart, lonDepart, latArrivee, lonArrivee, mode);
        }
    }
    
    /**
     * Calcule la distance et le temps de trajet entre deux points GPS
     * Utilise OpenRouteService si configuré, sinon utilise le calcul approximatif
     * @deprecated Utiliser getRouteInfo() à la place
     */
    @Deprecated
    public ItineraireDTO calculerItineraire(Double lat1, Double lon1, Double lat2, Double lon2) {
        // Essayer d'utiliser OpenRouteService si disponible
        if (openRouteService != null) {
            OpenRouteService.RouteResponse routeResponse = openRouteService.calculerItineraireVoiture(lat1, lon1, lat2, lon2);
            
            if (routeResponse != null && routeResponse.getRoutes() != null && !routeResponse.getRoutes().isEmpty()) {
                OpenRouteService.RouteResponse.RouteData route = routeResponse.getRoutes().get(0);
                OpenRouteService.RouteResponse.RouteSummary summary = route.getSummary();
                
                if (summary != null) {
                    double distance = summary.getDistance() / 1000.0; // Convertir mètres en km
                    int tempsVoiture = (int) Math.round(summary.getDuration() / 60.0); // Convertir secondes en minutes
                    
                    // Essayer de calculer le transport public
                    boolean transportPublic = false;
                    Integer tempsBus = null;
                    Integer tempsTrain = null;
                    
                    OpenRouteService.RouteResponse transportResponse = openRouteService.calculerItineraireTransportPublic(lat1, lon1, lat2, lon2);
                    if (transportResponse != null && transportResponse.getRoutes() != null && !transportResponse.getRoutes().isEmpty()) {
                        transportPublic = true;
                        OpenRouteService.RouteResponse.RouteSummary transportSummary = transportResponse.getRoutes().get(0).getSummary();
                        if (transportSummary != null) {
                            tempsBus = (int) Math.round(transportSummary.getDuration() / 60.0);
                        }
                    }
                    
                    return new ItineraireDTO(distance, tempsVoiture, tempsBus, tempsTrain, transportPublic);
                }
            }
        }
        
        // Fallback : calcul approximatif si OpenRouteService n'est pas disponible
        return calculerItineraireApproximatif(lat1, lon1, lat2, lon2);
    }
    
    /**
     * Calcule approximativement l'itinéraire (méthode de fallback)
     */
    private RouteInfoDTO calculerItineraireApproximatif(Double lat1, Double lon1, Double lat2, Double lon2, String mode) {
        double distance = calculerDistance(lat1, lon1, lat2, lon2);
        
        // Temps approximatif selon le mode
        int duration;
        switch (mode != null ? mode.toLowerCase() : "driving-car") {
            case "cycling-regular", "velo", "bike":
                duration = (int) Math.round((distance / 15.0) * 60); // 15 km/h moyen
                break;
            case "foot-walking", "marche", "walking":
                duration = (int) Math.round((distance / 5.0) * 60); // 5 km/h moyen
                break;
            case "public-transport", "transport-public":
                duration = (int) Math.round((distance / 30.0) * 60); // 30 km/h moyen
                break;
            default: // driving-car
                duration = (int) Math.round((distance / 60.0) * 60); // 60 km/h moyen
        }
        
        return new RouteInfoDTO(distance, duration, mode, null);
    }
    
    /**
     * Calcule approximativement l'itinéraire (méthode de fallback - ancienne version)
     * @deprecated Utiliser calculerItineraireApproximatif avec mode
     */
    @Deprecated
    private ItineraireDTO calculerItineraireApproximatif(Double lat1, Double lon1, Double lat2, Double lon2) {
        // Calcul de distance approximative (formule de Haversine)
        double distance = calculerDistance(lat1, lon1, lat2, lon2);
        
        // Temps approximatif (vitesse moyenne 60 km/h en voiture)
        int tempsVoiture = (int) Math.round((distance / 60.0) * 60);
        
        // Pour le MVP, transport public pas encore implémenté
        boolean transportPublic = false;
        Integer tempsBus = null;
        Integer tempsTrain = null;
        
        // Simulation simple : si distance < 20km, transport public possible
        if (distance < 20) {
            transportPublic = true;
            tempsBus = (int) Math.round(tempsVoiture * 1.5); // Bus ~1.5x plus lent
        }
        
        return new ItineraireDTO(distance, tempsVoiture, tempsBus, tempsTrain, transportPublic);
    }
    
    /**
     * Calcule la distance en km entre deux points GPS (formule de Haversine)
     */
    public double calculerDistance(Double lat1, Double lon1, Double lat2, Double lon2) {
        final int R = 6371; // Rayon de la Terre en km
        
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        
        return R * c;
    }
}

