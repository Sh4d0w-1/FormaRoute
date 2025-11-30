package com.formaroute.service;

import com.formaroute.dto.FormationDTO;

import java.util.List;

public interface FormationService {

    List<FormationDTO> rechercherFormations(String keyword);

    List<FormationDTO> trouverFormationsProches(Double latitude,
                                                Double longitude,
                                                String keyword,
                                                Double radiusKm);

    List<FormationDTO> trouverAlternatives(Long formationId,
                                           Double latitude,
                                           Double longitude);
}
