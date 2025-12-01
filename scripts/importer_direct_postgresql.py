#!/usr/bin/env python3
"""
Script pour importer directement les données OpenData dans PostgreSQL,
sans passer par l'API Spring Boot.

Usage:
    python3 scripts/importer_direct_postgresql.py DataBrut/import_fr-en-annuaire-education.json

Principe:
    - Lit un fichier JSON/GeoJSON nettoyé
    - Filtre les établissements pertinents (pro, apprentissage, GRETA, CFA, etc.)
    - Nettoie et transforme les données
    - Insère directement dans PostgreSQL (centres_formation + formations)
    - Affiche les statistiques (centres créés, formations créées)
"""

import json
import sys
from pathlib import Path
from typing import Any, Dict, List, Optional, Tuple

try:
    import psycopg2
    from psycopg2.extras import execute_values
except ImportError:
    print("❌ psycopg2 n'est pas installé. Installez-le avec :")
    print("   pip install psycopg2-binary")
    sys.exit(1)


# Configuration PostgreSQL (à adapter si besoin)
DB_CONFIG = {
    "host": "localhost",
    "port": 5432,
    "database": "formaroute",
    "user": "formaroute",
    "password": "formaroute",
}


def est_etablissement_pertinent(record: Dict[str, Any]) -> bool:
    """
    Vérifie si un établissement est pertinent pour l'import
    (formations professionnelles, apprentissage, GRETA, CFA, etc.)
    """
    voie_pro = record.get("voie_professionnelle")
    apprentissage = record.get("apprentissage")
    greta = record.get("greta")
    type_etab = record.get("type_etablissement", "")
    lycee_metiers = record.get("lycee_des_metiers")

    # Voie professionnelle (peut être "Oui", "Non", null, ou 1/0)
    if voie_pro is not None:
        voie_str = str(voie_pro).strip()
        if voie_str.lower() in ("oui", "1", "true", "yes", "o") or voie_pro is True:
            return True

    # Apprentissage (peut être "Oui", "Non", null, ou 1/0)
    if apprentissage is not None:
        app_str = str(apprentissage).strip()
        if app_str.lower() in ("oui", "1", "true", "yes", "o") or apprentissage is True:
            return True

    # GRETA (peut être "Oui", "Non", null, ou 1/0)
    if greta is not None:
        greta_str = str(greta).strip()
        if greta_str.lower() in ("oui", "1", "true", "yes", "o") or greta is True:
            return True

    # Lycée des métiers (peut être "Oui", "Non", null, ou 1/0)
    if lycee_metiers is not None:
        lycee_str = str(lycee_metiers).strip()
        if lycee_str.lower() in ("oui", "1", "true", "yes", "o") or lycee_metiers is True:
            return True

    # Type d'établissement
    type_lower = str(type_etab).lower()
    if any(
        keyword in type_lower
        for keyword in [
            "cfa",
            "lycée professionnel",
            "lycee professionnel",
            "lycée des métiers",
            "lycee des metiers",
            "centre de formation",
            "lycée technologique",
            "lycee technologique",
        ]
    ):
        return True

    return False


def extraire_valeur(record: Dict[str, Any], *keys: str) -> Optional[str]:
    """Récupère une valeur depuis un record avec plusieurs clés possibles."""
    for key in keys:
        value = record.get(key)
        if value is not None and str(value).strip():
            return str(value).strip()
    return None


def nettoyer_texte(texte: Optional[str]) -> Optional[str]:
    """Nettoie un texte (supprime espaces, null, etc.)."""
    if not texte:
        return None
    nettoye = str(texte).strip()
    return nettoye if nettoye else None


def determiner_domaine(type_etab: Optional[str], record: Dict[str, Any]) -> str:
    """Détermine le domaine d'activité depuis le type d'établissement."""
    if not type_etab:
        return "Formation professionnelle"

    type_lower = type_etab.lower()
    if any(kw in type_lower for kw in ["hôtel", "hotel", "restaurant", "cuisine", "boulangerie", "pâtisserie"]):
        return "Restaurant - Hôtellerie"
    elif any(kw in type_lower for kw in ["mécanique", "mecanique", "automobile"]):
        return "Mécanique"
    elif any(kw in type_lower for kw in ["électricité", "electricite", "électricien"]):
        return "Électricité"
    elif any(kw in type_lower for kw in ["coiffure", "esthétique", "esthetique"]):
        return "Coiffure - Esthétique"
    elif any(kw in type_lower for kw in ["bâtiment", "batiment", "construction"]):
        return "Bâtiment - Construction"
    elif any(kw in type_lower for kw in ["commerce", "vente"]):
        return "Commerce - Vente"
    elif any(kw in type_lower for kw in ["informatique", "numérique", "numerique"]):
        return "Informatique - Numérique"

    return "Formation professionnelle"


def determiner_niveau(record: Dict[str, Any]) -> str:
    """Détermine le niveau de formation."""
    # Par défaut, on ne peut pas déterminer précisément depuis l'annuaire
    return "Formation professionnelle"


def charger_donnees(fichier: Path) -> List[Dict[str, Any]]:
    """Charge les données depuis un fichier JSON ou GeoJSON."""
    try:
        contenu = fichier.read_text(encoding="utf-8")
        data = json.loads(contenu)
    except Exception as e:
        print(f"❌ Erreur lors de la lecture du fichier : {e}")
        sys.exit(1)

    records: List[Dict[str, Any]] = []

    if isinstance(data, list):
        records = data
    elif isinstance(data, dict):
        # Format GeoJSON
        if data.get("type") == "FeatureCollection":
            features = data.get("features", [])
            for feature in features:
                props = feature.get("properties", {})
                geometry = feature.get("geometry", {})
                if geometry.get("type") == "Point":
                    coords = geometry.get("coordinates", [])
                    if len(coords) >= 2:
                        props["longitude"] = coords[0]
                        props["latitude"] = coords[1]
                records.append(props)
        # Format CKAN / datastore_search
        elif "result" in data and isinstance(data["result"], dict):
            records = data["result"].get("records", [])
        elif "records" in data:
            records = data["records"]
        else:
            records = [data]

    return records


def importer_donnees(fichier: Path) -> Tuple[int, int]:
    """
    Importe les données depuis un fichier dans PostgreSQL.
    Retourne (centres_crees, formations_crees).
    """
    print(f"📄 Lecture du fichier : {fichier}")
    records = charger_donnees(fichier)
    print(f"📊 {len(records)} enregistrements trouvés dans le fichier")

    # Filtrer les établissements pertinents
    records_pertinents = [r for r in records if est_etablissement_pertinent(r)]
    print(f"✅ {len(records_pertinents)} établissements pertinents (filtrés : {len(records) - len(records_pertinents)})")

    if not records_pertinents:
        print("⚠️  Aucun établissement pertinent trouvé")
        return 0, 0

    # Connexion PostgreSQL
    try:
        conn = psycopg2.connect(**DB_CONFIG)
        conn.autocommit = False
        cur = conn.cursor()
    except Exception as e:
        print(f"❌ Erreur de connexion PostgreSQL : {e}")
        sys.exit(1)

    centres_crees = 0
    formations_crees = 0
    erreurs = 0

    try:
        for idx, record in enumerate(records_pertinents, 1):
            try:
                # Extraire les données du centre
                # Le fichier annuaire utilise "nom_etablissement" et "nom_commune"
                nom_centre = extraire_valeur(
                    record, "nom_etablissement", "nom_centre", "etablissement", "organisme_formation", "nom"
                )
                if not nom_centre:
                    continue

                ville = extraire_valeur(record, "nom_commune", "ville", "commune", "localite")
                if not ville:
                    ville = "Non spécifié"

                # Adresse
                adresse_1 = extraire_valeur(record, "adresse_1", "adresse1")
                adresse_2 = extraire_valeur(record, "adresse_2", "adresse2")
                adresse_3 = extraire_valeur(record, "adresse_3", "adresse3")
                adresse_complete = extraire_valeur(record, "adresse", "adresse_complete", "adresseComplete")
                if not adresse_complete:
                    parts = [p for p in [adresse_1, adresse_2, adresse_3] if p]
                    adresse_complete = " ".join(parts) if parts else None

                telephone = extraire_valeur(record, "telephone", "tel", "phone", "numero_telephone")
                email = extraire_valeur(record, "email", "courriel", "mail")

                # Coordonnées (le fichier annuaire a "latitude" et "longitude" directement)
                lat_str = extraire_valeur(record, "latitude", "lat", "y")
                lon_str = extraire_valeur(record, "longitude", "lon", "lng", "x")
                # Si pas dans les champs directs, chercher dans "position" (GeoJSON style)
                if not lat_str and "position" in record and isinstance(record["position"], dict):
                    lat_str = str(record["position"].get("lat", ""))
                    lon_str = str(record["position"].get("lon", ""))
                latitude = float(lat_str) if lat_str and lat_str != "None" else 49.1828  # Caen par défaut
                longitude = float(lon_str) if lon_str and lon_str != "None" else -0.3707

                # Vérifier si le centre existe déjà
                cur.execute(
                    "SELECT id FROM centres_formation WHERE nom = %s AND ville = %s",
                    (nom_centre, ville),
                )
                existing = cur.fetchone()

                if existing:
                    centre_id = existing[0]
                else:
                    # Créer le centre
                    cur.execute(
                        """
                        INSERT INTO centres_formation (nom, ville, latitude, longitude, adresse, telephone, email)
                        VALUES (%s, %s, %s, %s, %s, %s, %s)
                        RETURNING id
                        """,
                        (nom_centre, ville, latitude, longitude, adresse_complete, telephone, email),
                    )
                    centre_id = cur.fetchone()[0]
                    centres_crees += 1

                # Créer une formation basée sur l'établissement
                type_etab = extraire_valeur(record, "type_etablissement", "type")
                libelle_nature = extraire_valeur(record, "libelle_nature", "nature")
                intitule = extraire_valeur(record, "intitule", "intitule_formation", "titre", "nom_formation")
                if not intitule:
                    # Construire un intitulé depuis le type d'établissement ou la nature
                    if libelle_nature and "PROFESSIONNEL" in libelle_nature.upper():
                        intitule = f"Formation professionnelle - {libelle_nature}"
                    elif type_etab:
                        intitule = f"Formation professionnelle - {type_etab}"
                    else:
                        intitule = f"Formation professionnelle - {nom_centre}"

                domaine = determiner_domaine(type_etab, record)
                niveau = determiner_niveau(record)
                modalite = extraire_valeur(record, "modalite", "modalite_formation") or "Présentiel"

                # Description
                description_parts = []
                if type_etab:
                    description_parts.append(f"Établissement: {type_etab}.")
                if record.get("voie_professionnelle"):
                    description_parts.append("Voie professionnelle proposée.")
                if record.get("apprentissage"):
                    description_parts.append("Formation en apprentissage disponible.")
                if record.get("greta"):
                    description_parts.append("Formation continue (GRETA) disponible.")
                description = " ".join(description_parts) if description_parts else None

                # Vérifier si la formation existe déjà
                cur.execute(
                    "SELECT id FROM formations WHERE intitule = %s AND centre_id = %s",
                    (intitule, centre_id),
                )
                if not cur.fetchone():
                    cur.execute(
                        """
                        INSERT INTO formations (intitule, domaine, niveau, centre_id, modalite, pourcentage_distanciel, description, duree)
                        VALUES (%s, %s, %s, %s, %s, %s, %s, %s)
                        """,
                        (intitule, domaine, niveau, centre_id, modalite, 0, description, None),
                    )
                    formations_crees += 1

                if idx % 1000 == 0:
                    conn.commit()
                    print(f"   Progression: {idx}/{len(records_pertinents)} traités, {centres_crees} centres, {formations_crees} formations")

            except Exception as e:
                erreurs += 1
                if erreurs <= 10:  # Afficher seulement les 10 premières erreurs
                    print(f"   ⚠️  Erreur sur l'enregistrement {idx}: {e}")

        conn.commit()
        print(f"\n✅ Import terminé : {centres_crees} centres créés, {formations_crees} formations créées ({erreurs} erreurs)")

    except Exception as e:
        conn.rollback()
        print(f"❌ Erreur lors de l'import : {e}")
        raise
    finally:
        cur.close()
        conn.close()

    return centres_crees, formations_crees


def main():
    if len(sys.argv) < 2:
        print("Usage: python3 scripts/importer_direct_postgresql.py <fichier.json|geojson>")
        print("\nExemple:")
        print("  python3 scripts/importer_direct_postgresql.py DataBrut/import_fr-en-annuaire-education.json")
        sys.exit(1)

    fichier = Path(sys.argv[1])
    if not fichier.exists():
        print(f"❌ Fichier introuvable : {fichier}")
        sys.exit(1)

    print("🚀 Import direct dans PostgreSQL")
    print("=" * 60)
    centres, formations = importer_donnees(fichier)
    print("=" * 60)
    print(f"✨ Résultat final : {centres} centres, {formations} formations")


if __name__ == "__main__":
    main()

