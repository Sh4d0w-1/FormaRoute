# Guide d'import depuis l'annuaire de l'éducation

## Fichiers disponibles

Deux fichiers sont disponibles dans le projet :
- `fr-en-annuaire-education.json` : Format JSON simple (68 961 établissements)
- `fr-en-annuaire-education.geojson` : Format GeoJSON avec géométries

## Utilisation

### Via l'API REST

#### Import depuis fichier JSON
```bash
curl -X POST "http://localhost:8081/api/admin/import/file?cheminFichier=fr-en-annuaire-education.json"
```

#### Import depuis fichier GeoJSON
```bash
curl -X POST "http://localhost:8081/api/admin/import/file?cheminFichier=fr-en-annuaire-education.geojson"
```

#### Import depuis chemin absolu (WSL)
```bash
curl -X POST "http://localhost:8081/api/admin/import/file?cheminFichier=/mnt/c/Users/cash/Desktop/FormaRoute/fr-en-annuaire-education.json"
```

### Filtrage automatique

Le service filtre automatiquement les établissements pertinents :
- ✅ Établissements avec voie professionnelle (`voie_professionnelle = Oui`)
- ✅ Établissements avec apprentissage (`apprentissage = Oui`)
- ✅ GRETA (formation continue) (`greta = Oui`)
- ✅ CFA, Lycées professionnels, Lycées des métiers
- ❌ Écoles maternelles, élémentaires, collèges sans formation pro

### Mapping des données

#### Centres de formation
- **Nom** : `nom_etablissement`
- **Ville** : `nom_commune`
- **Adresse** : `adresse_1`, `adresse_2`, `adresse_3` (concaténées)
- **Code postal** : `code_postal`
- **Téléphone** : `telephone`
- **Email** : `mail`
- **Site web** : `web`
- **Coordonnées** : `latitude`, `longitude` (ou géocodage automatique si manquantes)

#### Formations
- **Intitulé** : Basé sur le type d'établissement
- **Domaine** : Déterminé automatiquement depuis le type d'établissement
- **Niveau** : "Formation professionnelle" (générique)
- **Modalité** : "Présentiel" par défaut
- **Description** : Inclut les voies proposées (professionnelle, apprentissage, GRETA)

### Exemple de réponse

```json
{
  "success": true,
  "centresCrees": 1250,
  "formationsCrees": 1250,
  "message": "Import réussi: 1250 centres, 1250 formations (67511 établissements filtrés)"
}
```

## Notes

- Les établissements déjà existants (même nom + même ville) ne sont pas dupliqués
- Les formations déjà existantes (même intitulé + même centre) ne sont pas dupliquées
- Le géocodage automatique est utilisé si les coordonnées GPS sont manquantes
- Les coordonnées par défaut (Caen) sont utilisées si le géocodage échoue

