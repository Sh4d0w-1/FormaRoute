# FormaRoute - Ma formation accessible

Application web qui aide les habitants des zones rurales normandes à trouver des formations professionnelles réellement accessibles, en tenant compte de leur localisation et de leur mobilité.

## 🎯 Fonctionnalités

- Recherche de formations par mot-clé, domaine ou niveau
- Géolocalisation automatique de l'utilisateur
- Carte interactive affichant les centres de formation
- Calcul de distance et temps de trajet (voiture, transport en commun, vélo, marche)
- Suggestions d'alternatives (autres centres, formations équivalentes, formations hybrides)
- Informations sur les aides à la mobilité disponibles en Normandie

## 🚀 Démarrage rapide

### Prérequis

- Java 17+
- Node.js 16+ et npm
- PostgreSQL 14+

### Installation

1. **Installer PostgreSQL et créer la base de données :**

```bash
sudo apt-get install postgresql postgresql-contrib
sudo -u postgres createuser -s formaroute
sudo -u postgres createdb formaroute
sudo -u postgres psql -c "ALTER USER formaroute WITH PASSWORD 'formaroute';"
```

2. **Créer la base de données :**

```bash
sudo -u postgres psql
\c postgres
DROP DATABASE IF EXISTS formaroute;
CREATE DATABASE formaroute OWNER formaroute;
\q
```

3. **Lancer le backend :**

```bash
./gradlew bootRun
```

Le backend sera accessible sur `http://localhost:8081`

4. **Lancer le frontend :**

```bash
cd frontend
npm install
npm start
```

Le frontend sera accessible sur `http://localhost:3000`

## 🏗️ Technologies

- **Backend** : Spring Boot 3.2.0, PostgreSQL, Flyway
- **Frontend** : React 18, Leaflet, Axios
- **Services externes** : OpenRouteService, Nominatim

## 🔌 API REST

Base URL : `http://localhost:8081/api`

### Formations

- `GET /api/formations?keyword=...` - Recherche de formations par mot-clé
- `GET /api/formations/proches?latitude=...&longitude=...&keyword=...&radius=...` - Formations proches
- `GET /api/alternatives?formationId=...&latitude=...&longitude=...` - Alternatives pour une formation

### Aides à la mobilité

- `GET /api/aides-mobilite` - Liste des aides à la mobilité
- `GET /api/aides-mobilite?type=Pass Mobilité` - Filtrer par type

### Géocodage

- `GET /api/geocode?adresse=...` - Géocoder une adresse
- `GET /api/reverse-geocode?latitude=...&longitude=...` - Reverse géocodage

### Administration

- `POST /api/admin/import/file?cheminFichier=...` - Importer des données depuis un fichier JSON/GeoJSON
- `GET /api/admin/import/status` - Statut de l'import

Documentation Swagger : `http://localhost:8081/swagger-ui.html`

## 📊 Import de données

### Import depuis l'annuaire de l'éducation

```bash
curl -X POST "http://localhost:8081/api/admin/import/file?cheminFichier=fr-en-annuaire-education.json"
```

**Formats supportés :**

- `fr-en-annuaire-education.json` - Format JSON simple
- `fr-en-annuaire-education.geojson` - Format GeoJSON

**Filtrage automatique :**

- ✅ Établissements avec voie professionnelle
- ✅ Établissements avec apprentissage
- ✅ GRETA (formation continue)
- ✅ CFA, Lycées professionnels, Lycées des métiers

### Migration V5 - Filtrage Normandie

La migration `V5__Filtrer_normandie.sql` s'exécute automatiquement au démarrage de l'application et filtre les données pour ne conserver que les centres de formation et formations situés en Normandie.

**Départements conservés :**

- **14** = Calvados
- **27** = Eure
- **50** = Manche
- **61** = Orne
- **76** = Seine-Maritime

**Fonctionnement :**

1. Extraction du code postal depuis l'adresse des centres de formation
2. Suppression des formations rattachées aux centres hors Normandie
3. Suppression des centres de formation hors Normandie
4. Les aides à la mobilité ne sont pas affectées (déjà filtrées pour la Normandie)

Cette migration garantit que l'application ne retourne que des données pertinentes pour les utilisateurs normands.

## 🔧 Dépannage

### Erreur de connexion à PostgreSQL

```bash
sudo systemctl start postgresql
sudo systemctl status postgresql
```

### Fichier introuvable lors de l'import

Utiliser le chemin absolu :

```bash
curl -X POST "http://localhost:8081/api/admin/import/file?cheminFichier=/chemin/absolu/vers/fichier.json"
```

### Fichier trop volumineux (OutOfMemoryError)

Augmenter la mémoire JVM :

```bash
./gradlew bootRun -Dorg.gradle.jvmargs="-Xmx2g"
```

### Vérifier la base de données

```bash
psql -U formaroute -d formaroute -c "SELECT COUNT(*) FROM centres_formation;"
psql -U formaroute -d formaroute -c "SELECT COUNT(*) FROM formations;"
```

## 👥 Équipe

- Hassan TOUAYOUCH
- Amine SAIDI
- Mohamed EL BOUKHIARI

---
