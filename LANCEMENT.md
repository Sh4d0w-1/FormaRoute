# 📘 FormaRoute – Plateforme de Formation Accessible en Normandie

FormaRoute est une application web permettant aux habitants des zones rurales normandes de trouver des formations professionnelles réellement accessibles, en tenant compte de leur localisation, des centres disponibles, des modalités, et des aides à la mobilité.

L’application se compose :

- d’un **backend** en Spring Boot (Java 17 + PostgreSQL + Flyway)
- d’un **frontend** en JavaScript (Vite/React ou équivalent)
- d’une **base de données** reconstruite automatiquement via Flyway

---

# 🚀 1. Prérequis

Assurez-vous d’avoir installé sur votre machine :

- **Java 17**
- **PostgreSQL 14+**
- **Node.js 16+ et npm**
- **Git**
- **Linux / macOS / WSL recommandé**

---

# 🗄️ 2. Configuration de la base de données

### Démarrer PostgreSQL

```bash
sudo systemctl start postgresql
```

Créer la base propre
sudo -u postgres psql
\c postgres
DROP DATABASE IF EXISTS formaroute;
CREATE DATABASE formaroute OWNER formaroute;
\q

Aucune autre action requise :
👉 Le backend reconstruira le schéma et insérera les données grâce à Flyway.

⚙️ 3. Lancer le Backend (Spring Boot)

Dans le dossier backend/ :

./gradlew clean bootRun

Le backend démarre sur :

http://localhost:8081

Flyway exécute automatiquement :

V1\_\_Initial_schema.sql

V2\_\_Import_centres_formation.sql

V3\_\_Import_formations.sql

V4\_\_Import_aides_mobilite.sql

Vérifier que la base est bien peuplée
psql -U formaroute -d formaroute -h localhost
formaroute=> \dt;
formaroute=> SELECT COUNT(_) FROM formations;
formaroute=> SELECT COUNT(_) FROM aides_mobilite;

🎨 4. Lancer le Frontend

Dans le dossier frontend/ :

Installer les dépendances (première fois uniquement)
npm install

Démarrer le frontend
npm run dev

Il tourne en général sur :

http://localhost:5173

🔗 5. Connexion Backend ↔ Frontend

Dans le frontend, créez un fichier .env.development (ou .env.local) :

VITE_API_URL=http://localhost:8081/api

ou pour CRA :

REACT_APP_API_URL=http://localhost:8081/api

🧪 6. Tester l'application

Backend :

http://localhost:8081/api/formations?keyword=cuisine

Frontend :

http://localhost:5173

🧰 7. Routine de développement

À chaque session de développement :

# Terminal 1

cd backend
./gradlew bootRun

# Terminal 2

cd frontend
npm run dev

🧼 8. Script automatique (start-dev.sh)

Pour lancer backend + frontend automatiquement :

chmod +x start-dev.sh
./start-dev.sh

📦 9. Structure du projet
formaroute/
│
├── backend/
│ ├── src/
│ ├── build.gradle
│ └── ...
│
├── frontend/
│ ├── src/
│ ├── package.json
│ └── ...
│
└── README.md

👥 10. Contributeurs

Équipe FormaRoute – Projet Normandie Compétences

Backend : Java / Spring Boot / PostgreSQL / Flyway

Frontend : React / Vite (ou framework équivalent)

✔️ 11. Licence

Projet interne – reproduction interdite sans accord de l’équipe FormaRoute.
