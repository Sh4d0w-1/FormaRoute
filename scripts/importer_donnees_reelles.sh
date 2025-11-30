#!/bin/bash
# Script pour importer les données réelles depuis l'annuaire de l'éducation

echo "🚀 Import des données réelles depuis l'annuaire de l'éducation"
echo "============================================================"
echo ""

# Vérifier que l'application est démarrée
echo "📡 Vérification que l'application est démarrée..."
if ! curl -s http://localhost:8081/api/aides-mobilite > /dev/null 2>&1; then
    echo "❌ L'application n'est pas démarrée sur le port 8081"
    echo "   Veuillez d'abord lancer: ./gradlew bootRun"
    exit 1
fi

echo "✅ Application détectée"
echo ""

# Chemin du fichier JSON
FICHIER_JSON="fr-en-annuaire-education.json"

if [ ! -f "$FICHIER_JSON" ]; then
    echo "❌ Fichier $FICHIER_JSON introuvable dans le répertoire actuel"
    exit 1
fi

echo "📄 Fichier trouvé: $FICHIER_JSON"
echo ""

# Lancer l'import
echo "🔄 Lancement de l'import..."
echo "   Cela peut prendre plusieurs minutes (68 961 établissements à traiter)..."
echo ""

RESPONSE=$(curl -s -X POST "http://localhost:8081/api/admin/import/file?cheminFichier=$FICHIER_JSON")

echo "📊 Résultat de l'import:"
echo "$RESPONSE" | python3 -m json.tool 2>/dev/null || echo "$RESPONSE"
echo ""

# Vérifier le résultat
if echo "$RESPONSE" | grep -q '"success":true'; then
    echo "✅ Import réussi !"
    echo ""
    echo "📈 Statistiques:"
    echo "$RESPONSE" | python3 -c "import sys, json; d=json.load(sys.stdin); print(f\"   - Centres créés: {d.get('centresCrees', 0)}\"); print(f\"   - Formations créées: {d.get('formationsCrees', 0)}\")" 2>/dev/null || echo "   (voir le message ci-dessus)"
else
    echo "⚠️  L'import a peut-être échoué. Vérifiez les logs de l'application."
fi

echo ""
echo "✨ Terminé !"

