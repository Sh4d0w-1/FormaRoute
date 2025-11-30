/**
 * Données mockées pour le développement et les tests
 * Utilisées quand le backend n'est pas disponible
 */

// Coordonnées réelles de villes françaises (pour éviter les points en mer)
const villesCoordonnees = [
  { nom: 'Caen', lat: 49.1828, lng: -0.3707 },
  { nom: 'Rouen', lat: 49.4431, lng: 1.0993 },
  { nom: 'Cherbourg', lat: 49.6337, lng: -1.6164 },
  { nom: 'Lisieux', lat: 49.1467, lng: 0.2294 },
  { nom: 'Bayeux', lat: 49.2764, lng: -0.7028 },
  { nom: 'Alençon', lat: 48.4306, lng: 0.0931 },
  { nom: 'Flers', lat: 48.7481, lng: -0.5717 },
  { nom: 'Vire', lat: 48.8369, lng: -0.8881 },
  { nom: 'Granville', lat: 48.8378, lng: -1.5972 },
  { nom: 'Coutances', lat: 49.0481, lng: -1.4447 },
  { nom: 'Saint-Lô', lat: 49.1167, lng: -1.0833 },
  { nom: 'Avranches', lat: 48.6833, lng: -1.3667 },
  { nom: 'Falaise', lat: 48.8961, lng: -0.1953 },
  { nom: 'Pont-Audemer', lat: 49.3531, lng: 0.5153 },
  { nom: 'Bernay', lat: 49.0889, lng: 0.5981 },
  { nom: 'Le Havre', lat: 49.4944, lng: 0.1078 },
  { nom: 'Évreux', lat: 49.0244, lng: 1.1508 },
  { nom: 'Dieppe', lat: 49.9211, lng: 1.0775 },
  { nom: 'Vernon', lat: 49.0928, lng: 1.4856 },
  { nom: 'Argentan', lat: 48.7431, lng: -0.0203 },
  { nom: 'Paris', lat: 48.8566, lng: 2.3522 },
  { nom: 'Lyon', lat: 45.7640, lng: 4.8357 },
  { nom: 'Marseille', lat: 43.2965, lng: 5.3698 },
  { nom: 'Toulouse', lat: 43.6047, lng: 1.4442 },
  { nom: 'Nice', lat: 43.7102, lng: 7.2620 },
  { nom: 'Nantes', lat: 47.2184, lng: -1.5536 },
  { nom: 'Strasbourg', lat: 48.5734, lng: 7.7521 },
  { nom: 'Montpellier', lat: 43.6108, lng: 3.8767 },
  { nom: 'Bordeaux', lat: 44.8378, lng: -0.5792 },
  { nom: 'Lille', lat: 50.6292, lng: 3.0573 },
  { nom: 'Rennes', lat: 48.1173, lng: -1.6778 },
  { nom: 'Reims', lat: 49.2583, lng: 4.0317 },
  { nom: 'Le Mans', lat: 48.0061, lng: 0.1996 },
  { nom: 'Amiens', lat: 49.8942, lng: 2.2957 },
  { nom: 'Tours', lat: 47.3941, lng: 0.6848 },
  { nom: 'Limoges', lat: 45.8354, lng: 1.2611 },
  { nom: 'Dijon', lat: 47.3220, lng: 5.0415 },
  { nom: 'Angers', lat: 47.4739, lng: -0.5518 },
  { nom: 'Grenoble', lat: 45.1885, lng: 5.7245 },
  { nom: 'Nancy', lat: 48.6921, lng: 6.1844 }
];

// Sélectionner une ville aléatoire parmi les villes françaises
const getRandomCityLocation = (userLat, userLng) => {
  // Si l'utilisateur a fourni sa position, trouver les villes les plus proches
  if (userLat && userLng) {
    // Calculer les distances et prendre les 10 villes les plus proches
    const villesAvecDistance = villesCoordonnees.map(ville => {
      const distance = Math.sqrt(
        Math.pow(ville.lat - userLat, 2) + Math.pow(ville.lng - userLng, 2)
      );
      return { ...ville, distance };
    });
    
    villesAvecDistance.sort((a, b) => a.distance - b.distance);
    // Prendre une ville aléatoire parmi les 10 plus proches
    const villesProches = villesAvecDistance.slice(0, 10);
    const villeAleatoire = villesProches[Math.floor(Math.random() * villesProches.length)];
    
    // Ajouter une petite variation aléatoire (max 2km) pour éviter les points identiques
    const variation = (Math.random() - 0.5) * 0.018; // ~2km
    return {
      lat: villeAleatoire.lat + variation,
      lng: villeAleatoire.lng + variation
    };
  }
  
  // Sinon, prendre une ville aléatoire
  const villeAleatoire = villesCoordonnees[Math.floor(Math.random() * villesCoordonnees.length)];
  const variation = (Math.random() - 0.5) * 0.018;
  return {
    lat: villeAleatoire.lat + variation,
    lng: villeAleatoire.lng + variation
  };
};

// Générer une distance aléatoire
const generateDistance = (min = 2, max = 45) => {
  return Math.round((Math.random() * (max - min) + min) * 10) / 10;
};

// Générer un temps de trajet aléatoire
const generateTravelTime = (distance) => {
  const avgSpeed = 50; // km/h en moyenne
  const minutes = Math.round((distance / avgSpeed) * 60);
  return minutes;
};

// Noms de centres de formation en Normandie
const centreNoms = [
  'CFA de Caen',
  'Lycée Professionnel de Rouen',
  'Centre de Formation de Cherbourg',
  'CFA de Lisieux',
  'Lycée des Métiers de Bayeux',
  'Centre de Formation d\'Alençon',
  'CFA de Flers',
  'Lycée Professionnel de Vire',
  'Centre de Formation de Granville',
  'CFA de Coutances',
  'Lycée des Métiers de Saint-Lô',
  'Centre de Formation d\'Avranches',
  'CFA de Falaise',
  'Lycée Professionnel de Pont-Audemer',
  'Centre de Formation de Bernay'
];

// Villes de Normandie
const villes = [
  'Caen', 'Rouen', 'Cherbourg', 'Lisieux', 'Bayeux',
  'Alençon', 'Flers', 'Vire', 'Granville', 'Coutances',
  'Saint-Lô', 'Avranches', 'Falaise', 'Pont-Audemer', 'Bernay',
  'Le Havre', 'Évreux', 'Dieppe', 'Vernon', 'Argentan'
];

// Domaines de formation
const domaines = [
  'Hôtellerie-Restauration',
  'Mécanique Automobile',
  'Électricité',
  'Bâtiment',
  'Commerce',
  'Coiffure',
  'Esthétique',
  'Boulangerie-Pâtisserie',
  'Cuisine',
  'Maintenance',
  'Informatique',
  'Santé-Social'
];

// Niveaux de formation
const niveaux = [
  'CAP', 'BAC PRO', 'BP', 'BTS', 'MC', 'Titre Professionnel'
];

// Modalités
const modalites = [
  'Présentiel', 'Distanciel', 'Mixte', 'Alternance'
];

// Générer une formation mockée
const generateMockFormation = (id, keyword, userLat, userLng) => {
  const location = getRandomCityLocation(userLat, userLng);
  
  // Calculer la distance réelle depuis la position de l'utilisateur
  let distance = 0;
  if (userLat && userLng) {
    // Formule de Haversine pour calculer la distance réelle
    const R = 6371; // Rayon de la Terre en km
    const dLat = (location.lat - userLat) * Math.PI / 180;
    const dLng = (location.lng - userLng) * Math.PI / 180;
    const a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
              Math.cos(userLat * Math.PI / 180) * Math.cos(location.lat * Math.PI / 180) *
              Math.sin(dLng / 2) * Math.sin(dLng / 2);
    const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    distance = Math.round(R * c * 10) / 10;
  } else {
    distance = generateDistance(2, 50);
  }
  
  const tempsTrajet = generateTravelTime(distance);
  const transportPublic = Math.random() > 0.3; // 70% ont des transports
  const pourcentageDistanciel = Math.random() > 0.7 ? Math.floor(Math.random() * 50) : 0;
  
  const domaine = domaines[Math.floor(Math.random() * domaines.length)];
  const niveau = niveaux[Math.floor(Math.random() * niveaux.length)];
  const modalite = modalites[Math.floor(Math.random() * modalites.length)];
  const centreNom = centreNoms[Math.floor(Math.random() * centreNoms.length)];
  
  // Trouver la ville la plus proche des coordonnées générées
  let ville = 'Caen'; // Par défaut
  let minDistance = Infinity;
  for (const villeCoord of villesCoordonnees) {
    const dist = Math.sqrt(
      Math.pow(villeCoord.lat - location.lat, 2) + Math.pow(villeCoord.lng - location.lng, 2)
    );
    if (dist < minDistance) {
      minDistance = dist;
      ville = villeCoord.nom;
    }
  }
  
  const intitules = {
    'cuisine': ['CAP Cuisine', 'BAC PRO Cuisine', 'BP Cuisinier'],
    'mécanique': ['CAP Mécanique Automobile', 'BAC PRO Maintenance Véhicules', 'BP Mécanicien'],
    'coiffure': ['CAP Coiffure', 'BP Coiffure', 'BAC PRO Coiffure'],
    'électricien': ['CAP Électricien', 'BAC PRO Électricité', 'BP Électricien'],
    'boulangerie': ['CAP Boulanger', 'CAP Pâtissier', 'BAC PRO Boulanger-Pâtissier'],
    'bâtiment': ['CAP Maçon', 'CAP Carreleur', 'BAC PRO Bâtiment'],
    'commerce': ['CAP Vente', 'BAC PRO Commerce', 'BP Vendeur'],
    'informatique': ['BAC PRO Systèmes Numériques', 'BTS Informatique', 'Titre Professionnel Développeur']
  };
  
  // Trouver un intitulé correspondant au mot-clé
  let intitule = `${niveau} ${domaine}`;
  const keywordLower = keyword.toLowerCase();
  for (const [key, values] of Object.entries(intitules)) {
    if (keywordLower.includes(key)) {
      intitule = values[Math.floor(Math.random() * values.length)];
      break;
    }
  }
  
  // Générer une URL de site web pour le centre
  const centreUrl = `https://www.${centreNom.toLowerCase().replace(/\s+/g, '-').replace(/[^a-z0-9-]/g, '')}.fr`;

  // 20% de chance d'être une formation "Nouvelle"
  const isNew = Math.random() < 0.2;

  return {
    id: id,
    intitule: intitule,
    centreNom: centreNom,
    centreVille: ville,
    centreAdresse: `${Math.floor(Math.random() * 200) + 1} Rue de la Formation, ${ville}`,
    centreLatitude: location.lat,
    centreLongitude: location.lng,
    centreUrl: centreUrl,
    distance: distance,
    tempsTrajetVoiture: tempsTrajet,
    transportPublic: transportPublic,
    pourcentageDistanciel: pourcentageDistanciel,
    modalite: modalite,
    niveau: niveau,
    domaine: domaine,
    duree: `${Math.floor(Math.random() * 2) + 1} an${Math.floor(Math.random() * 2) + 1 > 1 ? 's' : ''}`,
    description: `Formation professionnelle de ${niveau} en ${domaine}. Cette formation vous permettra d'acquérir les compétences nécessaires pour exercer le métier dans les meilleures conditions.`,
    isNew: isNew
  };
};

/**
 * Recherche mockée de formations proches
 */
export const mockFindNearbyFormations = async (latitude, longitude, keyword, radius = 50) => {
  // Simuler un délai réseau
  await new Promise(resolve => setTimeout(resolve, 800 + Math.random() * 1200));
  
  // Générer entre 3 et 12 formations
  const count = Math.floor(Math.random() * 10) + 3;
  const formations = [];
  
  for (let i = 1; i <= count; i++) {
    formations.push(generateMockFormation(i, keyword, latitude, longitude));
  }
  
  // Trier par distance
  formations.sort((a, b) => a.distance - b.distance);
  
  return formations;
};

/**
 * Récupération mockée des alternatives
 */
export const mockGetAlternatives = async (formationId, latitude = null, longitude = null) => {
  // Simuler un délai réseau
  await new Promise(resolve => setTimeout(resolve, 500 + Math.random() * 800));
  
  // Générer entre 2 et 5 alternatives
  const count = Math.floor(Math.random() * 4) + 2;
  const alternatives = [];
  
  const keyword = 'formation'; // Mot-clé par défaut pour les alternatives
  const centerLat = latitude || 49.1828;
  const centerLng = longitude || -0.3707;
  
  for (let i = 1; i <= count; i++) {
    alternatives.push(generateMockFormation(
      `alt-${formationId}-${i}`,
      keyword,
      centerLat,
      centerLng
    ));
  }
  
  // Trier par distance
  alternatives.sort((a, b) => a.distance - b.distance);
  
  return alternatives;
};

/**
 * Vérification mockée de la santé de l'API
 */
export const mockCheckApiHealth = async () => {
  await new Promise(resolve => setTimeout(resolve, 200));
  // Retourner false pour forcer l'utilisation des mocks
  return false;
};

/**
 * Géocodage mocké d'une adresse
 */
export const mockGeocodeAddress = async (address) => {
  await new Promise(resolve => setTimeout(resolve, 500));
  
  // Chercher si l'adresse contient le nom d'une ville connue
  const addressLower = address.toLowerCase();
  for (const villeCoord of villesCoordonnees) {
    if (addressLower.includes(villeCoord.nom.toLowerCase())) {
      return {
        latitude: villeCoord.lat,
        longitude: villeCoord.lng
      };
    }
  }
  
  // Sinon, retourner une ville aléatoire (par défaut Caen)
  const villeAleatoire = villesCoordonnees[Math.floor(Math.random() * villesCoordonnees.length)];
  return {
    latitude: villeAleatoire.lat,
    longitude: villeAleatoire.lng
  };
};

