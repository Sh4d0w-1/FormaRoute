package com.formaroute.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO pour les informations d'itinéraire retournées par OpenRouteService
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RouteInfoDTO {
    private Double distance; // en km
    private Integer duration; // en minutes
    private String mode; // driving-car, cycling-regular, foot-walking, etc.
    private List<List<Double>> geometry; // Coordonnées de la route (optionnel)
}

