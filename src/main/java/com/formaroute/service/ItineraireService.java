package com.formaroute.service;

import com.formaroute.dto.ItineraireDTO;
import org.springframework.stereotype.Service;

@Service
public class ItineraireService {
    
    /**
     * Calcule la distance et le temps de trajet entre deux points GPS
     * TODO: Intégrer un service réel (OSRM, OpenRouteService, etc.)
     */
    public ItineraireDTO calculerItineraire(Double lat1, Double lon1, Double lat2, Double lon2) {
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
    private double calculerDistance(Double lat1, Double lon1, Double lat2, Double lon2) {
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

