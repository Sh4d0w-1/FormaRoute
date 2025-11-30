package com.formaroute.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FormationDTO {
    private Long id;
    private String intitule;
    private String domaine;
    private String niveau;
    private String centreNom;
    private String centreVille;
    private Double centreLatitude;
    private Double centreLongitude;
    private String centreAdresse;
    private String modalite;
    private Integer pourcentageDistanciel;
    private String description;
    private String duree;
    private Double distance; // en km
    private Integer tempsTrajetVoiture; // en minutes
    private Boolean transportPublic;
    private java.util.List<com.formaroute.model.AideMobilite> aidesMobilite; // Aides à la mobilité disponibles
}

