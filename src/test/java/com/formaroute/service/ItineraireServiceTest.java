package com.formaroute.service;

import com.formaroute.dto.RouteInfoDTO;
import com.formaroute.exception.ItineraireException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItineraireServiceTest {
    
    @Mock
    private OpenRouteService openRouteService;
    
    @InjectMocks
    private ItineraireService itineraireService;
    
    private Double lat1 = 49.1828; // Caen
    private Double lon1 = -0.3707;
    private Double lat2 = 48.7478; // Flers
    private Double lon2 = -0.5698;
    private String mode = "driving-car";
    
    @BeforeEach
    void setUp() {
        // Configuration de base pour les tests
    }
    
    @Test
    void testGetRouteInfo_Success() {
        // Arrange
        OpenRouteService.RouteResponse routeResponse = createMockRouteResponse(50000.0, 3600.0);
        when(openRouteService.getRouteInfo(anyDouble(), anyDouble(), anyDouble(), anyDouble(), anyString()))
                .thenReturn(routeResponse);
        
        // Act
        RouteInfoDTO result = itineraireService.getRouteInfo(lat1, lon1, lat2, lon2, mode);
        
        // Assert
        assertNotNull(result);
        assertEquals(50.0, result.getDistance(), 0.1); // 50 km
        assertEquals(60, result.getDuration()); // 60 minutes
        assertEquals(mode, result.getMode());
        
        verify(openRouteService, times(1)).getRouteInfo(lat1, lon1, lat2, lon2, mode);
    }
    
    @Test
    void testGetRouteInfo_OpenRouteServiceThrowsException_ShouldPropagate() {
        // Arrange
        when(openRouteService.getRouteInfo(anyDouble(), anyDouble(), anyDouble(), anyDouble(), anyString()))
                .thenThrow(new ItineraireException("Timeout"));
        
        // Act & Assert
        assertThrows(ItineraireException.class, () -> {
            itineraireService.getRouteInfo(lat1, lon1, lat2, lon2, mode);
        });
    }
    
    @Test
    void testGetRouteInfo_OpenRouteServiceReturnsNull_ShouldUseFallback() {
        // Arrange
        when(openRouteService.getRouteInfo(anyDouble(), anyDouble(), anyDouble(), anyDouble(), anyString()))
                .thenReturn(null);
        
        // Act
        RouteInfoDTO result = itineraireService.getRouteInfo(lat1, lon1, lat2, lon2, mode);
        
        // Assert
        assertNotNull(result);
        assertTrue(result.getDistance() > 0);
        assertTrue(result.getDuration() > 0);
        assertEquals(mode, result.getMode());
    }
    
    @Test
    void testGetRouteInfo_DifferentModes() {
        // Test avec différents modes de transport
        String[] modes = {"driving-car", "cycling-regular", "foot-walking", "public-transport"};
        
        for (String testMode : modes) {
            when(openRouteService.getRouteInfo(anyDouble(), anyDouble(), anyDouble(), anyDouble(), eq(testMode)))
                    .thenReturn(null); // Utiliser le fallback
            
            RouteInfoDTO result = itineraireService.getRouteInfo(lat1, lon1, lat2, lon2, testMode);
            
            assertNotNull(result);
            assertEquals(testMode, result.getMode());
        }
    }
    
    @Test
    void testGetRouteInfo_EmptyRoutes_ShouldUseFallback() {
        // Arrange
        OpenRouteService.RouteResponse emptyResponse = new OpenRouteService.RouteResponse();
        emptyResponse.setRoutes(java.util.Collections.emptyList());
        when(openRouteService.getRouteInfo(anyDouble(), anyDouble(), anyDouble(), anyDouble(), anyString()))
                .thenReturn(emptyResponse);
        
        // Act
        RouteInfoDTO result = itineraireService.getRouteInfo(lat1, lon1, lat2, lon2, mode);
        
        // Assert
        assertNotNull(result);
        assertTrue(result.getDistance() > 0);
    }
    
    // Helper method
    private OpenRouteService.RouteResponse createMockRouteResponse(double distanceMeters, double durationSeconds) {
        OpenRouteService.RouteResponse response = new OpenRouteService.RouteResponse();
        OpenRouteService.RouteResponse.RouteData routeData = new OpenRouteService.RouteResponse.RouteData();
        OpenRouteService.RouteResponse.RouteSummary summary = new OpenRouteService.RouteResponse.RouteSummary();
        
        summary.setDistance(distanceMeters);
        summary.setDuration(durationSeconds);
        routeData.setSummary(summary);
        
        response.setRoutes(java.util.Collections.singletonList(routeData));
        return response;
    }
}

