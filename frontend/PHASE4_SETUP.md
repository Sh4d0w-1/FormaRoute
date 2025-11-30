# Phase 4 - Configuration

## 📦 Dépendances à installer

Pour utiliser toutes les fonctionnalités de la Phase 4, installez les dépendances suivantes :

```bash
cd frontend
npm install jspdf
```

## ✅ Fonctionnalités implémentées

### 1. **Comparaison de formations** ⚖️
- Mode comparaison activable/désactivable
- Sélection multiple (jusqu'à 5 formations)
- Tableau comparatif avec tous les critères
- Affichage dans la colonne droite

### 2. **Partage de recherche** 🔗
- Génération d'URL partageable avec paramètres
- Partage via API Web Share (mobile) ou copie presse-papier
- Restauration automatique depuis l'URL au chargement
- Support de tous les filtres et tri

### 3. **Export PDF/CSV** 📊
- Export CSV avec encodage UTF-8 (BOM)
- Export PDF avec jsPDF (nécessite installation)
- Formatage professionnel
- Téléchargement automatique

### 4. **Analytics** 📈
- Tracking des événements utilisateur
- Stockage local pour analyse
- Prêt pour intégration Google Analytics
- Statistiques d'utilisation

## 🚀 Utilisation

### Comparaison
1. Cliquez sur "⚖️ Comparer" dans l'en-tête des résultats
2. Cochez les formations à comparer (max 5)
3. Le tableau comparatif s'affiche en bas à droite

### Partage
1. Cliquez sur "🔗 Partager" dans la barre d'actions
2. Sur mobile : menu de partage natif
3. Sur desktop : copie automatique dans le presse-papier

### Export
1. Cliquez sur "📊 CSV" ou "📄 PDF" dans la barre d'actions
2. Le fichier se télécharge automatiquement

## 📝 Notes techniques

- **jsPDF** : Import dynamique pour réduire le bundle initial
- **Analytics** : Stockage limité à 100 événements en localStorage
- **URL params** : Support complet des filtres et tri
- **Comparaison** : Limite de 5 formations pour la lisibilité

## 🔧 Configuration Analytics

Pour intégrer Google Analytics, ajoutez dans `public/index.html` :

```html
<!-- Google Analytics -->
<script async src="https://www.googletagmanager.com/gtag/js?id=GA_MEASUREMENT_ID"></script>
<script>
  window.dataLayer = window.dataLayer || [];
  function gtag(){dataLayer.push(arguments);}
  gtag('js', new Date());
  gtag('config', 'GA_MEASUREMENT_ID');
</script>
```

Le service analytics détectera automatiquement `window.gtag` et utilisera l'API Google Analytics.

