package com.formaroute.repository;

import com.formaroute.model.Formation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FormationRepository extends JpaRepository<Formation, Long> {
    
    List<Formation> findByIntituleContainingIgnoreCase(String intitule);
    
    List<Formation> findByDomaineContainingIgnoreCase(String domaine);
    
    List<Formation> findByDomaine(String domaine);
    
    @Query("SELECT f FROM Formation f WHERE " +
           "LOWER(f.intitule) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(f.domaine) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(f.niveau) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Formation> searchByKeyword(@Param("keyword") String keyword);
    
    List<Formation> findByNiveau(String niveau);
    
    List<Formation> findByModalite(String modalite);
}

