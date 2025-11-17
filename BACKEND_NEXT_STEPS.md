Bien. Là il faut être carré, sinon vous allez marcher l’un sur l’autre et perdre du temps.

Je te fais une division **2 personnes** qui tient la route, avec des **zones de responsabilité claires**.

---

## 🧱 Personne A – “Core / Infra / Données”

> Si cette personne foire, tout le reste est construit sur du sable.

**Responsabilités principales :**

1. **Base de données & données**

   - Installer / configurer **PostgreSQL**
   - Créer le schéma `formations` (et tables annexes si besoin)
   - Import / nettoyage des données Open Data → insertion en base
   - Vérifier que les requêtes basiques fonctionnent (SELECT, filtres domaine/niveau)

2. **Intégration OpenRouteService (Itinéraires)**

   - Créer `ItineraireService`
   - Implémenter :

     ```java
     getRouteInfo(latDepart, lonDepart, latArrivee, lonArrivee, mode)
     ```

   - Gérer :

     - appel HTTP
     - mapping JSON → objet métier
     - gestion des erreurs (timeout, 4xx/5xx)

3. **Géocodage (GeocodageService)**

   - Intégrer Nominatim
   - Implémenter :

     ```java
     geocoderAdresse(adresse)
     ```

   - Gérer le cas “adresse non trouvée”

4. **Config & infra backend**

   - `application.yml` (DB, clés API, timeouts, profils)
   - Wiring Spring (beans, services, repositories)
   - S’assurer que tout démarre proprement

5. **Tests unitaires “bas niveau”**

   - Tests sur `ItineraireService`
   - Tests sur `GeocodageService`
   - Tests simples sur `FormationRepository` (requêtes JPA)

---

## ⚙️ Personne B – “API / Métier / Scénarios & Tests”

> Si cette personne bâcle, l’API sera moche, confuse, et inutilisable.

**Responsabilités principales :**

1. **Conception & implémentation des endpoints**

   - `FormationController` :

     - `GET /formations` (recherche + filtres + pagination)

   - `ItineraireController` ou équivalent :

     - `GET /formations/proches` (utilise ItineraireService fourni par A)

   - `AlternativesController` / logiquement dans `FormationController` :

     - `GET /alternatives`

2. **Services métier**

   - `FormationService` :

     - recherche par mot-clé
     - filtres domaine/niveau

   - `AlternativesService` :

     - même formation (autres centres)
     - équivalentes (domaine + niveau ±1)
     - hybrides/distancielles

3. **Format des réponses / contrat avec le frontend**

   - Définir les DTOs (objets de réponse)
   - Garder des JSON propres, cohérents, stables
   - Documenter les endpoints (Swagger / OpenAPI)

4. **Gestion des erreurs & validation**

   - Exception handler global
   - Codes HTTP cohérents :

     - 400 (paramètres pourris)
     - 404 (formation introuvable)
     - 500 (erreur interne)

   - Validation des inputs (lat/lon, rayon, formationId, etc.)

5. **Tests d’intégration & scénarios**

   - Tests MockMvc pour :

     - `/formations`
     - `/formations/proches`
     - `/alternatives`

   - Scénarios :

     - rural avec formation trouvée
     - trop loin → alternatives
     - beaucoup d’options → tri par distance/durée

---

## 🧨 Ce qu’il ne faut surtout pas faire

- **Les deux qui touchent à tout en même temps** → conflit, régressions, perte de temps.
- Personne A qui commence à bricoler des controllers “pour tester rapidement”.
- Personne B qui recode du calcul de distance ou des requêtes de bas niveau au lieu d’utiliser ce que A fournit.

Chacun a sa couche :

- A = **données + services techniques (itinéraire, géocodage, DB)**
- B = **API REST + métier + tests d’intégration**

Parfait. Voici un **backlog propre**, structuré, avec colonnes **Tâche / Responsable / Priorité / Statut**.
Tu peux le copier-coller directement dans **Notion**, **Trello**, **Jira**, **GitHub Projects**, etc.

---

# **📌 Backlog FormaRoute – Division en 2 personnes (A & B)**

_(A = Core/Infra — B = API/Métier)_

---

# **🟥 Phase 1 – Fondations (Critique / Priorité absolue)**

| Tâche                                                      | Responsable | Priorité | Statut  |
| ---------------------------------------------------------- | ----------- | -------- | ------- |
| Installer PostgreSQL                                       | A           | 🔥 Haute | À faire |
| Créer la base `formaroute`                                 | A           | 🔥 Haute | À faire |
| Créer la table `formations` (schema final)                 | A           | 🔥 Haute | À faire |
| Nettoyer les données Open Data                             | A           | 🔥 Haute | À faire |
| Importer les données dans PostgreSQL                       | A           | 🔥 Haute | À faire |
| Mettre en place `FormationRepository`                      | A           | 🔥 Haute | À faire |
| Créer les DTOs (FormationDTO, ProchesDTO, AlternativesDTO) | B           | 🔥 Haute | À faire |
| Créer les squelettes des controllers (sans logique)        | B           | 🔥 Haute | À faire |
| Définir les interfaces des services métier                 | B           | 🔥 Haute | À faire |
| Configurer `application.yml` (DB + API keys)               | A           | 🔥 Haute | À faire |

---

# **🟧 Phase 2 – Services techniques (Hyper sensibles)**

| Tâche                                                | Responsable | Priorité | Statut  |
| ---------------------------------------------------- | ----------- | -------- | ------- |
| Implémenter `ItineraireService` (OpenRouteService)   | A           | 🔥 Haute | À faire |
| Méthode `getRouteInfo(lat1, lon1, lat2, lon2, mode)` | A           | 🔥 Haute | À faire |
| Gestion erreurs API ORS (timeout, 4xx/5xx)           | A           | 🔥 Haute | À faire |
| Test unitaire ItineraireService                      | A           | 🔥 Haute | À faire |
| Implémenter `GeocodageService` (Nominatim)           | A           | 🔥 Haute | À faire |
| Méthode `geocoderAdresse(adresse)`                   | A           | 🔥 Haute | À faire |
| Test unitaire GeocodageService                       | A           | 🔥 Haute | À faire |

---

# **🟨 Phase 3 – Services métier (API logique)**

| Tâche                                                | Responsable | Priorité | Statut  |
| ---------------------------------------------------- | ----------- | -------- | ------- |
| Implémenter `FormationService` (recherche + filtres) | B           | Haute    | À faire |
| Implémenter `AlternativesService`                    | B           | Haute    | À faire |
| - Trouver “même formation”                           | B           | Haute    | À faire |
| - Trouver équivalentes (domaine + niveau ±1)         | B           | Haute    | À faire |
| - Trouver hybrides/distancielles                     | B           | Haute    | À faire |
| Vérifier cohérence services métier                   | B           | Haute    | À faire |

---

# **🟦 Phase 4 – Implémentation des Endpoints**

| Endpoint              | Tâche                             | Responsable | Priorité | Statut  |
| --------------------- | --------------------------------- | ----------- | -------- | ------- |
| `/formations`         | recherche + filtres + pagination  | B           | Haute    | À faire |
| `/formations/proches` | utiliser ORS + tri distance/durée | B           | Haute    | À faire |
| `/alternatives`       | utiliser AlternativesService      | B           | Haute    | À faire |

---

# **🟪 Phase 5 – Gestion d’erreurs / Validation**

| Tâche                                             | Responsable | Priorité | Statut  |
| ------------------------------------------------- | ----------- | -------- | ------- |
| Créer ExceptionHandler global                     | B           | Moyenne  | À faire |
| Gérer 400/404/500 proprement                      | B           | Moyenne  | À faire |
| Validation des inputs (lat/lon/rayon/formationId) | B           | Moyenne  | À faire |
| Logs structurés pour erreurs ORS / Geo            | A           | Moyenne  | À faire |

---

# **🟩 Phase 6 – Tests**

| Tâche                                  | Responsable | Priorité | Statut  |
| -------------------------------------- | ----------- | -------- | ------- |
| Tests unitaires FormationService       | B           | Haute    | À faire |
| Tests unitaires AlternativesService    | B           | Haute    | À faire |
| Tests API `/formations` (MockMvc)      | B           | Haute    | À faire |
| Tests API `/formations/proches`        | B           | Haute    | À faire |
| Tests API `/alternatives`              | B           | Haute    | À faire |
| Scénario 1 – Rural → formation trouvée | B           | Moyenne  | À faire |
| Scénario 2 – Trop loin → alternatives  | B           | Moyenne  | À faire |
| Scénario 3 – Beaucoup d’options → tri  | B           | Moyenne  | À faire |

---

# **🟫 Phase 7 – Optimisations (si temps)**

| Tâche                                | Responsable | Priorité | Statut  |
| ------------------------------------ | ----------- | -------- | ------- |
| Ajout index sur domaine/niveau/ville | A           | Basse    | À faire |
| Mise en cache géocodage              | A           | Basse    | À faire |
| Mise en cache itinéraires fréquents  | A           | Basse    | À faire |
| Score d’accessibilité                | B           | Basse    | À faire |
| Nettoyage final JSON                 | B           | Basse    | À faire |

---

# **🟦 Vue ultra-résumée (pour ne pas se marcher dessus)**

## **Personne A**

- Base de données
- Import & préparation data
- ItineraireService (ORS)
- GeocodageService
- Tests unitaires techniques
- Optimisations DB

## **Personne B**

- Endpoints
- Services métier
- DTOs / JSON / Contrats API
- Validation des inputs
- Tests d’intégration & scénarios

---

Si tu veux, je peux aussi te générer :

- un **diagramme d’architecture**,
- un **Gantt complet**,
- une **vision timeline jour par jour pour le datathon**.

Dis-moi ce que tu veux.
