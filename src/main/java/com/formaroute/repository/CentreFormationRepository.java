package com.formaroute.repository;

import com.formaroute.model.CentreFormation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CentreFormationRepository extends JpaRepository<CentreFormation, Long> {
    
    @Query(value = "SELECT *, " +
           "(6371 * acos(cos(radians(:lat)) * cos(radians(latitude)) * " +
           "cos(radians(longitude) - radians(:lon)) + " +
           "sin(radians(:lat)) * sin(radians(latitude)))) AS distance " +
           "FROM centres_formation " +
           "HAVING distance < :radius " +
           "ORDER BY distance", 
           nativeQuery = true)
    List<CentreFormation> findCentresNearby(@Param("lat") Double latitude, 
                                           @Param("lon") Double longitude, 
                                           @Param("radius") Double radiusKm);
}

