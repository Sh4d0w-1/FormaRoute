package com.formaroute.service;

import com.formaroute.model.AideMobilite;
import com.formaroute.repository.AideMobiliteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AideMobiliteService {
    
    private final AideMobiliteRepository aideMobiliteRepository;
    
    /**
     * Récupère toutes les aides à la mobilité actives pour la Normandie
     */
    public List<AideMobilite> getAidesPourNormandie() {
        return aideMobiliteRepository.findByRegionAndActifTrueOrderByOrdreAffichageAsc("Normandie");
    }
    
    /**
     * Récupère toutes les aides à la mobilité actives
     */
    public List<AideMobilite> getAllAidesActives() {
        return aideMobiliteRepository.findByActifTrueOrderByOrdreAffichageAsc();
    }
    
    /**
     * Récupère les aides par type
     */
    public List<AideMobilite> getAidesParType(String type) {
        return aideMobiliteRepository.findByTypeAndActifTrueOrderByOrdreAffichageAsc(type);
    }
}

