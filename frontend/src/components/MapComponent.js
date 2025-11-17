import React, { useEffect, useRef } from 'react';
import { MapContainer, TileLayer, Marker, Popup, useMap } from 'react-leaflet';
import L from 'leaflet';
import './MapComponent.css';

// Fix pour les icônes Leaflet avec Create React App
delete L.Icon.Default.prototype._getIconUrl;
L.Icon.Default.mergeOptions({
  iconRetinaUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon-2x.png',
  iconUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon.png',
  shadowUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-shadow.png',
});

function MapUpdater({ center, zoom }) {
  const map = useMap();
  
  useEffect(() => {
    if (center) {
      map.setView(center, zoom);
    }
  }, [center, zoom, map]);
  
  return null;
}

function MapComponent({ formations, userLocation, selectedFormation, onSelectFormation }) {
  const mapRef = useRef(null);

  // Centre de la carte (Normandie par défaut, ou position utilisateur)
  const defaultCenter = [49.1828, -0.3707]; // Caen
  const center = userLocation ? [userLocation.lat, userLocation.lng] : defaultCenter;
  const zoom = formations.length > 0 ? 9 : 8;

  const formatDistance = (distance) => {
    if (!distance) return '';
    return distance < 1 
      ? `${Math.round(distance * 1000)}m` 
      : `${distance.toFixed(1)}km`;
  };

  const formatTime = (minutes) => {
    if (!minutes) return '';
    if (minutes < 60) return `${minutes}min`;
    const hours = Math.floor(minutes / 60);
    const mins = minutes % 60;
    return mins > 0 ? `${hours}h${mins}` : `${hours}h`;
  };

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
        style={{ height: '400px', width: '100%' }}
        whenCreated={(mapInstance) => {
          mapRef.current = mapInstance;
        }}
      >
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
        />
        
        <MapUpdater center={center} zoom={zoom} />

        {/* Marqueur position utilisateur */}
        {userLocation && (
          <Marker position={[userLocation.lat, userLocation.lng]}>
            <Popup>
              <strong>Votre position</strong>
            </Popup>
          </Marker>
        )}

        {/* Marqueurs des centres de formation */}
        {formations.map((formation) => (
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

