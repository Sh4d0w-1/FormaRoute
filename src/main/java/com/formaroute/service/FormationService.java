package com.formaroute.service;

import com.formaroute.dto.FormationDTO;
import com.formaroute.dto.ItineraireDTO;
import com.formaroute.model.Formation;
import com.formaroute.repository.CentreFormationRepository;
import com.formaroute.repository.FormationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FormationService {
    
    private final FormationRepository formationRepository;
    private final CentreFormationRepository centreRepository;
    private final ItineraireService itineraireService;
    private final AideMobiliteService aideMobiliteService;
    
    public List<FormationDTO> rechercherFormations(String keyword) {
        List<Formation> formations = formationRepository.searchByKeyword(keyword);
        return formations.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public List<FormationDTO> trouverFormationsProches(Double latitude, Double longitude, String keyword, Double radiusKm) {
        // Rechercher les formations par mot-clé
        List<Formation> formations = formationRepository.searchByKeyword(keyword);
        
        // Filtrer par distance et calculer les itinéraires
        return formations.stream()
                .filter(f -> {
                    double distance = itineraireService.calculerDistance(
                        latitude, longitude,
                        f.getCentre().getLatitude(), f.getCentre().getLongitude()
                    );
                    return distance <= (radiusKm != null ? radiusKm : 50.0); // 50km par défaut
                })
                .map(f -> {
                    FormationDTO dto = convertToDTO(f);
                    ItineraireDTO itineraire = itineraireService.calculerItineraire(
                        latitude, longitude,
                        f.getCentre().getLatitude(), f.getCentre().getLongitude()
                    );
                    dto.setDistance(itineraire.getDistance());
                    dto.setTempsTrajetVoiture(itineraire.getTempsTrajetVoiture());
                    dto.setTransportPublic(itineraire.getTransportPublicDisponible());
                    return dto;
                })
                .sorted((f1, f2) -> Double.compare(f1.getDistance(), f2.getDistance()))
                .collect(Collectors.toList());
    }
    
    public List<FormationDTO> trouverAlternatives(Long formationId, Double latitude, Double longitude) {
        Formation formationOriginale = formationRepository.findById(formationId)
                .orElseThrow(() -> new RuntimeException("Formation non trouvée"));
        
        // Trouver des alternatives :
        // 1. Même formation dans d'autres centres
        // 2. Formations équivalentes (même domaine, même niveau)
        // 3. Formations hybrides avec plus de distanciel
        
        List<Formation> alternatives = formationRepository.findByIntituleContainingIgnoreCase(
                formationOriginale.getIntitule()
        );
        
        // Ajouter des formations équivalentes (même domaine et niveau)
        List<Formation> equivalentes = formationRepository.findByDomaine(formationOriginale.getDomaine())
                .stream()
                .filter(f -> f.getNiveau().equals(formationOriginale.getNiveau()))
                .filter(f -> !f.getId().equals(formationId))
                .collect(Collectors.toList());
        alternatives.addAll(equivalentes);
        
        // Filtrer les hybrides avec plus de distanciel
        List<Formation> hybrides = formationRepository.findByModalite("Hybride")
                .stream()
                .filter(f -> f.getDomaine().equals(formationOriginale.getDomaine()))
                .filter(f -> f.getPourcentageDistanciel() != null && 
                            f.getPourcentageDistanciel() > (formationOriginale.getPourcentageDistanciel() != null ? 
                                formationOriginale.getPourcentageDistanciel() : 0))
                .collect(Collectors.toList());
        alternatives.addAll(hybrides);
        
        return alternatives.stream()
                .distinct()
                .map(f -> {
                    FormationDTO dto = convertToDTO(f);
                    if (latitude != null && longitude != null) {
                        ItineraireDTO itineraire = itineraireService.calculerItineraire(
                            latitude, longitude,
                            f.getCentre().getLatitude(), f.getCentre().getLongitude()
                        );
                        dto.setDistance(itineraire.getDistance());
                        dto.setTempsTrajetVoiture(itineraire.getTempsTrajetVoiture());
                        dto.setTransportPublic(itineraire.getTransportPublicDisponible());
                    }
                    return dto;
                })
                .sorted((f1, f2) -> {
                    if (f1.getDistance() != null && f2.getDistance() != null) {
                        return Double.compare(f1.getDistance(), f2.getDistance());
                    }
                    return 0;
                })
                .limit(10)
                .collect(Collectors.toList());
    }
    
    private FormationDTO convertToDTO(Formation formation) {
        FormationDTO dto = new FormationDTO();
        dto.setId(formation.getId());
        dto.setIntitule(formation.getIntitule());
        dto.setDomaine(formation.getDomaine());
        dto.setNiveau(formation.getNiveau());
        dto.setCentreNom(formation.getCentre().getNom());
        dto.setCentreVille(formation.getCentre().getVille());
        dto.setCentreLatitude(formation.getCentre().getLatitude());
        dto.setCentreLongitude(formation.getCentre().getLongitude());
        dto.setCentreAdresse(formation.getCentre().getAdresse());
        dto.setModalite(formation.getModalite());
        dto.setPourcentageDistanciel(formation.getPourcentageDistanciel());
        dto.setDescription(formation.getDescription());
        dto.setDuree(formation.getDuree());
        
        // Ajouter les aides à la mobilité pour la Normandie
        dto.setAidesMobilite(aideMobiliteService.getAidesPourNormandie());
        
        return dto;
    }
}

