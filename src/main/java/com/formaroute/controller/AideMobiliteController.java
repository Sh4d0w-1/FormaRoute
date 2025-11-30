package com.formaroute.controller;

import com.formaroute.model.AideMobilite;
import com.formaroute.service.AideMobiliteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class AideMobiliteController {
    
    private final AideMobiliteService aideMobiliteService;
    
    /**
     * GET /api/aides-mobilite
     * Récupère toutes les aides à la mobilité actives pour la Normandie
     */
    @GetMapping("/aides-mobilite")
    public ResponseEntity<List<AideMobilite>> getAidesMobilite(
            @RequestParam(required = false) String region,
            @RequestParam(required = false) String type) {
        
        List<AideMobilite> aides;
        
        if (type != null && !type.trim().isEmpty()) {
            aides = aideMobiliteService.getAidesParType(type);
        } else if (region != null && !region.trim().isEmpty()) {
            // Pour l'instant, on retourne les aides pour la Normandie
            aides = aideMobiliteService.getAidesPourNormandie();
        } else {
            // Par défaut, retourner les aides pour la Normandie
            aides = aideMobiliteService.getAidesPourNormandie();
        }
        
        return ResponseEntity.ok(aides);
    }
}

