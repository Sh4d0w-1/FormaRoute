package com.formaroute.controller;

import com.formaroute.dto.FormationDTO;
import com.formaroute.service.FormationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class FormationController {

    private final FormationService formationService;

    @GetMapping("/formations")
    public ResponseEntity<List<FormationDTO>> rechercherFormations(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String domaine,
            @RequestParam(required = false) String niveau) {

        if (keyword == null || keyword.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        List<FormationDTO> formations = formationService.rechercherFormations(keyword);

        // Filtre domaine (optionnel)
        if (domaine != null && !domaine.trim().isEmpty()) {
            String d = domaine.trim().toLowerCase();
            formations = formations.stream()
                    .filter(f -> f.getDomaine() != null &&
                            f.getDomaine().toLowerCase().contains(d))
                    .toList();
        }

        // Filtre niveau (optionnel)
        if (niveau != null && !niveau.trim().isEmpty()) {
            String n = niveau.trim().toLowerCase();
            formations = formations.stream()
                    .filter(f -> f.getNiveau() != null &&
                            f.getNiveau().toLowerCase().contains(n))
                    .toList();
        }

        return ResponseEntity.ok(formations);
    }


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
