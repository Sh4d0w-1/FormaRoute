package com.formaroute.repository;

import com.formaroute.model.AideMobilite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AideMobiliteRepository extends JpaRepository<AideMobilite, Long> {
    
    /**
     * Trouve toutes les aides actives pour une région donnée
     */
    List<AideMobilite> findByRegionAndActifTrueOrderByOrdreAffichageAsc(String region);
    
    /**
     * Trouve toutes les aides actives
     */
    List<AideMobilite> findByActifTrueOrderByOrdreAffichageAsc();
    
    /**
     * Trouve les aides par type
     */
    List<AideMobilite> findByTypeAndActifTrueOrderByOrdreAffichageAsc(String type);
}

