import React, { useEffect, useRef, useMemo, useState } from 'react';
import { MapContainer, TileLayer, Marker, Popup, useMap, Polyline } from 'react-leaflet';
import L from 'leaflet';
import './MapComponent.css';
import { formatDistance, formatTime } from '../utils/formatters';

// Fix pour les icônes Leaflet avec Create React App
delete L.Icon.Default.prototype._getIconUrl;
L.Icon.Default.mergeOptions({
  iconRetinaUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon-2x.png',
  iconUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon.png',
  shadowUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-shadow.png',
});

function MapUpdater({ center, zoom, bounds, selectedFormationId }) {
  const map = useMap();
  
  useEffect(() => {
    if (bounds && selectedFormationId) {
      // Zoom sur les bounds pour afficher l'itinéraire avec animation
      map.fitBounds(bounds, {
        padding: [80, 80],
        maxZoom: 13,
        animate: true,
        duration: 1.0
      });
    } else if (center) {
      map.setView(center, zoom, { animate: false });
    }
  }, [center, zoom, bounds, selectedFormationId, map]);
  
  return null;
}

function LocationButton({ userLocation }) {
  const map = useMap();
  
  const handleFocusLocation = () => {
    if (userLocation && userLocation.lat && userLocation.lng) {
      map.setView([userLocation.lat, userLocation.lng], 13, {
        animate: true,
        duration: 0.5
      });
    }
  };
  
  if (!userLocation) return null;
  
  return (
    <button
      className="location-focus-button"
      onClick={handleFocusLocation}
      aria-label="Centrer sur ma position"
      title="Centrer sur ma position"
    >
      📍
    </button>
  );
}

// Composant pour animer progressivement l'itinéraire
function AnimatedPolyline({ positions, color, weight, opacity, lineCap, lineJoin, selectedFormationId }) {
  const [animatedPositions, setAnimatedPositions] = useState([]);
  const animationRef = useRef(null);

  useEffect(() => {
    if (!positions || positions.length === 0) {
      setAnimatedPositions([]);
      return;
    }

    // Réinitialiser l'animation
    setAnimatedPositions([]);
    
    // Démarrer l'animation progressive
    let currentIndex = 0;
    const totalPoints = positions.length;
    const animationSpeed = Math.max(2, Math.floor(totalPoints / 30)); // Animation plus rapide

    const animate = () => {
      if (currentIndex < totalPoints) {
        // Ajouter plusieurs points à la fois pour une animation plus fluide
        const nextIndex = Math.min(currentIndex + animationSpeed, totalPoints);
        setAnimatedPositions(positions.slice(0, nextIndex));
        currentIndex = nextIndex;
        animationRef.current = requestAnimationFrame(animate);
      }
    };

    // Attendre que le focus de la carte soit terminé (1.0s) + petit buffer
    const focusDuration = 1000; // Durée du focus en ms
    const buffer = 100; // Buffer pour être sûr que le focus est terminé
    const timeoutId = setTimeout(() => {
      animationRef.current = requestAnimationFrame(animate);
    }, focusDuration + buffer);

    return () => {
      clearTimeout(timeoutId);
      if (animationRef.current) {
        cancelAnimationFrame(animationRef.current);
      }
    };
  }, [positions, selectedFormationId]);

  if (animatedPositions.length < 2) {
    return null;
  }

  return (
    <Polyline
      positions={animatedPositions}
      color={color}
      weight={weight}
      opacity={opacity}
      lineCap={lineCap}
      lineJoin={lineJoin}
    />
  );
}

function MapComponent({ formations, userLocation, selectedFormation, onSelectFormation }) {
  const mapRef = useRef(null);
  const [routeCoordinates, setRouteCoordinates] = useState(null);
  const [loadingRoute, setLoadingRoute] = useState(false);
  const [mapType, setMapType] = useState('standard'); // 'standard', 'satellite', 'terrain'

  // Centre de la carte (Normandie par défaut, ou position utilisateur)
  const defaultCenter = [49.1828, -0.3707]; // Caen
  const center = userLocation ? [userLocation.lat, userLocation.lng] : defaultCenter;
  const zoom = formations.length > 0 ? 9 : 8;

  // Fonction pour obtenir l'itinéraire réel via OSRM
  const fetchRoute = async (startLat, startLng, endLat, endLng) => {
    setLoadingRoute(true);
    try {
      // OSRM API - format: [longitude, latitude]
      const url = `https://router.project-osrm.org/route/v1/driving/${startLng},${startLat};${endLng},${endLat}?overview=full&geometries=geojson`;
      
      const response = await fetch(url);
      const data = await response.json();
      
      if (data.code === 'Ok' && data.routes && data.routes.length > 0) {
        // Convertir les coordonnées GeoJSON [lng, lat] en [lat, lng] pour Leaflet
        const coordinates = data.routes[0].geometry.coordinates.map(coord => [coord[1], coord[0]]);
        setRouteCoordinates(coordinates);
      } else {
        // Fallback: ligne droite si l'API échoue
        setRouteCoordinates([
          [startLat, startLng],
          [endLat, endLng]
        ]);
      }
    } catch (error) {
      console.error('Erreur lors de la récupération de l\'itinéraire:', error);
      // Fallback: ligne droite en cas d'erreur
      setRouteCoordinates([
        [startLat, startLng],
        [endLat, endLng]
      ]);
    } finally {
      setLoadingRoute(false);
    }
  };

  // Charger l'itinéraire quand une formation est sélectionnée
  useEffect(() => {
    if (selectedFormation && userLocation && 
        selectedFormation.centreLatitude && selectedFormation.centreLongitude) {
      fetchRoute(
        userLocation.lat,
        userLocation.lng,
        selectedFormation.centreLatitude,
        selectedFormation.centreLongitude
      );
    } else {
      setRouteCoordinates(null);
    }
  }, [selectedFormation, userLocation]);

  // Calculer les bounds pour l'itinéraire si une formation est sélectionnée
  const routeBounds = useMemo(() => {
    if (!selectedFormation || !userLocation) return null;
    
    const formationPos = [selectedFormation.centreLatitude, selectedFormation.centreLongitude];
    const userPos = [userLocation.lat, userLocation.lng];
    
    // Si on a des coordonnées d'itinéraire, utiliser celles-ci pour les bounds
    if (routeCoordinates && routeCoordinates.length > 0) {
      return L.latLngBounds(routeCoordinates);
    }
    
    // Sinon, créer des bounds qui incluent les deux points
    return L.latLngBounds([userPos, formationPos]);
  }, [selectedFormation, userLocation, routeCoordinates]);


  // Créer une icône personnalisée pour le marqueur sélectionné
  const createCustomIcon = (isSelected) => {
    return L.divIcon({
      className: 'custom-marker',
      html: `<div class="marker-icon ${isSelected ? 'selected' : ''}">📍</div>`,
      iconSize: [30, 30],
      iconAnchor: [15, 30],
    });
  };

  return (
    <div className="MapComponent">
      <MapContainer
        center={center}
        zoom={zoom}
        style={{ height: '100%', width: '100%', minHeight: 0 }}
        whenCreated={(mapInstance) => {
          mapRef.current = mapInstance;
        }}
      >
        {mapType === 'standard' && (
          <TileLayer
            attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
            url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
          />
        )}
        {mapType === 'satellite' && (
          <TileLayer
            attribution='&copy; <a href="https://www.esri.com/">Esri</a> &copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a>'
            url="https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/{z}/{y}/{x}"
          />
        )}
        {mapType === 'terrain' && (
          <TileLayer
            attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors &copy; <a href="https://carto.com/attributions">CARTO</a>'
            url="https://{s}.basemaps.cartocdn.com/rastertiles/voyager/{z}/{x}/{y}{r}.png"
          />
        )}
        
        <MapUpdater 
          center={center} 
          zoom={zoom} 
          bounds={routeBounds}
          selectedFormationId={selectedFormation?.id}
        />
        
        <LocationButton userLocation={userLocation} />
        
        {/* Bouton de changement de type de carte */}
        <div className="map-type-selector">
          <button
            className={`map-type-button ${mapType === 'standard' ? 'active' : ''}`}
            onClick={() => setMapType('standard')}
            title="Vue standard"
            aria-label="Vue standard"
          >
            🗺️
          </button>
          <button
            className={`map-type-button ${mapType === 'satellite' ? 'active' : ''}`}
            onClick={() => setMapType('satellite')}
            title="Vue satellite"
            aria-label="Vue satellite"
          >
            🛰️
          </button>
          <button
            className={`map-type-button ${mapType === 'terrain' ? 'active' : ''}`}
            onClick={() => setMapType('terrain')}
            title="Vue terrain"
            aria-label="Vue terrain"
          >
            ⛰️
          </button>
        </div>

        {/* Itinéraire réel entre la position utilisateur et la formation sélectionnée - Animation progressive */}
        {routeCoordinates && routeCoordinates.length > 0 && selectedFormation && userLocation && (
          <AnimatedPolyline
            key={`route-${selectedFormation.id || 'none'}`}
            positions={routeCoordinates}
            color="#1e3a8a"
            weight={5}
            opacity={0.8}
            lineCap="round"
            lineJoin="round"
            selectedFormationId={selectedFormation.id}
          />
        )}
        
        {/* Indicateur de chargement de l'itinéraire */}
        {loadingRoute && selectedFormation && (
          <div style={{
            position: 'absolute',
            top: '10px',
            right: '10px',
            background: 'rgba(0, 0, 0, 0.7)',
            color: 'white',
            padding: '8px 12px',
            borderRadius: '4px',
            zIndex: 1000,
            fontSize: '12px'
          }}>
            Calcul de l'itinéraire...
          </div>
        )}

        {/* Marqueur position utilisateur */}
        {userLocation && (
          <Marker position={[userLocation.lat, userLocation.lng]}>
            <Popup>
              <strong>Votre position</strong>
            </Popup>
          </Marker>
        )}

        {/* Marqueurs des centres de formation */}
        {formations.filter(f => f.centreLatitude && f.centreLongitude).map((formation) => (
          <Marker
            key={formation.id}
            position={[formation.centreLatitude, formation.centreLongitude]}
            icon={createCustomIcon(selectedFormation?.id === formation.id)}
            eventHandlers={{
              click: () => onSelectFormation(formation),
            }}
          >
            <Popup>
              <div className="map-popup">
                <h4>{formation.intitule}</h4>
                <p><strong>{formation.centreNom}</strong></p>
                <p>{formation.centreVille}</p>
                {formation.distance && (
                  <div className="popup-details">
                    <span>📍 {formatDistance(formation.distance)}</span>
                    {formation.tempsTrajetVoiture && (
                      <span>🚗 {formatTime(formation.tempsTrajetVoiture)}</span>
                    )}
                  </div>
                )}
              </div>
            </Popup>
          </Marker>
        ))}
      </MapContainer>
    </div>
  );
}

export default MapComponent;

