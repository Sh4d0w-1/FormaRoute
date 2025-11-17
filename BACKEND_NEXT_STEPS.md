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
