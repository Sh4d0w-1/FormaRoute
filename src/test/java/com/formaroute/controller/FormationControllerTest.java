package com.formaroute.controller;

import com.formaroute.dto.FormationDTO;
import com.formaroute.service.FormationService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FormationController.class)
class FormationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FormationService formationService;

    @Test
    void rechercherFormations_avecKeyword_retourne200EtListe() throws Exception {
        FormationDTO dto = new FormationDTO();
        dto.setId(1L);
        dto.setIntitule("CAP Cuisine");

        when(formationService.rechercherFormations("cuisine"))
                .thenReturn(List.of(dto));

        mockMvc.perform(get("/api/formations")
                        .param("keyword", "cuisine")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].intitule", is("CAP Cuisine")));
    }

    @Test
    void rechercherFormations_sansKeyword_retourne400() throws Exception {
        mockMvc.perform(get("/api/formations"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void formationsProches_paramsValides_retourne200() throws Exception {
        when(formationService.trouverFormationsProches(
                anyDouble(), anyDouble(), anyString(), anyDouble()))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/formations/proches")
                        .param("latitude", "49.18")
                        .param("longitude", "-0.37")
                        .param("radius", "50")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void alternatives_avecFormationId_retourne200() throws Exception {
        when(formationService.trouverAlternatives(
                anyLong(), Mockito.any(), Mockito.any()))
                .thenReturn(Collections.emptyList());

        mockMvc.perform(get("/api/alternatives")
                        .param("formationId", "10")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }
}
