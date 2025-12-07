# FormaRoute - Ma formation accessible

Application web qui aide les habitants des zones rurales normandes à trouver des formations professionnelles réellement accessibles, en tenant compte de leur localisation et de leur mobilité.

## Fonctionnalités du MVP

- **Recherche de formations** par mot-clé (intitulé, domaine, niveau)
- **Géolocalisation** de l'utilisateur
- **Carte interactive** (Leaflet + OpenStreetMap) affichant les centres de formation
- **Calcul de distance et temps de trajet** (voiture, bus, train, vélo, marche) via OpenRouteService
- **Alternatives** :
  - Autres centres proposant la même formation
  - Formations équivalentes (même domaine, même niveau)
  - Formations hybrides avec plus de distanciel
- **Informations sur les aides à la mobilité** (Pass Mobilité, aides apprentis, etc.)

## Architecture

### Backend (Spring Boot)

- **API REST** avec Spring Boot 3.2.0
- **Base de données** : PostgreSQL (production/développement) / H2 (tests)
- **Migrations** : Flyway pour la gestion du schéma
- **Services externes** :
  - OpenRouteService pour le calcul d'itinéraires
  - Nominatim pour le géocodage

### Frontend (React)

- **React 18** avec Create React App
- **Leaflet + OpenStreetMap** pour la carte interactive
- **Axios** pour les appels API

## Démarrage rapide

### Prérequis

- Java 17+
- Node.js 16+ et npm
- PostgreSQL (pour la production/développement)
- WSL (si sur Windows)

### Installation PostgreSQL (WSL)

```bash
# Exécuter le script d'installation
./scripts/setup_postgresql_wsl.sh

# Ou manuellement
sudo apt-get update
sudo apt-get install postgresql postgresql-contrib
sudo -u postgres createuser -s formaroute
sudo -u postgres createdb formaroute
sudo -u postgres psql -c "ALTER USER formaroute WITH PASSWORD 'formaroute';"
```

### Backend

## Lancer le backend en local

### Créer la base PostgreSQL

```bash
sudo -u postgres psql
\c postgres
DROP DATABASE IF EXISTS formaroute;
CREATE DATABASE formaroute OWNER formaroute;
\q
```

#### Compilation

##### Avec tests :

```
./gradlew clean build
```

##### Sans tests :

```
./gradlew clean build -x test
```

#### Lancer l'application

```bash
./gradlew bootRun
```

L'application sera accessible sur `http://localhost:8081`

### Frontend

```bash
cd frontend

# Installer les dépendances
npm install

# Lancer le serveur de développement
npm start
```

Le frontend sera accessible sur `http://localhost:3000`

## API REST

### Endpoints principaux

#### Formations

- `GET /api/formations?keyword=...` - Recherche de formations
- `GET /api/formations/proches?latitude=...&longitude=...&keyword=...&radius=...` - Formations proches
- `GET /api/alternatives?formationId=...&latitude=...&longitude=...` - Alternatives pour une formation

#### Aides à la mobilité

- `GET /api/aides-mobilite` - Liste des aides à la mobilité pour la Normandie
- `GET /api/aides-mobilite?type=Pass Mobilité` - Filtrer par type

#### Géocodage

- `GET /api/geocode?adresse=...` - Géocoder une adresse
- `GET /api/reverse-geocode?latitude=...&longitude=...` - Reverse géocodage

#### Administration

- `POST /api/admin/import/file?cheminFichier=...` - Importer des données depuis un fichier JSON/GeoJSON
- `GET /api/admin/import/status` - Statut de l'import

Voir [docs/API_ENDPOINTS.md](docs/API_ENDPOINTS.md) pour la documentation complète.

## Import de données

### Données de test

Le projet inclut des données de test dans `src/main/resources/db/migration/V2__Import_data.sql` :

- 5 centres de formation en Normandie
- 10 formations dans différents domaines

### Import depuis l'annuaire de l'éducation

Le projet supporte l'import depuis les fichiers de l'annuaire de l'éducation nationale :

```bash
# Utiliser le script d'import
./scripts/importer_donnees_reelles.sh

# Ou manuellement
curl -X POST "http://localhost:8081/api/admin/import/file?cheminFichier=fr-en-annuaire-education.json"
```

**Fichiers supportés :**

- `fr-en-annuaire-education.json` - Format JSON simple
- `fr-en-annuaire-education.geojson` - Format GeoJSON

Voir [docs/GUIDE_IMPORT_ANNUAIRE_EDUCATION.md](docs/GUIDE_IMPORT_ANNUAIRE_EDUCATION.md) pour plus de détails.

## 🔧 Configuration

### Base de données

La configuration se trouve dans `src/main/resources/application.yml` :

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/formaroute
    username: formaroute
    password: formaroute
    driver-class-name: org.postgresql.Driver
  jpa:
    hibernate:
      ddl-auto: none # Flyway gère le schéma
  flyway:
    enabled: true
```

### Services externes

#### OpenRouteService

```yaml
openrouteservice:
  api:
    key: votre_cle_api
    enabled: true
    timeout: 5000
    base-url: https://api.openrouteservice.org/v2
```

Obtenir une clé API : https://openrouteservice.org/

#### Nominatim (Géocodage)

```yaml
nominatim:
  api:
    base-url: https://nominatim.openstreetmap.org
    timeout: 5000
    rate-limit-delay: 1000
```

## Structure du projet

```
FormaRoute/
├── src/
│   ├── main/
│   │   ├── java/com/formaroute/
│   │   │   ├── controller/      # Controllers REST
│   │   │   ├── service/         # Services métier
│   │   │   ├── repository/      # Repositories JPA
│   │   │   ├── model/           # Entités JPA
│   │   │   ├── dto/             # Data Transfer Objects
│   │   │   ├── exception/       # Exceptions personnalisées
│   │   │   └── config/          # Configuration
│   │   └── resources/
│   │       ├── application.yml  # Configuration principale
│   │       └── db/migration/    # Migrations Flyway
│   └── test/                    # Tests unitaires
├── frontend/                     # Application React
├── scripts/                      # Scripts utilitaires
│   ├── importer_donnees_reelles.sh
│   ├── verifier_logs_import.sh
│   └── analyser_fichier_opendata.py
├── docs/                        # Documentation
│   ├── API_ENDPOINTS.md
│   ├── GUIDE_IMPORT_ANNUAIRE_EDUCATION.md
│   └── DEPANNAGE_IMPORT.md
├── fr-en-annuaire-education.json    # Données annuaire éducation
├── fr-en-annuaire-education.geojson # Données annuaire éducation (GeoJSON)
├── build.gradle
├── settings.gradle
└── README.md
```

## 🧪 Tests

```bash
# Lancer les tests
./gradlew test
```

Les tests utilisent H2 en mémoire pour éviter de dépendre de PostgreSQL.

## Migrations Flyway

Les migrations sont dans `src/main/resources/db/migration/` :

- `V1__Initial_schema.sql` - Schéma initial (centres_formation, formations)
- `V2__Import_data.sql` - Données de test
- `V3__Create_aides_mobilite.sql` - Table et données des aides à la mobilité

## Dépannage

Voir [docs/DEPANNAGE_IMPORT.md](docs/DEPANNAGE_IMPORT.md) pour les problèmes courants et leurs solutions.

## Répartition des rôles

Voir [BACKEND_NEXT_STEPS.md](BACKEND_NEXT_STEPS.md) pour la répartition détaillée des tâches.

## Documentation

- [API Endpoints](docs/API_ENDPOINTS.md) - Documentation complète de l'API
- [Guide d'import](docs/GUIDE_IMPORT_ANNUAIRE_EDUCATION.md) - Comment importer les données
- [Dépannage](docs/DEPANNAGE_IMPORT.md) - Résolution des problèmes courants

## Prochaines étapes

- [ ] Amélioration de l'UX/UI frontend
- [ ] Authentification utilisateur
- [ ] Sauvegarde des recherches favorites
- [ ] Export PDF des résultats
- [ ] Tests automatisés complets
- [ ] Déploiement CI/CD

## Licence

Ce projet est développé dans le cadre d'un projet académique.

## Contribution

Voir [BACKEND_NEXT_STEPS.md](BACKEND_NEXT_STEPS.md) pour la répartition des rôles et les tâches à accomplir.
