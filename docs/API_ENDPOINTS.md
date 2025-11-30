# API REST FormaRoute - Liste des endpoints

## Base URL
```
http://localhost:8081/api
```

## Endpoints disponibles

### 1. Formations

#### `GET /api/formations`
Recherche des formations par mot-clé, domaine, niveau.

**Paramètres :**
- `keyword` (requis) : Mot-clé de recherche

**Exemple :**
```bash
curl "http://localhost:8081/api/formations?keyword=cuisine"
```

**Réponse :** Liste de `FormationDTO` avec les aides à la mobilité incluses

---

#### `GET /api/formations/proches`
Trouve les formations proches d'une localisation.

**Paramètres :**
- `latitude` (requis) : Latitude du point de départ
- `longitude` (requis) : Longitude du point de départ
- `keyword` (optionnel) : Mot-clé de recherche
- `radius` (optionnel, défaut: 50) : Rayon de recherche en km

**Exemple :**
```bash
curl "http://localhost:8081/api/formations/proches?latitude=49.1828&longitude=-0.3707&keyword=cuisine&radius=30"
```

---

#### `GET /api/alternatives`
Trouve des alternatives pour une formation donnée.

**Paramètres :**
- `formationId` (requis) : ID de la formation
- `latitude` (optionnel) : Latitude pour calculer la distance
- `longitude` (optionnel) : Longitude pour calculer la distance

**Exemple :**
```bash
curl "http://localhost:8081/api/alternatives?formationId=1&latitude=49.1828&longitude=-0.3707"
```

---

### 2. Aides à la mobilité ⭐ NOUVEAU

#### `GET /api/aides-mobilite`
Récupère toutes les aides à la mobilité disponibles pour la Normandie.

**Paramètres (optionnels) :**
- `region` : Filtrer par région (ex: "Normandie")
- `type` : Filtrer par type (ex: "Pass Mobilité", "Aide Apprenti", "Dispositif Régional")

**Exemple :**
```bash
# Toutes les aides
curl "http://localhost:8081/api/aides-mobilite"

# Filtrer par type
curl "http://localhost:8081/api/aides-mobilite?type=Pass Mobilité"
```

**Réponse JSON :**
```json
[
  {
    "id": 1,
    "nom": "Pass Mobilité - Région Normandie",
    "description": "Dispositif d'aide à la mobilité pour les jeunes et demandeurs d'emploi en Normandie...",
    "url": "https://www.normandie.fr/pass-mobilite",
    "type": "Pass Mobilité",
    "region": "Normandie",
    "actif": true,
    "ordreAffichage": 1
  },
  {
    "id": 2,
    "nom": "Aide à la mobilité des apprentis",
    ...
  }
  // ... 3 autres aides
]
```

**Les 5 aides disponibles :**
1. Pass Mobilité - Région Normandie
2. Aide à la mobilité des apprentis
3. Forfait Mobilité Jeunes
4. Aide au Permis de Conduire
5. Chèque Mobilité

---

### 3. Géocodage

#### `GET /api/geocode`
Géocode une adresse (adresse → coordonnées GPS).

**Paramètres :**
- `adresse` (requis) : Adresse à géocoder

**Exemple :**
```bash
curl "http://localhost:8081/api/geocode?adresse=Caen, Normandie"
```

---

#### `GET /api/reverse-geocode`
Reverse géocodage (coordonnées GPS → adresse).

**Paramètres :**
- `latitude` (requis) : Latitude
- `longitude` (requis) : Longitude

**Exemple :**
```bash
curl "http://localhost:8081/api/reverse-geocode?latitude=49.1828&longitude=-0.3707"
```

---

### 4. Administration (Import)

#### `POST /api/admin/import`
Déclenche l'import depuis l'API Open Data (si configurée).

**Exemple :**
```bash
curl -X POST "http://localhost:8081/api/admin/import"
```

---

#### `POST /api/admin/import/file`
Déclenche l'import depuis un fichier local (JSON ou GeoJSON).

**Paramètres :**
- `cheminFichier` (requis) : Chemin vers le fichier (relatif ou absolu)

**Exemple :**
```bash
curl -X POST "http://localhost:8081/api/admin/import/file?cheminFichier=fr-en-annuaire-education.json"
```

---

#### `GET /api/admin/import/status`
Vérifie le statut de l'import.

**Exemple :**
```bash
curl "http://localhost:8081/api/admin/import/status"
```

---

## Intégration des aides dans les formations

**Important :** Les formations retournées par `/api/formations` et `/api/formations/proches` incluent automatiquement les aides à la mobilité dans le champ `aidesMobilite`.

**Exemple de réponse `FormationDTO` :**
```json
{
  "id": 1,
  "intitule": "CAP Cuisine",
  "domaine": "Restaurant - Hôtellerie",
  "niveau": "CAP",
  "centreNom": "CFA de Flers",
  "distance": 25.5,
  "tempsTrajetVoiture": 35,
  "transportPublic": false,
  "aidesMobilite": [
    {
      "id": 1,
      "nom": "Pass Mobilité - Région Normandie",
      "url": "https://www.normandie.fr/pass-mobilite",
      ...
    },
    ...
  ]
}
```

---

## Documentation Swagger (si activé)

Si Swagger est configuré, accédez à :
```
http://localhost:8081/swagger-ui.html
```

