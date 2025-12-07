# ✅ Guide pour votre ami : Utiliser les migrations

## 🎯 Ce qui va se passer automatiquement

Quand votre ami lance l'application (`./gradlew bootRun`), voici ce qui se passe :

1. **Hibernate crée les tables** (grâce à `ddl-auto: update`)
   - Crée `centres_formation`
   - Crée `formations`
   - Crée `aides_mobilite`

2. **Flyway exécute les migrations** (grâce à `flyway.enabled: true`)
   - **V2** : Importe **7103 centres de formation**
   - **V3** : Importe **11727 formations**
   - **V4** : Importe **5 aides à la mobilité**

## 📋 Prérequis pour votre ami

1. ✅ PostgreSQL installé et démarré
2. ✅ Base de données `formaroute` créée
3. ✅ Utilisateur `formaroute` avec mot de passe `formaroute`
4. ✅ Application Spring Boot lancée

## 🚀 Démarrage

```bash
# 1. Lancer l'application
./gradlew bootRun
```

L'application va automatiquement :
- Créer les tables (si elles n'existent pas)
- Importer toutes les données réelles

## ✅ Vérification

Après le démarrage, votre ami peut vérifier :

```bash
# Se connecter à PostgreSQL
psql -U formaroute -d formaroute

# Compter les enregistrements
SELECT COUNT(*) FROM centres_formation;  -- Devrait afficher : 7103
SELECT COUNT(*) FROM formations;        -- Devrait afficher : 11727
SELECT COUNT(*) FROM aides_mobilite;    -- Devrait afficher : 5
```

## 📁 Fichiers de migration

Les migrations sont dans `src/main/resources/db/migration/` :
- `V2__Import_centres_formation.sql` - 7103 centres
- `V3__Import_formations.sql` - 11727 formations
- `V4__Import_aides_mobilite.sql` - 5 aides

## ⚠️ Important

- **Pas besoin de V1** : Le schéma est créé automatiquement par Hibernate
- **Flyway est activé** : Les migrations s'exécutent automatiquement
- **Les données sont réelles** : Plus de données de test, seulement les vraies données

## 🔄 Si les migrations échouent

Si votre ami a déjà des données dans sa base :

```bash
# Vider les tables manuellement
psql -U formaroute -d formaroute -c "DELETE FROM formations;"
psql -U formaroute -d formaroute -c "DELETE FROM centres_formation;"
psql -U formaroute -d formaroute -c "DELETE FROM aides_mobilite;"

# Puis relancer l'application
./gradlew bootRun
```

## ✨ Résultat attendu

Votre ami aura exactement les mêmes données que vous :
- ✅ 7103 centres de formation
- ✅ 11727 formations
- ✅ 5 aides à la mobilité

