package com.formaroute.service;

import com.formaroute.dto.FormationDTO;
import com.formaroute.dto.ItineraireDTO;
import com.formaroute.model.CentreFormation;
import com.formaroute.model.Formation;
import com.formaroute.repository.CentreFormationRepository;
import com.formaroute.repository.FormationRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FormationServiceImplTest {

    @Mock
    FormationRepository formationRepository;

    @Mock
    CentreFormationRepository centreRepository;

    @Mock
    ItineraireService itineraireService;

    @Mock
    AideMobiliteService aideMobiliteService;

    @InjectMocks
    FormationServiceImpl formationService;

    private Formation formation;
    private CentreFormation centre;

    @BeforeEach
    void setUp() {
        centre = new CentreFormation();
        centre.setId(1L);
        centre.setNom("CFA Test");
        centre.setVille("Caen");
        centre.setLatitude(49.18);
        centre.setLongitude(-0.37);

        formation = new Formation();
        formation.setId(10L);
        formation.setIntitule("CAP Cuisine");
        formation.setDomaine("Restauration");
        formation.setNiveau("CAP");
        formation.setCentre(centre);
        formation.setModalite("Présentiel");
        formation.setPourcentageDistanciel(0);
    }

    @Test
    void rechercherFormations_retourneListeDTO() {
        // GIVEN
        when(formationRepository.searchByKeyword("cuisine"))
                .thenReturn(List.of(formation));
        when(aideMobiliteService.getAidesPourNormandie())
                .thenReturn(Collections.emptyList());

        // WHEN
        List<FormationDTO> result = formationService.rechercherFormations("cuisine");

        // THEN
        assertThat(result).hasSize(1);
        FormationDTO dto = result.get(0);
        assertThat(dto.getId()).isEqualTo(10L);
        assertThat(dto.getIntitule()).isEqualTo("CAP Cuisine");
        assertThat(dto.getCentreNom()).isEqualTo("CFA Test");
    }

    @Test
    void trouverFormationsProches_filtreParRayonEtAjouteDistance() {
        // GIVEN
        when(formationRepository.searchByKeyword(""))
                .thenReturn(List.of(formation));

        when(itineraireService.calculerDistance(
                anyDouble(), anyDouble(), anyDouble(), anyDouble()))
                .thenReturn(30.0); // 30 km

        ItineraireDTO itin = new ItineraireDTO();
        itin.setDistance(30.0);
        itin.setTempsTrajetVoiture(40);
        itin.setTransportPublicDisponible(false);

        when(itineraireService.calculerItineraire(
                anyDouble(), anyDouble(), anyDouble(), anyDouble()))
                .thenReturn(itin);

        when(aideMobiliteService.getAidesPourNormandie())
                .thenReturn(Collections.emptyList());

        // WHEN
        List<FormationDTO> result = formationService.trouverFormationsProches(
                49.0, -0.37, "", 50.0);

        // THEN
        assertThat(result).hasSize(1);
        FormationDTO dto = result.get(0);
        assertThat(dto.getDistance()).isEqualTo(30.0);
        assertThat(dto.getTempsTrajetVoiture()).isEqualTo(40);
        assertThat(dto.getTransportPublic()).isFalse();
    }
}
