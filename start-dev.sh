#!/bin/bash

echo "==============================================="
echo " 🚀 Lancement complet de FormaRoute (dev)      "
echo " - PostgreSQL                                   "
echo " - Base formaroute (user + DB)                 "
echo " - Backend Spring Boot (depuis la racine)      "
echo " - Frontend (frontend/)                        "
echo "==============================================="
echo ""

### 1) Vérifier psql
if ! command -v psql >/dev/null 2>&1; then
  echo "❌ psql n'est pas installé ou pas dans le PATH."
  exit 1
fi

### 2) Démarrer PostgreSQL
if command -v systemctl >/dev/null 2>&1; then
  echo "🔧 Démarrage du service PostgreSQL..."
  sudo systemctl start postgresql || {
    echo "❌ Impossible de démarrer PostgreSQL avec systemctl."
    exit 1
  }
else
  echo "⚠️ systemctl introuvable, je suppose que PostgreSQL tourne déjà."
fi

echo ""
echo "🗄️  Préparation de l'utilisateur et de la base 'formaroute'..."

### 3) Créer le user + DB
sudo -u postgres psql <<'EOF'
DO $$
BEGIN
   IF NOT EXISTS (SELECT FROM pg_roles WHERE rolname = 'formaroute') THEN
      RAISE NOTICE 'Role formaroute inexistant, création...';
      CREATE ROLE formaroute LOGIN PASSWORD 'formaroute';
   ELSE
      RAISE NOTICE 'Role formaroute déjà existant, ok.';
   END IF;
END $$;

DROP DATABASE IF EXISTS formaroute;
CREATE DATABASE formaroute OWNER formaroute;
EOF

echo "✅ Base 'formaroute' prête (user: formaroute / pass: formaroute)"
echo ""

### 4) Vérifier qu'on est bien dans le backend
if [ ! -f "build.gradle" ] && [ ! -f "build.gradle.kts" ]; then
  echo "❌ build.gradle introuvable ici. Lance ce script à la racine du backend."
  exit 1
fi

if [ ! -d "src/main" ]; then
  echo "❌ src/main introuvable. Mauvais dossier."
  exit 1
fi

### 5) Lancer le backend
echo "🔧 Lancement du backend (Spring Boot)..."
(
  ./gradlew bootRun
) &
BACKEND_PID=$!

### 6) Lancer le frontend
if [ ! -d "frontend" ]; then
  echo "❌ Dossier 'frontend' introuvable."
  exit 1
fi

echo "🎨 Lancement du frontend (npm)..."
(
  cd frontend

  # Install deps si première fois
  if [ ! -d "node_modules" ]; then
    echo "📦 Installation des dépendances frontend (npm install)..."
    npm install
  fi

  # Choisir le bon script npm
  if grep -q '"dev"' package.json; then
    echo "▶️ npm run dev"
    npm run dev
  elif grep -q '"start"' package.json; then
    echo "▶️ npm start"
    npm start
  else
    echo "❌ Aucun script 'dev' ou 'start' trouvé dans frontend/package.json."
    echo "   Va voir la section \"scripts\" de package.json et dis-moi comment il s'appelle."
    # On garde le backend vivant, donc on sort juste de ce sous-shell
    exit 1
  fi
) &
FRONTEND_PID=$!

echo ""
echo "==============================================="
echo " ✅ Backend lancé (PID: $BACKEND_PID)"
echo " ✅ Frontend lancé (PID: $FRONTEND_PID, si script trouvé)"
echo ""
echo " 🌐 Backend   : http://localhost:8081"
echo " 🎨 Frontend  : http://localhost:5173 (ou le port affiché par npm)"
echo ""
echo " 🔑 BDD       : postgres://formaroute:formaroute@localhost:5432/formaroute"
echo "==============================================="
echo ""
echo "🛑 CTRL+C pour arrêter les deux services."
echo ""

wait
