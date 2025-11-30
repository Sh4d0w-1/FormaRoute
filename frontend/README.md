# FormaRoute - Frontend

Application React pour la recherche de formations professionnelles accessibles en Normandie.

## 🚀 Démarrage rapide

### Prérequis

- Node.js (version 14 ou supérieure)
- npm ou yarn

### Installation

```bash
# Installer les dépendances
npm install

# Démarrer l'application en mode développement
npm start
```

L'application sera accessible sur [http://localhost:3000](http://localhost:3000)

### Build de production

```bash
npm run build
```

## 📁 Structure du projet

```
frontend/
├── public/
│   └── index.html          # Page HTML principale
├── src/
│   ├── components/         # Composants React
│   │   ├── SearchForm.js   # Formulaire de recherche
│   │   ├── FormationList.js # Liste des formations
│   │   ├── FormationDetails.js # Détails d'une formation
│   │   └── MapComponent.js # Carte interactive
│   ├── services/
│   │   ├── api.js          # Services API
│   │   └── mockData.js     # Données mockées pour le développement
│   ├── App.js              # Composant principal
│   ├── index.js            # Point d'entrée
│   └── *.css               # Styles
└── package.json
```

## 🎨 Fonctionnalités

- **Recherche de formations** : Recherche par mot-clé (métier, formation)
- **Géolocalisation** : Utilisation de la position GPS pour trouver les formations proches
- **Carte interactive** : Visualisation des centres de formation sur une carte Leaflet
- **Détails des formations** : Affichage des informations détaillées (distance, temps de trajet, modalités)
- **Alternatives** : Suggestions de formations alternatives
- **Responsive** : Interface adaptée aux mobiles et tablettes

## 🔧 Configuration

### Variables d'environnement

Créez un fichier `.env` à la racine du projet :

```env
REACT_APP_API_URL=http://localhost:8080/api
REACT_APP_USE_MOCK=false
```

**Options de configuration :**
- `REACT_APP_API_URL` : URL de l'API backend (défaut: `/api`)
- `REACT_APP_USE_MOCK` : Activer le mode mock avec données de test (`true`/`false`, défaut: `false`)

**Mode Mock :**
L'application dispose d'un système de données mockées pour le développement et les tests. Si le backend n'est pas disponible, l'application basculera automatiquement vers les données mockées. Vous pouvez également forcer l'utilisation des mocks en définissant `REACT_APP_USE_MOCK=true`.

Par défaut, l'application utilise le proxy configuré dans `package.json` pour se connecter à l'API backend.

## 📦 Dépendances principales

- **React** : Bibliothèque UI
- **React Leaflet** : Composants de carte
- **Axios** : Client HTTP pour les appels API

## 🛠️ Scripts disponibles

- `npm start` : Démarre le serveur de développement
- `npm run build` : Crée une version optimisée pour la production
- `npm test` : Lance les tests
- `npm run eject` : Éjecte Create React App (irréversible)

## 📱 Responsive Design

L'application est entièrement responsive et s'adapte aux différentes tailles d'écran :
- Desktop (> 1024px) : Layout en 2 colonnes
- Tablette (768px - 1024px) : Layout adaptatif
- Mobile (< 768px) : Layout en une colonne

## 🔗 API Backend

L'application communique avec l'API backend via les endpoints suivants :
- `GET /api/formations/proches` : Recherche de formations proches
- `GET /api/alternatives` : Récupération des alternatives
- `GET /api/actuator/health` : Vérification de la santé de l'API

## 📝 Notes

- **Mode développement sans backend** : L'application peut fonctionner sans backend grâce au système de données mockées. Si l'API n'est pas disponible, les mocks seront utilisés automatiquement.
- La géolocalisation nécessite l'autorisation de l'utilisateur
- Les cartes utilisent OpenStreetMap via Leaflet
- Les données mockées génèrent des formations aléatoires autour de Caen, Normandie

## 👥 Développement

Développé pour le DATATHON 2024 - FormaRoute

