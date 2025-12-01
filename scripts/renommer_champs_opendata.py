#!/usr/bin/env python3
"""
Script utilitaire pour adapter rapidement un fichier JSON OpenData
aux noms de colonnes attendus par OpenDataImportService / OpenDataFields.

Usage :
    python3 scripts/renommer_champs_opendata.py input.json output.json

Principe :
    - Lit un JSON :
        * soit un tableau d'objets : [ { ... }, { ... }, ... ]
        * soit un objet avec "records": [ { ... }, ... ]
    - Renomme les clés en fonction de COLUMN_MAPPING
    - Écrit un nouveau fichier JSON prêt à être importé via :
        POST /api/admin/import/file?cheminFichier=output.json
"""

import json
import sys
from pathlib import Path
from typing import Any, Dict


# Mapping : anciens noms de colonnes -> noms attendus par OpenDataImportService
# Tu peux l'enrichir facilement si tu découvres d'autres variations.
COLUMN_MAPPING: Dict[str, str] = {
    # Identité établissement / centre
    "nom_etab": "nom_etablissement",
    "nomEtablissement": "nom_etablissement",
    "etab_nom": "nom_etablissement",
    "etablissement_nom": "nom_etablissement",
    "centre_nom": "nom_centre",
    "nomCentre": "nom_centre",

    # Localisation
    "city": "ville",
    "ville_libelle": "ville",
    "commune_libelle": "commune",
    "communeNom": "commune",
    "cp": "code_postal",
    "codePostal": "code_postal",
    "cp_etab": "code_postal",
    "adresse1": "adresse_1",
    "adresse_1": "adresse_1",
    "adresse2": "adresse_2",
    "adresse_2": "adresse_2",
    "adresse3": "adresse_3",
    "adresse_3": "adresse_3",
    "adresseComplete": "adresse_complete",
    "adresse_complete": "adresse_complete",

    # Coordonnées géographiques
    "lat": "latitude",
    "Latitude": "latitude",
    "y": "latitude",
    "lng": "longitude",
    "lon": "longitude",
    "Long": "longitude",
    "x": "longitude",

    # Contact
    "tel": "telephone",
    "phone": "telephone",
    "numero_telephone": "telephone",
    "courriel": "email",
    "mail": "email",
    "web": "site_web",
    "url": "site_web",
    "website": "site_web",

    # Formation : intitulé / domaine / niveau
    "nom_formation": "intitule",
    "titre_formation": "intitule",
    "libelle_formation": "intitule",
    "intituleFormation": "intitule_formation",
    "formation_titre": "intitule",

    "secteur": "domaine",
    "secteur_activite": "domaine",
    "famille_formation": "domaine",

    "niveau_formation": "niveau",
    "niveauFormation": "niveau_formation",
    "niveau_diplome": "niveau",
    "niveauDiplome": "niveau",

    # Modalité / distanciel
    "mode": "modalite",
    "mode_formation": "modalite",
    "type_formation": "modalite",
    "presentiel_flag": "presentiel",
    "distanciel_flag": "distanciel",
    "hybride_flag": "hybride",
    "taux_distanciel": "pourcentage_distanciel",
    "pourcentageDistanciel": "pourcentage_distanciel",

    # Description / durée
    "descriptif": "description",
    "resume": "description",
    "description_courte": "description",
    "duree_formation": "duree",
    "dureeFormation": "duree_formation",
    "duree_mois": "duree",
}


def rename_object(obj: Any) -> Any:
    """Renomme les clés d'un objet JSON (dict) selon COLUMN_MAPPING."""
    if not isinstance(obj, dict):
        return obj

    new_obj: Dict[str, Any] = {}
    for key, value in obj.items():
        new_key = COLUMN_MAPPING.get(key, key)
        new_obj[new_key] = value
    return new_obj


def transform_data(data: Any) -> Any:
    """
    Applique le renommage :
      - Tableau -> on renomme chaque objet
      - Objet avec 'records' -> on renomme chaque record
      - Objet simple -> on renomme directement
    """
    if isinstance(data, list):
        return [rename_object(o) for o in data]

    if isinstance(data, dict):
        # Cas CKAN / datastore_search : records dans "result.records"
        if "result" in data and isinstance(data["result"], dict) and "records" in data["result"]:
            result = data["result"]
            if isinstance(result["records"], list):
                result["records"] = [rename_object(o) for o in result["records"]]
            data["result"] = result
            return data

        # Cas générique : "records" à la racine
        if "records" in data and isinstance(data["records"], list):
            data["records"] = [rename_object(o) for o in data["records"]]
            return data

        # Sinon : on considère que c'est un enregistrement unique
        return rename_object(data)

    # Tout autre type : on laisse tel quel
    return data


def main(input_path: str, output_path: str) -> None:
    input_file = Path(input_path)
    if not input_file.exists():
        print(f"❌ Fichier d'entrée introuvable : {input_file}")
        sys.exit(1)

    try:
        raw = input_file.read_text(encoding="utf-8")
        data = json.loads(raw)
    except Exception as e:
        print(f"❌ Erreur lors de la lecture ou du parsing JSON : {e}")
        sys.exit(1)

    transformed = transform_data(data)

    output_file = Path(output_path)
    output_file.write_text(
        json.dumps(transformed, ensure_ascii=False, indent=2),
        encoding="utf-8",
    )

    print(f"✅ Fichier transformé écrit dans : {output_file}")


if __name__ == "__main__":
    if len(sys.argv) != 3:
        print("Usage : python3 scripts/renommer_champs_opendata.py input.json output.json")
        sys.exit(1)

    main(sys.argv[1], sys.argv[2])


