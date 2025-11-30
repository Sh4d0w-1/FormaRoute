package com.formaroute.dto;

import com.formaroute.model.AideMobilite;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO principal représentant une formation et son accessibilité.
 * Contient :
 *  - les informations de la formation
 *  - les informations du centre de formation
 *  - les données de mobilité (itinéraire, transport public)
 *  - les aides disponibles
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FormationDTO {

    // --- Informations sur la formation ---
    private Long id;
    private String intitule;
    private String domaine;
    private String niveau;
    private String description;
    private String modalite;              // Présentiel / Distanciel / Hybride
    private Integer pourcentageDistanciel;
    private String duree;

    // --- Centre de formation ---
    private String centreNom;
    private String centreVille;
    private String centreAdresse;
    private Double centreLatitude;
    private Double centreLongitude;

    // --- Mobilité ---
    private Double distance;              // km
    private Integer tempsTrajetVoiture;   // minutes
    private Boolean transportPublic;      // disponibilité transport public

    // --- Aides à la mobilité ---
    private List<AideMobilite> aidesMobilite;
}
