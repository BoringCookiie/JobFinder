# JobFinder Pro

L'Assistant de Carrière Intelligent - Application Android de recherche d'emploi.

## 🚀 Fonctionnalités

- **Recherche d'emploi** : Recherchez parmi plus de 15 offres d'emploi
- **Filtres avancés** : Filtrez par type de contrat (CDI, CDD, Stage, Télétravail)
- **Favoris** : Sauvegardez vos offres préférées
- **Détails complets** : Consultez les descriptions détaillées des postes
- **Candidature simulée** : Postulez en un clic

## 📱 Captures d'écran

L'application dispose de 3 écrans principaux :
1. **Accueil** : Recherche et filtres avec liste des offres
2. **Favoris** : Vos offres sauvegardées
3. **Profil** : Dashboard utilisateur avec statistiques

## 🛠️ Technologies utilisées

- **Langage** : Java
- **Base de données** : SQLite (android.database.sqlite)
- **UI** : Material Design 3
- **Images** : Glide
- **Architecture** : Packages séparés (.ui, .model, .data, .utils)

## 📦 Dépendances

- AndroidX AppCompat, Fragment, ConstraintLayout
- Material Components 1.11.0
- Glide 4.16.0
- RecyclerView & CardView

## 🏗️ Structure du projet

```
com.jobfinderpro/
├── ui/
│   ├── MainActivity.java
│   ├── HomeFragment.java
│   ├── FavoritesFragment.java
│   ├── ProfileFragment.java
│   ├── JobDetailActivity.java
│   └── adapter/
│       └── JobOfferAdapter.java
├── model/
│   └── JobOffer.java
├── data/
│   ├── JobOfferDBHelper.java
│   └── JobOfferDataSource.java
└── utils/
    └── Constants.java
```

## 🚦 Pour commencer

1. Ouvrez le projet dans Android Studio
2. Synchronisez les dépendances Gradle
3. Exécutez l'application sur un émulateur ou appareil Android (API 24+)

## 📋 Configuration requise

- Android Studio Hedgehog ou plus récent
- SDK Android 34
- SDK minimum : API 24 (Android 7.0)
- Java 17

## 📄 Licence

Ce projet est créé à des fins éducatives.
