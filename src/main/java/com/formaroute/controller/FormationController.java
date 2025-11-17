package com.formaroute.controller;

import com.formaroute.dto.FormationDTO;
import com.formaroute.service.FormationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // Pour permettre les requêtes depuis le frontend
@RequiredArgsConstructor
public class FormationController {
    
    private final FormationService formationService;
    
    /**
     * GET /api/formations
     * Recherche des formations par mot-clé
     */
    @GetMapping("/formations")
    public ResponseEntity<List<FormationDTO>> rechercherFormations(
            @RequestParam(required = false) String keyword) {
        
        if (keyword == null || keyword.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        
        List<FormationDTO> formations = formationService.rechercherFormations(keyword);
        return ResponseEntity.ok(formations);
    }
    
    /**
     * GET /api/formations/proches
     * Trouve les formations proches d'une localisation
     */
    @GetMapping("/formations/proches")
    public ResponseEntity<List<FormationDTO>> trouverFormationsProches(
            @RequestParam Double latitude,
            @RequestParam Double longitude,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false, defaultValue = "50") Double radius) {
        
        List<FormationDTO> formations = formationService.trouverFormationsProches(
            latitude, longitude, keyword != null ? keyword : "", radius
        );
        return ResponseEntity.ok(formations);
    }
    
    /**
     * GET /api/alternatives
     * Trouve des alternatives pour une formation donnée
     */
    @GetMapping("/alternatives")
    public ResponseEntity<List<FormationDTO>> trouverAlternatives(
            @RequestParam Long formationId,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude) {
        
        List<FormationDTO> alternatives = formationService.trouverAlternatives(
            formationId, latitude, longitude
        );
        return ResponseEntity.ok(alternatives);
    }
}

