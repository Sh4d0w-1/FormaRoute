# FormaRoute - Ma formation accessible

Application web qui aide les habitants des zones rurales normandes à trouver des formations professionnelles réellement accessibles, en tenant compte de leur localisation et de leur mobilité.

## 🎯 Fonctionnalités du MVP

- **Recherche de formations** par mot-clé (intitulé, domaine, niveau)
- **Géolocalisation** de l'utilisateur
- **Carte interactive** (Leaflet + OpenStreetMap) affichant les centres de formation
- **Calcul de distance et temps de trajet** (voiture)
- **Alternatives** :
  - Autres centres proposant la même formation
  - Formations équivalentes (même domaine, même niveau)
  - Formations hybrides avec plus de distanciel
- **Informations sur les aides à la mobilité**

## 🏗️ Architecture

Le projet est divisé en deux parties principales :

### Backend (Spring Boot)
- **API REST** avec Spring Boot 3.2.0
- **Base de données** : H2 (développement) / PostgreSQL (production)
- **Endpoints** :
  - `GET /api/formations?keyword=...` - Recherche de formations
  - `GET /api/formations/proches?latitude=...&longitude=...&keyword=...` - Formations proches
  - `GET /api/alternatives?formationId=...` - Alternatives pour une formation

### Frontend (React)
- **React 18** avec Create React App
- **Leaflet + OpenStreetMap** pour la carte interactive
- **Axios** pour les appels API

## 🚀 Démarrage rapide

### Prérequis
- Java 17+
- Node.js 16+ et npm
- (Optionnel) PostgreSQL pour la production

### Backend

```bash
# Installer les dépendances et lancer l'application
./gradlew bootRun

# Ou avec wrapper Gradle
gradle bootRun
```

Le backend sera accessible sur `http://localhost:8080`

**Console H2** (développement) : `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:formaroute`
- Username: `sa`
- Password: (vide)

### Frontend

```bash
cd frontend

# Installer les dépendances
npm install

# Lancer le serveur de développement
npm start
```

Le frontend sera accessible sur `http://localhost:3000`

### Construction complète

```bash
# Construire le backend
./gradlew build

# Construire le frontend (depuis le répertoire frontend)
cd frontend && npm run build

# Ou utiliser la tâche Gradle intégrée
./gradlew buildAll
```

## 📊 Données de test

Le MVP inclut des données de test dans `src/main/resources/data.sql` :
- 5 centres de formation en Normandie
- 10 formations dans différents domaines (Cuisine, Mécanique, Électricité, etc.)
- Coordonnées GPS réalistes pour la Normandie

## 🔧 Configuration

### Base de données

Par défaut, l'application utilise H2 en mémoire (développement). Pour utiliser PostgreSQL :

1. Modifier `src/main/resources/application.properties` :
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/formaroute
spring.datasource.username=votre_username
spring.datasource.password=votre_password
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.hibernate.ddl-auto=update
```

2. Ou utiliser les variables d'environnement définies dans `gradle.properties`

### API

L'URL de l'API backend peut être configurée dans le frontend via la variable d'environnement `REACT_APP_API_URL`.

## 📁 Structure du projet

```
FormaRoute/
├── src/
│   └── main/
│       ├── java/com/formaroute/
│       │   ├── controller/      # Controllers REST
│       │   ├── service/         # Services métier
│       │   ├── repository/      # Repositories JPA
│       │   ├── model/           # Entités JPA
│       │   └── dto/             # Data Transfer Objects
│       └── resources/
│           ├── application.properties
│           └── data.sql         # Données de test
├── frontend/
│   ├── src/
│   │   ├── components/           # Composants React
│   │   ├── services/          # Services API
│   │   └── App.js             # Composant principal
│   └── public/
├── build.gradle               # Configuration Gradle
├── settings.gradle
└── README.md
```

## 👥 Répartition des rôles

### Équipe Backend
- Développer les endpoints REST manquants
- Intégrer un service réel de calcul d'itinéraires (OSRM, OpenRouteService)
- Implémenter la gestion des transports en commun
- Migration vers PostgreSQL pour la production
- Optimisation des requêtes de recherche

### Équipe Frontend
- Améliorer l'UX/UI
- Implémenter la géocodage d'adresses
- Ajouter des filtres (distance, modalité, etc.)
- Gérer les erreurs et les états de chargement
- Responsive design mobile

### Équipe Intégration & Tests
- Tests unitaires et d'intégration
- Tests end-to-end
- Validation des données
- Déploiement CI/CD

## 🔮 Prochaines étapes

- [ ] Intégration d'un service réel de calcul d'itinéraires (OSRM/OpenRouteService)
- [ ] Géocodage d'adresses (API Nominatim, etc.)
- [ ] Gestion des transports en commun
- [ ] Authentification utilisateur
- [ ] Sauvegarde des recherches favorites
- [ ] Export PDF des résultats
- [ ] Amélioration de l'algorithme de recherche d'alternatives
- [ ] Tests automatisés

## 📝 Licence

Ce projet est développé dans le cadre d'un projet académique.

## 🤝 Contribution

Voir la répartition des rôles ci-dessus pour contribuer au projet.

