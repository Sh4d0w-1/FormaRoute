package com.formaroute.service;

import com.formaroute.exception.AdresseNonTrouveeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GeocodingServiceTest {
    
    @Mock
    private RestTemplate restTemplate;
    
    @InjectMocks
    private GeocodingService geocodingService;
    
    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(geocodingService, "baseUrl", "https://nominatim.openstreetmap.org");
        ReflectionTestUtils.setField(geocodingService, "timeout", 3000);
        ReflectionTestUtils.setField(geocodingService, "rateLimitDelay", 1000L);
    }
    
    @Test
    void testGeocoderAdresse_Success() {
        // Arrange
        String adresse = "Caen, Normandie, France";
        GeocodingService.NominatimResponse[] responses = new GeocodingService.NominatimResponse[1];
        GeocodingService.NominatimResponse response = new GeocodingService.NominatimResponse();
        response.setLat("49.1828");
        response.setLon("-0.3707");
        responses[0] = response;
        
        when(restTemplate.getForObject(anyString(), eq(GeocodingService.NominatimResponse[].class)))
                .thenReturn(responses);
        
        // Act
        GeocodingService.Coordinates result = geocodingService.geocoderAdresse(adresse);
        
        // Assert
        assertNotNull(result);
        assertEquals(49.1828, result.getLatitude(), 0.0001);
        assertEquals(-0.3707, result.getLongitude(), 0.0001);
    }
    
    @Test
    void testGeocoderAdresse_AdresseNonTrouvee() {
        // Arrange
        String adresse = "AdresseInexistante12345";
        when(restTemplate.getForObject(anyString(), eq(GeocodingService.NominatimResponse[].class)))
                .thenReturn(new GeocodingService.NominatimResponse[0]); // Tableau vide
        
        // Act & Assert
        assertThrows(AdresseNonTrouveeException.class, () -> {
            geocodingService.geocoderAdresse(adresse);
        });
    }
    
    @Test
    void testGeocoderAdresse_AdresseVide() {
        // Act & Assert
        assertThrows(AdresseNonTrouveeException.class, () -> {
            geocodingService.geocoderAdresse("");
        });
        
        assertThrows(AdresseNonTrouveeException.class, () -> {
            geocodingService.geocoderAdresse(null);
        });
    }
    
    @Test
    void testGeocoderAdresseOptional_Success() {
        // Arrange
        String adresse = "Caen, Normandie, France";
        GeocodingService.NominatimResponse[] responses = new GeocodingService.NominatimResponse[1];
        GeocodingService.NominatimResponse response = new GeocodingService.NominatimResponse();
        response.setLat("49.1828");
        response.setLon("-0.3707");
        responses[0] = response;
        
        when(restTemplate.getForObject(anyString(), eq(GeocodingService.NominatimResponse[].class)))
                .thenReturn(responses);
        
        // Act
        var result = geocodingService.geocoderAdresseOptional(adresse);
        
        // Assert
        assertTrue(result.isPresent());
        assertEquals(49.1828, result.get().getLatitude(), 0.0001);
    }
    
    @Test
    void testGeocoderAdresseOptional_AdresseNonTrouvee() {
        // Arrange
        String adresse = "AdresseInexistante12345";
        when(restTemplate.getForObject(anyString(), eq(GeocodingService.NominatimResponse[].class)))
                .thenReturn(new GeocodingService.NominatimResponse[0]);
        
        // Act
        var result = geocodingService.geocoderAdresseOptional(adresse);
        
        // Assert
        assertTrue(result.isEmpty());
    }
    
    @Test
    void testReverseGeocode_Success() {
        // Arrange
        Double latitude = 49.1828;
        Double longitude = -0.3707;
        
        GeocodingService.ReverseGeocodeResponse response = new GeocodingService.ReverseGeocodeResponse();
        GeocodingService.ReverseGeocodeResponse.Address address = new GeocodingService.ReverseGeocodeResponse.Address();
        address.setRoad("Avenue de la Côte de Nacre");
        address.setPostcode("14000");
        address.setCity("Caen");
        address.setCountry("France");
        response.setAddress(address);
        
        when(restTemplate.getForObject(anyString(), eq(GeocodingService.ReverseGeocodeResponse.class)))
                .thenReturn(response);
        
        // Act
        String result = geocodingService.reverseGeocode(latitude, longitude);
        
        // Assert
        assertNotNull(result);
        assertTrue(result.contains("Caen"));
    }
    
    @Test
    void testReverseGeocode_CoordonneesInvalides() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            geocodingService.reverseGeocode(null, -0.3707);
        });
        
        assertThrows(IllegalArgumentException.class, () -> {
            geocodingService.reverseGeocode(49.1828, null);
        });
    }
}

