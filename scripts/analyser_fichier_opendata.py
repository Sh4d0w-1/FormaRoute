#!/usr/bin/env python3
"""
Script pour analyser un fichier JSON Open Data téléchargé
Usage: python3 analyser_fichier_opendata.py chemin/vers/fichier.json
"""

import sys
import json
import os

def analyser_fichier(filepath):
    """Analyse un fichier JSON Open Data"""
    print(f"📄 Analyse du fichier: {filepath}")
    print("=" * 60)
    print()
    
    if not os.path.exists(filepath):
        print(f"❌ Erreur: Le fichier {filepath} n'existe pas")
        return
    
    try:
        with open(filepath, 'r', encoding='utf-8') as f:
            data = json.load(f)
    except json.JSONDecodeError as e:
        print(f"❌ Erreur: Le fichier n'est pas un JSON valide: {e}")
        return
    except Exception as e:
        print(f"❌ Erreur lors de la lecture: {e}")
        return
    
    # Vérifier si c'est un dataset CKAN
    if 'id' in data and 'resources' in data:
        print("✅ Format détecté: Dataset CKAN")
        print()
        
        dataset_id = data.get('id', 'N/A')
        title = data.get('title', 'Sans titre')
        
        print(f"📦 Dataset: {title}")
        print(f"   ID: {dataset_id}")
        print()
        
        resources = data.get('resources', [])
        print(f"📋 Nombre de ressources: {len(resources)}")
        print()
        
        for idx, resource in enumerate(resources, 1):
            resource_id = resource.get('id', 'N/A')
            format_type = resource.get('format', 'N/A')
            datastore_active = resource.get('datastore_active', False)
            url = resource.get('url', 'N/A')
            
            print(f"[{idx}] Ressource:")
            print(f"    ID: {resource_id}")
            print(f"    Format: {format_type}")
            print(f"    Datastore active: {datastore_active}")
            print(f"    URL: {url}")
            
            if datastore_active and format_type.upper() in ['JSON', 'CSV', 'XLSX', 'XLS']:
                print(f"    ✅ RESSOURCE STRUCTURÉE TROUVÉE!")
                print(f"    💡 Pour utiliser cette ressource:")
                print(f"       opendata.api.url: https://datanormandie.fr/api/3/action/datastore_search?resource_id={resource_id}&limit=1000")
            elif format_type.upper() == 'PDF':
                print(f"    ⚠️  Format PDF - pas de données structurées")
            else:
                print(f"    ⚠️  Format non structuré ou datastore inactive")
            print()
    
    # Vérifier si c'est une réponse datastore_search (données réelles)
    elif 'success' in data and 'result' in data:
        print("✅ Format détecté: Réponse datastore_search (données réelles)")
        print()
        
        result = data.get('result', {})
        total = result.get('total', 0)
        records = result.get('records', [])
        fields = result.get('fields', [])
        
        print(f"📊 Total d'enregistrements: {total}")
        print(f"📄 Enregistrements dans le fichier: {len(records)}")
        print()
        
        if fields:
            print("📝 Champs disponibles:")
            for field in fields:
                field_id = field.get('id', 'N/A')
                field_type = field.get('type', 'N/A')
                print(f"   - {field_id} ({field_type})")
            print()
        
        if records:
            print("📄 Exemple de données (3 premiers enregistrements):")
            for i, record in enumerate(records[:3], 1):
                print(f"\n   [{i}] Enregistrement:")
                for key, value in list(record.items())[:10]:
                    if value is not None:
                        print(f"       {key}: {value}")
            print()
        
        print("💡 Ce fichier contient les données réelles!")
        print("   Vous pouvez:")
        print("   1. Le placer dans src/main/resources/data/")
        print("   2. Adapter OpenDataImportService pour le lire directement")
    
    # Vérifier si c'est un tableau de données simple
    elif isinstance(data, list) and len(data) > 0:
        print("✅ Format détecté: Tableau de données")
        print()
        print(f"📊 Nombre d'enregistrements: {len(data)}")
        print()
        
        if len(data) > 0:
            first_record = data[0]
            print("📝 Champs disponibles:")
            for key in first_record.keys():
                print(f"   - {key}")
            print()
            
            print("📄 Exemple de données (premier enregistrement):")
            for key, value in list(first_record.items())[:10]:
                if value is not None:
                    print(f"   {key}: {value}")
            print()
        
        print("💡 Ce fichier contient les données réelles!")
        print("   Vous pouvez l'adapter pour l'import")
    
    else:
        print("⚠️  Format non reconnu")
        print("📋 Structure du fichier:")
        print(f"   Type: {type(data)}")
        if isinstance(data, dict):
            print(f"   Clés principales: {', '.join(list(data.keys())[:10])}")
        print()
        print("💡 Affichez le contenu complet pour comprendre la structure")

if __name__ == "__main__":
    if len(sys.argv) < 2:
        print("Usage: python3 analyser_fichier_opendata.py chemin/vers/fichier.json")
        print()
        print("Exemple:")
        print("  python3 analyser_fichier_opendata.py ~/Downloads/dataset.json")
        sys.exit(1)
    
    analyser_fichier(sys.argv[1])

