#!/usr/bin/env python3
"""
Script pour vérifier que les données affichées dans le frontend
proviennent bien de la base PostgreSQL et non des mocks.
"""

import psycopg2
import json
import sys
from urllib.parse import quote

# Configuration PostgreSQL
DB_CONFIG = {
    'host': 'localhost',
    'port': 5432,
    'database': 'formaroute',
    'user': 'formaroute',
    'password': 'formaroute'
}

def connect_db():
    """Connexion à la base de données"""
    try:
        conn = psycopg2.connect(**DB_CONFIG)
        return conn
    except Exception as e:
        print(f"❌ Erreur de connexion à PostgreSQL: {e}")
        sys.exit(1)

def get_stats_from_db():
    """Récupère les statistiques depuis la base de données"""
    conn = connect_db()
    cur = conn.cursor()
    
    stats = {}
    
    # Nombre total de centres
    cur.execute("SELECT COUNT(*) FROM centres_formation;")
    stats['centres_total'] = cur.fetchone()[0]
    
    # Nombre total de formations
    cur.execute("SELECT COUNT(*) FROM formations;")
    stats['formations_total'] = cur.fetchone()[0]
    
    # Exemples de formations avec leurs intitulés
    cur.execute("""
        SELECT f.id, f.intitule, f.domaine, f.niveau, c.nom, c.ville
        FROM formations f
        JOIN centres_formation c ON f.centre_id = c.id
        ORDER BY f.id
        LIMIT 10;
    """)
    stats['exemples_formations'] = [
        {
            'id': row[0],
            'intitule': row[1],
            'domaine': row[2],
            'niveau': row[3],
            'centre': row[4],
            'ville': row[5]
        }
        for row in cur.fetchall()
    ]
    
    # Formations contenant "mécanique" ou "cuisine"
    cur.execute("""
        SELECT COUNT(*) FROM formations
        WHERE LOWER(intitule) LIKE '%mécanique%'
           OR LOWER(intitule) LIKE '%cuisine%'
           OR LOWER(domaine) LIKE '%mécanique%'
           OR LOWER(domaine) LIKE '%cuisine%';
    """)
    stats['formations_mecanique_cuisine'] = cur.fetchone()[0]
    
    # Villes présentes
    cur.execute("""
        SELECT DISTINCT ville, COUNT(*) as nb_centres
        FROM centres_formation
        GROUP BY ville
        ORDER BY nb_centres DESC
        LIMIT 10;
    """)
    stats['villes'] = [{'ville': row[0], 'nb_centres': row[1]} for row in cur.fetchall()]
    
    cur.close()
    conn.close()
    
    return stats

def print_comparison():
    """Affiche une comparaison entre les données de la base et les mocks"""
    print("=" * 80)
    print("🔍 VÉRIFICATION DES DONNÉES - BASE vs MOCKS")
    print("=" * 80)
    print()
    
    stats = get_stats_from_db()
    
    print("📊 STATISTIQUES DE LA BASE DE DONNÉES:")
    print(f"   • Centres de formation: {stats['centres_total']}")
    print(f"   • Formations: {stats['formations_total']}")
    print(f"   • Formations 'mécanique' ou 'cuisine': {stats['formations_mecanique_cuisine']}")
    print()
    
    print("🏙️  TOP 10 VILLES (par nombre de centres):")
    for ville_info in stats['villes']:
        print(f"   • {ville_info['ville']}: {ville_info['nb_centres']} centre(s)")
    print()
    
    print("📝 EXEMPLES DE FORMATIONS EN BASE (10 premières):")
    for i, formation in enumerate(stats['exemples_formations'], 1):
        print(f"   {i}. [{formation['id']}] {formation['intitule']}")
        print(f"      Domaine: {formation['domaine']} | Niveau: {formation['niveau']}")
        print(f"      Centre: {formation['centre']} ({formation['ville']})")
        print()
    
    print("=" * 80)
    print("✅ COMMENT VÉRIFIER DANS LE FRONTEND:")
    print("=" * 80)
    print()
    print("1. Ouvre ton navigateur sur http://localhost:3000")
    print("2. Ouvre la Console du navigateur (F12 > Console)")
    print("3. Recherche une formation (ex: 'mécanique' ou 'cuisine')")
    print("4. Vérifie dans la console:")
    print("   • Tu NE dois PAS voir: '🔧 Mode mock activé'")
    print("   • Tu dois voir des requêtes vers: http://localhost:8081/api/formations/proches")
    print()
    print("5. Dans l'onglet Network (Réseau) du navigateur:")
    print("   • Filtre par 'XHR' ou 'Fetch'")
    print("   • Tu dois voir des requêtes vers /api/formations/proches")
    print("   • Clique sur une requête et vérifie la réponse JSON")
    print("   • Les intitulés doivent correspondre à ceux listés ci-dessus")
    print()
    print("6. Teste avec ces mots-clés qui devraient matcher tes données:")
    for keyword in ['mécanique', 'cuisine', 'CAP', 'Bac Pro', 'BTS']:
        print(f"   • '{keyword}'")
    print()
    print("=" * 80)
    print("🧪 TEST DIRECT DE L'API:")
    print("=" * 80)
    print()
    print("Pour tester directement l'API (remplace Caen par ta ville):")
    print()
    keyword_encoded = quote("mécanique")
    print(f"curl \"http://localhost:8081/api/formations/proches?latitude=49.1828&longitude=-0.3707&keyword={keyword_encoded}&radius=50\"")
    print()
    print("Tu devrais voir une réponse JSON avec des formations de ta base.")
    print()

if __name__ == '__main__':
    print_comparison()

