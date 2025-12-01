#!/usr/bin/env python3
"""
Script pour importer les données LHEO (XML) dans PostgreSQL.
LHEO contient des intitulés de formations précis, contrairement à l'annuaire de l'éducation.

Usage:
    python3 scripts/importer_lheo_xml.py DataBrut/lheo_action_Normandie.xml
"""

import sys
import xml.etree.ElementTree as ET
from pathlib import Path
from typing import Any, Dict, List, Optional, Tuple

try:
    import psycopg2
except ImportError:
    print("❌ psycopg2 n'est pas installé. Installez-le avec :")
    print("   pip install psycopg2-binary")
    sys.exit(1)


# Configuration PostgreSQL
DB_CONFIG = {
    "host": "localhost",
    "port": 5432,
    "database": "formaroute",
    "user": "formaroute",
    "password": "formaroute",
}

# Namespace XML LHEO
NS = {"lheo": "http://lheo.gouv.fr/2.3"}


def nettoyer_texte(texte: Optional[str]) -> Optional[str]:
    """Nettoie un texte."""
    if not texte:
        return None
    nettoye = str(texte).strip()
    return nettoye if nettoye else None


def extraire_texte(element, xpath: str, default: Optional[str] = None) -> Optional[str]:
    """Extrait le texte d'un élément XML."""
    found = element.find(xpath, NS)
    if found is not None and found.text:
        return nettoyer_texte(found.text)
    return default


def determiner_domaine(code_formacode: Optional[str], intitule: Optional[str]) -> str:
    """Détermine le domaine depuis le code FORMACODE ou l'intitulé."""
    if not intitule:
        return "Formation professionnelle"
    
    intitule_lower = intitule.lower()
    
    # Mapping basé sur les mots-clés dans l'intitulé
    if any(kw in intitule_lower for kw in ["cuisine", "restaurant", "hôtel", "hotel", "boulanger", "pâtissier"]):
        return "Restaurant - Hôtellerie"
    elif any(kw in intitule_lower for kw in ["mécanique", "mecanique", "automobile", "moto"]):
        return "Mécanique"
    elif any(kw in intitule_lower for kw in ["électricité", "electricite", "électricien", "electrotechnique"]):
        return "Électricité"
    elif any(kw in intitule_lower for kw in ["coiffure", "esthétique", "esthetique", "beauté"]):
        return "Coiffure - Esthétique"
    elif any(kw in intitule_lower for kw in ["bâtiment", "batiment", "construction", "maçon", "plomberie"]):
        return "Bâtiment - Construction"
    elif any(kw in intitule_lower for kw in ["commerce", "vente", "commercial"]):
        return "Commerce - Vente"
    elif any(kw in intitule_lower for kw in ["informatique", "numérique", "numerique", "développement", "web"]):
        return "Informatique - Numérique"
    elif any(kw in intitule_lower for kw in ["santé", "sante", "social", "soin", "aide"]):
        return "Santé - Social"
    elif any(kw in intitule_lower for kw in ["agriculture", "agro", "élevage", "elevage"]):
        return "Agriculture - Agroalimentaire"
    
    return "Formation professionnelle"


def determiner_niveau(code_niveau_sortie: Optional[str], intitule: Optional[str]) -> str:
    """Détermine le niveau de formation."""
    if not intitule:
        return "Formation professionnelle"
    
    intitule_lower = intitule.lower()
    
    # Mapping basé sur les mots-clés
    if "cap" in intitule_lower:
        return "CAP"
    elif "bac pro" in intitule_lower or "baccalauréat professionnel" in intitule_lower:
        return "Bac Pro"
    elif "bts" in intitule_lower or "brevet de technicien supérieur" in intitule_lower:
        return "BTS"
    elif "bachelor" in intitule_lower:
        return "Bachelor"
    elif "licence" in intitule_lower:
        return "Licence"
    elif "master" in intitule_lower:
        return "Master"
    elif "titre pro" in intitule_lower or "titre professionnel" in intitule_lower:
        return "Titre Pro"
    elif "2de" in intitule_lower or "seconde" in intitule_lower:
        return "Seconde"
    elif "1ère" in intitule_lower or "première" in intitule_lower:
        return "Première"
    elif "terminale" in intitule_lower:
        return "Terminale"
    
    return "Formation professionnelle"


def importer_lheo(fichier: Path) -> Tuple[int, int]:
    """
    Importe les données LHEO depuis un fichier XML dans PostgreSQL.
    Retourne (centres_crees, formations_crees).
    """
    print(f"📄 Lecture du fichier LHEO : {fichier}")
    
    try:
        tree = ET.parse(fichier)
        root = tree.getroot()
    except Exception as e:
        print(f"❌ Erreur lors de la lecture du XML : {e}")
        sys.exit(1)
    
    # Trouver toutes les formations
    formations_xml = root.findall(".//lheo:formation", NS)
    print(f"📊 {len(formations_xml)} formations trouvées dans le fichier")
    
    if not formations_xml:
        print("⚠️  Aucune formation trouvée")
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
        for idx, formation_xml in enumerate(formations_xml, 1):
            try:
                # Extraire l'intitulé de la formation
                intitule = extraire_texte(formation_xml, ".//lheo:intitule-formation")
                if not intitule:
                    continue
                
                # Extraire le domaine
                code_formacode = extraire_texte(formation_xml, ".//lheo:code-FORMACODE[@tag='principal']")
                domaine = determiner_domaine(code_formacode, intitule)
                
                # Extraire le niveau
                code_niveau_sortie = extraire_texte(formation_xml, ".//lheo:code-niveau-sortie")
                niveau = determiner_niveau(code_niveau_sortie, intitule)
                
                # Extraire la description
                objectif = extraire_texte(formation_xml, ".//lheo:objectif-formation")
                description = objectif[:500] if objectif else None  # Limiter à 500 caractères
                
                # Extraire la durée
                duree = extraire_texte(formation_xml, ".//lheo:duree-indicative")
                
                # Extraire les informations du centre (depuis contact-formation ou lieu-de-formation)
                coordonnees = formation_xml.find(".//lheo:contact-formation/lheo:coordonnees", NS)
                if coordonnees is None:
                    coordonnees = formation_xml.find(".//lheo:lieu-de-formation/lheo:coordonnees", NS)
                
                if coordonnees is None:
                    continue
                
                adresse_elem = coordonnees.find(".//lheo:adresse", NS)
                if adresse_elem is None:
                    continue
                
                # Nom du centre
                denomination = extraire_texte(adresse_elem, ".//lheo:denomination")
                if not denomination:
                    continue
                
                # Ville
                ville = extraire_texte(adresse_elem, ".//lheo:ville")
                if not ville:
                    ville = "Non spécifié"
                
                # Adresse complète
                ligne = extraire_texte(adresse_elem, ".//lheo:ligne")
                codepostal = extraire_texte(adresse_elem, ".//lheo:codepostal")
                adresse_complete = f"{ligne}, {codepostal} {ville}" if ligne else f"{codepostal} {ville}" if codepostal else None
                
                # Téléphone
                telephone = extraire_texte(coordonnees, ".//lheo:telfixe/lheo:numtel")
                
                # Site web
                site_web = extraire_texte(coordonnees, ".//lheo:web/lheo:urlweb")
                
                # Coordonnées GPS
                geoloc = adresse_elem.find(".//lheo:geolocalisation", NS)
                latitude = 49.1828  # Caen par défaut
                longitude = -0.3707
                if geoloc is not None:
                    lat_str = extraire_texte(geoloc, ".//lheo:latitude")
                    lon_str = extraire_texte(geoloc, ".//lheo:longitude")
                    if lat_str and lon_str:
                        try:
                            latitude = float(lat_str)
                            longitude = float(lon_str)
                        except ValueError:
                            pass
                
                # Modalité (depuis rythme-formation)
                rythme = extraire_texte(formation_xml, ".//lheo:rythme-formation")
                modalite = "Présentiel"
                if rythme and "alternance" in rythme.lower():
                    modalite = "Alternance"
                elif rythme and "distanciel" in rythme.lower():
                    modalite = "Distanciel"
                
                # Vérifier si le centre existe déjà
                cur.execute(
                    "SELECT id FROM centres_formation WHERE nom = %s AND ville = %s",
                    (denomination, ville),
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
                        (denomination, ville, latitude, longitude, adresse_complete, telephone, None),
                    )
                    centre_id = cur.fetchone()[0]
                    centres_crees += 1
                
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
                        (intitule, domaine, niveau, centre_id, modalite, 0, description, duree),
                    )
                    formations_crees += 1
                
                if idx % 1000 == 0:
                    conn.commit()
                    print(f"   Progression: {idx}/{len(formations_xml)} traités, {centres_crees} centres, {formations_crees} formations")
            
            except Exception as e:
                erreurs += 1
                if erreurs <= 10:
                    print(f"   ⚠️  Erreur sur la formation {idx}: {e}")
        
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
        print("Usage: python3 scripts/importer_lheo_xml.py <fichier.xml>")
        print("\nExemple:")
        print("  python3 scripts/importer_lheo_xml.py DataBrut/lheo_action_Normandie.xml")
        sys.exit(1)
    
    fichier = Path(sys.argv[1])
    if not fichier.exists():
        print(f"❌ Fichier introuvable : {fichier}")
        sys.exit(1)
    
    print("🚀 Import LHEO dans PostgreSQL")
    print("=" * 60)
    centres, formations = importer_lheo(fichier)
    print("=" * 60)
    print(f"✨ Résultat final : {centres} centres, {formations} formations")


if __name__ == "__main__":
    main()

