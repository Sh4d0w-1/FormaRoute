#!/bin/bash
# Script de diagnostic pour vérifier l'état des migrations Flyway

echo "🔍 Diagnostic des migrations Flyway"
echo "===================================="
echo ""

DB_USER="formaroute"
DB_NAME="formaroute"

# Vérifier la connexion
echo "1️⃣  Vérification de la connexion PostgreSQL..."
if ! psql -U "$DB_USER" -d "$DB_NAME" -c "SELECT 1;" > /dev/null 2>&1; then
    echo "❌ Erreur : Impossible de se connecter à PostgreSQL"
    echo "   Vérifiez que PostgreSQL est démarré et que les identifiants sont corrects"
    exit 1
fi
echo "✅ Connexion OK"
echo ""

# Vérifier les tables
echo "2️⃣  Vérification des tables..."
TABLES=$(psql -U "$DB_USER" -d "$DB_NAME" -t -c "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'public' AND table_type = 'BASE TABLE';")
echo "   Tables trouvées : $TABLES"
echo ""

# Vérifier flyway_schema_history
echo "3️⃣  État des migrations Flyway..."
if psql -U "$DB_USER" -d "$DB_NAME" -c "\d flyway_schema_history" > /dev/null 2>&1; then
    echo "✅ Table flyway_schema_history existe"
    echo ""
    echo "   Migrations exécutées :"
    psql -U "$DB_USER" -d "$DB_NAME" -c "SELECT installed_rank, version, description, success FROM flyway_schema_history ORDER BY installed_rank;" 2>/dev/null || echo "   (table vide ou erreur)"
else
    echo "❌ Table flyway_schema_history n'existe pas"
    echo "   → Flyway ne s'est jamais exécuté"
fi
echo ""

# Compter les enregistrements
echo "4️⃣  Nombre d'enregistrements dans les tables..."
echo ""
psql -U "$DB_USER" -d "$DB_NAME" << EOF
SELECT 
    'centres_formation' as table_name, 
    COUNT(*) as count 
FROM centres_formation
UNION ALL
SELECT 
    'formations', 
    COUNT(*) 
FROM formations
UNION ALL
SELECT 
    'aides_mobilite', 
    COUNT(*) 
FROM aides_mobilite;
EOF

echo ""
echo "5️⃣  Vérification des fichiers de migration..."
if [ -f "src/main/resources/db/migration/V2__Import_centres_formation.sql" ]; then
    echo "✅ V2__Import_centres_formation.sql existe"
else
    echo "❌ V2__Import_centres_formation.sql manquant"
fi

if [ -f "src/main/resources/db/migration/V3__Import_formations.sql" ]; then
    echo "✅ V3__Import_formations.sql existe"
else
    echo "❌ V3__Import_formations.sql manquant"
fi

if [ -f "src/main/resources/db/migration/V4__Import_aides_mobilite.sql" ]; then
    echo "✅ V4__Import_aides_mobilite.sql existe"
else
    echo "❌ V4__Import_aides_mobilite.sql manquant"
fi

echo ""
echo "===================================="
echo "✨ Diagnostic terminé"
echo ""
echo "📋 Résultat attendu :"
echo "   - 3 migrations dans flyway_schema_history"
echo "   - centres_formation : 7103 enregistrements"
echo "   - formations : 11727 enregistrements"
echo "   - aides_mobilite : 5 enregistrements"

