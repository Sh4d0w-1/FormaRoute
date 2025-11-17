# 🐘 Guide de Migration vers PostgreSQL

Ce guide explique comment migrer de H2 (développement) vers PostgreSQL (production).

## 📋 Prérequis

1. PostgreSQL installé (version 12+ recommandée)
2. Accès à une base de données PostgreSQL

## 🚀 Étape 1 : Installer PostgreSQL

### Windows
1. Télécharger PostgreSQL depuis https://www.postgresql.org/download/windows/
2. Installer PostgreSQL
3. Notez le mot de passe du superutilisateur `postgres`

### macOS
```bash
brew install postgresql@14
brew services start postgresql@14
```

### Linux (Ubuntu/Debian)
```bash
sudo apt update
sudo apt install postgresql postgresql-contrib
sudo systemctl start postgresql
```

## 🗄️ Étape 2 : Créer la base de données

1. Se connecter à PostgreSQL :
```bash
# Windows (via SQL Shell)
psql -U postgres

# macOS/Linux
sudo -u postgres psql
```

2. Créer la base de données et l'utilisateur :
```sql
-- Créer la base de données
CREATE DATABASE formaroute;

-- Créer un utilisateur dédié
CREATE USER formaroute WITH PASSWORD 'formaroute';

-- Donner les permissions
GRANT ALL PRIVILEGES ON DATABASE formaroute TO formaroute;

-- Quitter
\q
```

## ⚙️ Étape 3 : Configurer l'application

### Option A : Utiliser le profil de production

1. Modifier `src/main/resources/application.properties` :
```properties
# Activer le profil de production
spring.profiles.active=prod
```

2. Modifier `src/main/resources/application-prod.properties` avec vos identifiants :
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/formaroute
spring.datasource.username=formaroute
spring.datasource.password=votre_mot_de_passe
```

### Option B : Modifier directement application.properties

1. Modifier `src/main/resources/application.properties` :
```properties
# Database configuration (PostgreSQL)
spring.datasource.url=jdbc:postgresql://localhost:5432/formaroute
spring.datasource.username=formaroute
spring.datasource.password=votre_mot_de_passe
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA configuration
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
spring.jpa.hibernate.ddl-auto=update
```

## 🚀 Étape 4 : Lancer l'application

```bash
./gradlew bootRun
```

L'application va automatiquement :
- Créer les tables nécessaires (si `ddl-auto=update`)
- Insérer les données de test (via `data.sql`)

## ✅ Étape 5 : Vérifier

1. Se connecter à PostgreSQL :
```bash
psql -U formaroute -d formaroute
```

2. Vérifier les tables :
```sql
-- Lister les tables
\dt

-- Vérifier les données
SELECT * FROM centres_formation;
SELECT * FROM formations;
```

## 🔧 Optionnel : Utiliser Flyway pour les migrations

Si vous préférez utiliser Flyway pour gérer les migrations :

1. Désactiver `ddl-auto` :
```properties
spring.jpa.hibernate.ddl-auto=none
spring.flyway.enabled=true
```

2. Créer la première migration dans `src/main/resources/db/migration/V1__Initial_schema.sql`

## 🐛 Dépannage

### Erreur : "Connection refused"
- Vérifiez que PostgreSQL est démarré
- Vérifiez l'URL de connexion dans `application.properties`

### Erreur : "Authentication failed"
- Vérifiez le nom d'utilisateur et le mot de passe
- Vérifiez les permissions de l'utilisateur

### Erreur : "Database does not exist"
- Créez la base de données avec `CREATE DATABASE formaroute;`

## 📝 Notes

- En production, utilisez des variables d'environnement pour les identifiants
- Ne commitez jamais les mots de passe en clair
- Configurez des sauvegardes régulières de la base de données

