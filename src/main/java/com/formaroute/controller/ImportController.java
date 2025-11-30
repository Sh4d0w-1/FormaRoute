package com.formaroute.controller;

import com.formaroute.service.OpenDataImportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class ImportController {
    
    private final OpenDataImportService openDataImportService;
    
    /**
     * POST /api/admin/import
     * Déclenche l'import des données depuis l'Open Data (API)
     */
    @PostMapping("/import")
    public ResponseEntity<Map<String, Object>> importerDonnees() {
        OpenDataImportService.ImportResult result = openDataImportService.importerDonnees();
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", result.getFormationsCrees() > 0 || result.getCentresCrees() > 0);
        response.put("centresCrees", result.getCentresCrees());
        response.put("formationsCrees", result.getFormationsCrees());
        response.put("message", result.getMessage());
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * POST /api/admin/import/file
     * Déclenche l'import des données depuis un fichier local (JSON ou GeoJSON)
     * 
     * @param cheminFichier Chemin vers le fichier (relatif au répertoire du projet ou absolu)
     */
    @PostMapping("/import/file")
    public ResponseEntity<Map<String, Object>> importerDepuisFichier(@RequestParam String cheminFichier) {
        try {
            OpenDataImportService.ImportResult result = openDataImportService.importerDepuisFichierLocal(cheminFichier);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", result.getFormationsCrees() > 0 || result.getCentresCrees() > 0);
            response.put("centresCrees", result.getCentresCrees());
            response.put("formationsCrees", result.getFormationsCrees());
            response.put("message", result.getMessage());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("success", false);
            errorResponse.put("centresCrees", 0);
            errorResponse.put("formationsCrees", 0);
            errorResponse.put("message", "Erreur lors de l'import: " + e.getMessage());
            errorResponse.put("error", e.getClass().getSimpleName());
            errorResponse.put("details", e.getMessage());
            
            // Log l'erreur complète pour le débogage
            e.printStackTrace();
            
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
    
    /**
     * GET /api/admin/import/status
     * Vérifie le statut de l'import
     */
    @GetMapping("/import/status")
    public ResponseEntity<Map<String, Object>> getImportStatus() {
        Map<String, Object> response = new HashMap<>();
        response.put("enabled", true); // Vérifier depuis la config
        response.put("message", "Service d'import disponible");
        return ResponseEntity.ok(response);
    }
}

