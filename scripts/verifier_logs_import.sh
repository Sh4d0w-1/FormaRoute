#!/bin/bash
# Script pour vérifier les logs de l'application et diagnostiquer les erreurs d'import

echo "🔍 Vérification des logs de l'application"
echo "========================================"
echo ""

# Chercher les logs récents d'erreur
echo "📋 Dernières erreurs dans les logs:"
echo ""

# Si l'application tourne dans un terminal, les logs sont là
# Sinon, chercher dans les fichiers de log Spring Boot
if [ -f "logs/spring.log" ]; then
    tail -50 logs/spring.log | grep -i "error\|exception\|failed" | tail -20
elif [ -f "application.log" ]; then
    tail -50 application.log | grep -i "error\|exception\|failed" | tail -20
else
    echo "⚠️  Aucun fichier de log trouvé"
    echo "   Les logs sont probablement dans le terminal où vous avez lancé ./gradlew bootRun"
    echo ""
    echo "💡 Pour voir les logs en temps réel, regardez le terminal où l'application tourne"
fi

echo ""
echo "🔧 Vérifications à faire:"
echo "   1. Vérifier que PostgreSQL est démarré: sudo service postgresql status"
echo "   2. Vérifier que la base de données existe: psql -U formaroute -d formaroute -c 'SELECT COUNT(*) FROM centres_formation;'"
echo "   3. Vérifier que les migrations Flyway ont été exécutées: psql -U formaroute -d formaroute -c 'SELECT * FROM flyway_schema_history;'"
echo "   4. Vérifier la taille du fichier JSON: ls -lh fr-en-annuaire-education.json"
echo "   5. Vérifier la mémoire disponible: free -h"
echo ""

