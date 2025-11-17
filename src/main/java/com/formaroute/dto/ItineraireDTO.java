package com.formaroute.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItineraireDTO {
    private Double distance; // en km
    private Integer tempsTrajetVoiture; // en minutes
    private Integer tempsTrajetBus; // en minutes (null si indisponible)
    private Integer tempsTrajetTrain; // en minutes (null si indisponible)
    private Boolean transportPublicDisponible;
}

