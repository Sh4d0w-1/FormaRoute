package com.formaroute.controller;

import com.formaroute.service.GeocodingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class GeocodingController {
    
    private final GeocodingService geocodingService;
    
    /**
     * GET /api/geocode
     * Convertit une adresse en coordonnées GPS
     */
    @GetMapping("/geocode")
    public ResponseEntity<Map<String, Object>> geocodeAddress(
            @RequestParam String address) {
        
        if (address == null || address.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        
        GeocodingService.Coordinates coordinates = geocodingService.geocoderAdresse(address);
        
        if (coordinates == null) {
            return ResponseEntity.notFound().build();
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("latitude", coordinates.getLatitude());
        response.put("longitude", coordinates.getLongitude());
        response.put("address", address);
        
        return ResponseEntity.ok(response);
    }
    
    /**
     * GET /api/reverse-geocode
     * Convertit des coordonnées GPS en adresse
     */
    @GetMapping("/reverse-geocode")
    public ResponseEntity<Map<String, Object>> reverseGeocode(
            @RequestParam Double latitude,
            @RequestParam Double longitude) {
        
        String address = geocodingService.reverseGeocode(latitude, longitude);
        
        if (address == null || address.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        
        Map<String, Object> response = new HashMap<>();
        response.put("address", address);
        response.put("latitude", latitude);
        response.put("longitude", longitude);
        
        return ResponseEntity.ok(response);
    }
}

