package com.formaroute.repository;

import com.formaroute.model.CentreFormation;
import com.formaroute.model.Formation;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@ActiveProfiles("test")
class FormationRepositoryTest {
    
    @Autowired
    private TestEntityManager entityManager;
    
    @Autowired
    private FormationRepository formationRepository;
    
    private CentreFormation centre1;
    private CentreFormation centre2;
    private Formation formation1;
    private Formation formation2;
    
    @BeforeEach
    void setUp() {
        // Créer des centres de formation
        centre1 = new CentreFormation();
        centre1.setNom("CFA de Caen");
        centre1.setVille("Caen");
        centre1.setLatitude(49.1828);
        centre1.setLongitude(-0.3707);
        centre1.setAdresse("Avenue de la Côte de Nacre, 14000 Caen");
        entityManager.persist(centre1);
        
        centre2 = new CentreFormation();
        centre2.setNom("CFA de Flers");
        centre2.setVille("Flers");
        centre2.setLatitude(48.7478);
        centre2.setLongitude(-0.5698);
        centre2.setAdresse("Rue de la Gare, 61100 Flers");
        entityManager.persist(centre2);
        
        // Créer des formations
        formation1 = new Formation();
        formation1.setIntitule("CAP Cuisine");
        formation1.setDomaine("Restaurant - Hôtellerie");
        formation1.setNiveau("CAP");
        formation1.setCentre(centre1);
        formation1.setModalite("Présentiel");
        formation1.setPourcentageDistanciel(0);
        formation1.setDescription("Formation en cuisine traditionnelle");
        formation1.setDuree("2 ans");
        entityManager.persist(formation1);
        
        formation2 = new Formation();
        formation2.setIntitule("CAP Mécanique Auto");
        formation2.setDomaine("Mécanique");
        formation2.setNiveau("CAP");
        formation2.setCentre(centre2);
        formation2.setModalite("Présentiel");
        formation2.setPourcentageDistanciel(0);
        formation2.setDescription("Formation en mécanique automobile");
        formation2.setDuree("2 ans");
        entityManager.persist(formation2);
        
        entityManager.flush();
    }
    
    @Test
    void testFindByIntituleContainingIgnoreCase() {
        // Act
        List<Formation> result = formationRepository.findByIntituleContainingIgnoreCase("cuisine");
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("CAP Cuisine", result.get(0).getIntitule());
    }
    
    @Test
    void testFindByDomaineContainingIgnoreCase() {
        // Act
        List<Formation> result = formationRepository.findByDomaineContainingIgnoreCase("mécanique");
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Mécanique", result.get(0).getDomaine());
    }
    
    @Test
    void testSearchByKeyword() {
        // Act
        List<Formation> result = formationRepository.searchByKeyword("cuisine");
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.get(0).getIntitule().toLowerCase().contains("cuisine"));
    }
    
    @Test
    void testSearchByKeyword_Domaine() {
        // Act
        List<Formation> result = formationRepository.searchByKeyword("mécanique");
        
        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Mécanique", result.get(0).getDomaine());
    }
    
    @Test
    void testFindByNiveau() {
        // Act
        List<Formation> result = formationRepository.findByNiveau("CAP");
        
        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(f -> f.getNiveau().equals("CAP")));
    }
    
    @Test
    void testFindByModalite() {
        // Act
        List<Formation> result = formationRepository.findByModalite("Présentiel");
        
        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(f -> f.getModalite().equals("Présentiel")));
    }
    
    @Test
    void testFindAll() {
        // Act
        List<Formation> result = formationRepository.findAll();
        
        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
    }
}

