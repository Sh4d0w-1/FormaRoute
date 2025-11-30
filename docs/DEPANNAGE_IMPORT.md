# Dépannage - Erreur 500 lors de l'import

## Problèmes courants et solutions

### 1. Fichier introuvable (chemin incorrect)

**Symptôme :** Erreur "Fichier introuvable"

**Solution :** Utiliser le chemin absolu depuis WSL

```bash
# Vérifier où se trouve le fichier
ls -lh fr-en-annuaire-education.json

# Utiliser le chemin absolu
curl -X POST "http://localhost:8081/api/admin/import/file?cheminFichier=/mnt/c/Users/cash/Desktop/FormaRoute/fr-en-annuaire-education.json"
```

### 2. Fichier trop volumineux (OutOfMemoryError)

**Symptôme :** Erreur 500 avec message "Mémoire insuffisante"

**Solution :** Augmenter la mémoire JVM dans `gradlew` ou `build.gradle`

Modifier `gradlew` pour ajouter :
```bash
DEFAULT_JVM_OPTS="-Xmx2g -Xms512m"
```

Ou lancer directement avec :
```bash
./gradlew bootRun -Dorg.gradle.jvmargs="-Xmx2g"
```

### 3. Problème de base de données

**Symptôme :** Erreur de connexion PostgreSQL

**Vérifications :**
```bash
# Vérifier que PostgreSQL tourne
sudo service postgresql status

# Vérifier la connexion
psql -U formaroute -d formaroute -c "SELECT COUNT(*) FROM centres_formation;"
```

### 4. Migration Flyway non exécutée

**Symptôme :** Erreur "table does not exist"

**Solution :** Vérifier que les migrations ont été exécutées
```bash
psql -U formaroute -d formaroute -c "SELECT * FROM flyway_schema_history ORDER BY installed_rank DESC LIMIT 5;"
```

### 5. Vérifier les logs de l'application

**Dans le terminal où l'application tourne**, chercher les lignes avec "ERROR" ou "Exception".

**Ou utiliser le script :**
```bash
./verifier_logs_import.sh
```

## Test avec un petit échantillon

Pour tester sans charger tout le fichier, créez un petit échantillon :

```bash
# Créer un échantillon de 100 enregistrements
head -100 fr-en-annuaire-education.json > echantillon.json

# Tester l'import avec l'échantillon
curl -X POST "http://localhost:8081/api/admin/import/file?cheminFichier=echantillon.json"
```

## Commandes de diagnostic

```bash
# 1. Vérifier la taille du fichier
ls -lh fr-en-annuaire-education.json

# 2. Vérifier la mémoire disponible
free -h

# 3. Vérifier que l'application tourne
curl http://localhost:8081/api/aides-mobilite

# 4. Vérifier la base de données
psql -U formaroute -d formaroute -c "SELECT COUNT(*) FROM centres_formation;"
psql -U formaroute -d formaroute -c "SELECT COUNT(*) FROM formations;"

# 5. Vérifier les migrations
psql -U formaroute -d formaroute -c "SELECT version, description FROM flyway_schema_history ORDER BY installed_rank DESC;"
```

## Solution recommandée : Import par batch

Si le fichier est trop volumineux, l'import est maintenant traité par batch de 100 enregistrements. Cela devrait éviter les problèmes de mémoire.

Si l'erreur persiste, vérifiez les logs de l'application dans le terminal où vous avez lancé `./gradlew bootRun`.

