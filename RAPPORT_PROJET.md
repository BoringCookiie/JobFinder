# Rapport de Projet : JobFinder Pro

## Application Mobile de Recherche d'Emploi

---

**Établissement :** [Nom de l'établissement]  
**Filière :** [Filière / Spécialité]  
**Année Universitaire :** 2024-2025  

**Réalisé par :**  
- [Nom de l'étudiant 1]  
- [Nom de l'étudiant 2]  

**Encadré par :**  
- [Nom de l'encadrant]  

**Date de soumission :** Décembre 2024

---

## Table des Matières

1. [Introduction](#1-introduction)
2. [Cahier des Charges](#2-cahier-des-charges)
3. [Analyse et Conception](#3-analyse-et-conception)
4. [Technologies Utilisées](#4-technologies-utilisées)
5. [Architecture de l'Application](#5-architecture-de-lapplication)
6. [Implémentation](#6-implémentation)
7. [Tests et Validation](#7-tests-et-validation)
8. [Conclusion et Perspectives](#8-conclusion-et-perspectives)
9. [Références](#9-références)

---

## 1. Introduction

### 1.1 Contexte du Projet

Dans un marché de l'emploi de plus en plus compétitif et digitalisé, la recherche d'opportunités professionnelles nécessite des outils modernes et efficaces. Les utilisateurs recherchent des solutions mobiles leur permettant d'accéder rapidement aux offres d'emploi, de les filtrer selon leurs critères et de gérer leurs candidatures de manière intuitive.

### 1.2 Problématique

Comment concevoir une application mobile ergonomique et performante permettant aux chercheurs d'emploi de trouver des offres adaptées à leur profil, tout en offrant aux recruteurs la possibilité de publier leurs annonces de manière simple et efficace ?

### 1.3 Objectifs du Projet

Les objectifs principaux de ce projet sont :

- Développer une application Android native performante
- Implémenter un système d'authentification sécurisé avec gestion des rôles
- Permettre la recherche et le filtrage avancé des offres d'emploi
- Offrir aux recruteurs la possibilité de publier des offres
- Assurer une expérience utilisateur fluide et moderne

---

## 2. Cahier des Charges

### 2.1 Spécifications Fonctionnelles

#### 2.1.1 Fonctionnalités pour les Chercheurs d'Emploi

| Fonctionnalité | Description | Priorité |
|----------------|-------------|----------|
| Inscription/Connexion | Création de compte avec email et mot de passe | Haute |
| Consultation des offres | Affichage des offres sous forme de liste | Haute |
| Recherche | Recherche par mots-clés (titre, entreprise, lieu) | Haute |
| Filtrage | Filtrage par type de contrat (CDI, CDD, Stage, Télétravail) | Moyenne |
| Favoris | Sauvegarde des offres intéressantes | Moyenne |
| Profil utilisateur | Visualisation et gestion du profil | Moyenne |

#### 2.1.2 Fonctionnalités pour les Recruteurs

| Fonctionnalité | Description | Priorité |
|----------------|-------------|----------|
| Publication d'offres | Création et publication de nouvelles offres | Haute |
| Gestion des offres | Visualisation des offres publiées | Moyenne |

### 2.2 Spécifications Techniques

- **Plateforme cible :** Android (API 24+, Android 7.0 Nougat et versions ultérieures)
- **Langage de programmation :** Java
- **Base de données :** SQLite (stockage local)
- **Interface utilisateur :** Material Design 3

### 2.3 Contraintes

- Application 100% hors ligne (données locales)
- Compatibilité avec 95% des appareils Android actifs
- Performance : temps de chargement < 2 secondes

---

## 3. Analyse et Conception

### 3.1 Diagramme de Cas d'Utilisation (UML)

```plantuml
@startuml Diagramme_Cas_Utilisation
left to right direction
skinparam actorStyle awesome

rectangle "JobFinder Pro" {
    ' Cas d'utilisation communs
    (S'inscrire) as UC1
    (Se connecter) as UC2
    (Consulter les offres) as UC3
    (Rechercher une offre) as UC4
    (Filtrer les offres) as UC5
    (Ajouter aux favoris) as UC6
    (Gérer son profil) as UC7
    (Se déconnecter) as UC8
    (Publier une offre) as UC9
    (Voir détail offre) as UC10
}

actor "Visiteur" as Visiteur
actor "Chercheur d'emploi" as Chercheur
actor "Recruteur" as Recruteur

' Relations Visiteur
Visiteur --> UC1
Visiteur --> UC2

' Relations Chercheur d'emploi
Chercheur --> UC3
Chercheur --> UC4
Chercheur --> UC5
Chercheur --> UC6
Chercheur --> UC7
Chercheur --> UC8
Chercheur --> UC10

' Relations Recruteur (hérite du Chercheur)
Recruteur --|> Chercheur
Recruteur --> UC9

' Extensions et inclusions
UC4 ..> UC3 : <<extend>>
UC5 ..> UC3 : <<extend>>
UC6 ..> UC10 : <<extend>>
@enduml
```

### 3.2 Diagramme de Classes (UML)

```plantuml
@startuml Diagramme_Classes
skinparam classAttributeIconSize 0

package "model" {
    class User {
        - id: long
        - name: String
        - email: String
        - phone: String
        - password: String
        - role: String
        --
        + {static} ROLE_SEEKER: String = "SEEKER"
        + {static} ROLE_RECRUITER: String = "RECRUITER"
        --
        + getId(): long
        + setId(id: long): void
        + getName(): String
        + setName(name: String): void
        + getEmail(): String
        + setEmail(email: String): void
        + getPhone(): String
        + setPhone(phone: String): void
        + getPassword(): String
        + setPassword(password: String): void
        + getRole(): String
        + setRole(role: String): void
    }

    class JobOffer {
        - id: long
        - title: String
        - description: String
        - companyName: String
        - location: String
        - contractType: String
        - salaryRange: String
        - publicationDate: String
        - imageUrl: String
        - isFavorite: boolean
        - recruiterId: long
        --
        + getters/setters()
    }
}

package "data" {
    class JobOfferDBHelper {
        - SQL_CREATE_USERS: String
        - SQL_CREATE_JOB_OFFERS: String
        --
        + onCreate(db: SQLiteDatabase): void
        + onUpgrade(db: SQLiteDatabase, oldVersion: int, newVersion: int): void
        - seedInitialData(db: SQLiteDatabase): void
    }

    class UserDataSource {
        - database: SQLiteDatabase
        - dbHelper: JobOfferDBHelper
        --
        + open(): void
        + close(): void
        + registerUser(user: User): long
        + login(email: String, password: String): User
        + isEmailExists(email: String): boolean
        + getUserById(id: long): User
    }

    class JobOfferDataSource {
        - database: SQLiteDatabase
        - dbHelper: JobOfferDBHelper
        --
        + open(): void
        + close(): void
        + getAllJobOffers(): List<JobOffer>
        + searchJobOffers(query: String): List<JobOffer>
        + filterByContractType(type: String): List<JobOffer>
        + getFavorites(): List<JobOffer>
        + toggleFavorite(id: long): boolean
        + insertJobOffer(jobOffer: JobOffer, recruiterId: long): long
    }
}

package "utils" {
    class SessionManager {
        - pref: SharedPreferences
        - editor: SharedPreferences.Editor
        --
        + createLoginSession(id: long, name: String, email: String, role: String): void
        + isLoggedIn(): boolean
        + logoutUser(): void
        + getUserId(): long
        + getUserName(): String
        + getUserEmail(): String
        + getUserRole(): String
    }

    class Constants {
        + {static} DATABASE_NAME: String
        + {static} DATABASE_VERSION: int
        + {static} TABLE_USERS: String
        + {static} TABLE_JOB_OFFERS: String
        + {static} CONTRACT_CDI: String
        + {static} CONTRACT_CDD: String
        + {static} CONTRACT_STAGE: String
        + {static} CONTRACT_TELETRAVAIL: String
    }
}

' Relations
User "1" -- "0..*" JobOffer : publie >
UserDataSource --> JobOfferDBHelper : utilise
JobOfferDataSource --> JobOfferDBHelper : utilise
UserDataSource ..> User : <<creates>>
JobOfferDataSource ..> JobOffer : <<creates>>
SessionManager --> Constants : utilise
@enduml
```

### 3.3 Diagramme de Séquence - Authentification (UML)

```plantuml
@startuml Diagramme_Sequence_Auth
skinparam sequenceMessageAlign center

actor Utilisateur
participant "LoginActivity" as Login
participant "UserDataSource" as DataSource
database "SQLite" as DB
participant "SessionManager" as Session
participant "MainActivity" as Main

== Connexion ==
Utilisateur -> Login : Saisir email et mot de passe
Login -> Login : Valider les champs
Login -> DataSource : login(email, password)
DataSource -> DB : SELECT * FROM users WHERE email=? AND password=?
DB --> DataSource : Cursor (résultat)

alt Utilisateur trouvé
    DataSource --> Login : User object
    Login -> Session : createLoginSession(id, name, email, role)
    Session -> Session : Sauvegarder dans SharedPreferences
    Login -> Main : startActivity(MainActivity)
    Login -> Login : finish()
else Utilisateur non trouvé
    DataSource --> Login : null
    Login -> Utilisateur : Toast "Email ou mot de passe incorrect"
end
@enduml
```

### 3.4 Diagramme de Séquence - Publication d'Offre (UML)

```plantuml
@startuml Diagramme_Sequence_AddJob
skinparam sequenceMessageAlign center

actor Recruteur
participant "MainActivity" as Main
participant "AddJobActivity" as AddJob
participant "JobOfferDataSource" as DataSource
participant "SessionManager" as Session
database "SQLite" as DB

== Publication d'une offre ==
Recruteur -> Main : Clic sur FAB (+)
Main -> Session : getUserRole()
Session --> Main : "RECRUITER"
Main -> AddJob : startActivity()

Recruteur -> AddJob : Remplir le formulaire
Recruteur -> AddJob : Cliquer "Publier"

AddJob -> AddJob : Valider les champs obligatoires
AddJob -> Session : getUserId()
Session --> AddJob : recruiterId

AddJob -> DataSource : insertJobOffer(jobOffer, recruiterId)
DataSource -> DB : INSERT INTO job_offers (...)
DB --> DataSource : rowId

alt Insertion réussie
    DataSource --> AddJob : id > 0
    AddJob -> Recruteur : Toast "Offre publiée avec succès"
    AddJob -> AddJob : finish()
else Échec
    DataSource --> AddJob : -1
    AddJob -> Recruteur : Toast "Erreur lors de la publication"
end
@enduml
```

### 3.5 Diagramme d'Activité - Recherche d'Emploi (UML)

```plantuml
@startuml Diagramme_Activite_Recherche
start
:Ouvrir l'application;

if (Utilisateur connecté?) then (non)
    :Afficher écran de connexion;
    :Saisir identifiants;
    if (Identifiants valides?) then (oui)
        :Créer session;
    else (non)
        :Afficher erreur;
        stop
    endif
else (oui)
endif

:Afficher liste des offres;

fork
    :Rechercher par mots-clés;
fork again
    :Filtrer par type de contrat;
fork again
    :Parcourir la liste;
end fork

:Sélectionner une offre;
:Afficher les détails;

if (Ajouter aux favoris?) then (oui)
    :Marquer comme favori;
    :Mettre à jour l'icône;
else (non)
endif

if (Postuler?) then (oui)
    :Afficher dialogue de confirmation;
    :Simuler candidature;
else (non)
endif

:Retour à la liste;
stop
@enduml
```

### 3.6 Diagramme d'État - Cycle de Vie Utilisateur (UML)

```plantuml
@startuml Diagramme_Etat_User
[*] --> NonConnecte

state NonConnecte {
    [*] --> PageLogin
    PageLogin --> PageInscription : Clic "S'inscrire"
    PageInscription --> PageLogin : Clic "Se connecter"
}

NonConnecte --> Connecte : Login réussi
NonConnecte --> Connecte : Inscription réussie

state Connecte {
    [*] --> Accueil
    
    Accueil --> DetailOffre : Sélection offre
    DetailOffre --> Accueil : Retour
    
    Accueil --> Favoris : Navigation
    Favoris --> Accueil : Navigation
    
    Accueil --> Profil : Navigation
    Profil --> Accueil : Navigation
    
    state "Mode Recruteur" as ModeRecruteur {
        Accueil --> PublierOffre : Clic FAB
        PublierOffre --> Accueil : Publication / Annulation
    }
}

Connecte --> NonConnecte : Déconnexion

@enduml
```

---

## 4. Technologies Utilisées

### 4.1 Environnement de Développement

| Outil | Version | Utilisation |
|-------|---------|-------------|
| Android Studio | Ladybug (2024.2.1) | IDE principal |
| Gradle | 8.13 | Système de build |
| Android Gradle Plugin | 8.13.1 | Configuration du projet |
| JDK | 17+ | Compilation Java |

### 4.2 Frameworks et Bibliothèques

| Bibliothèque | Version | Fonctionnalité |
|--------------|---------|----------------|
| AndroidX Core | 1.12.0 | Composants de base |
| Material Design 3 | 1.11.0 | Interface utilisateur moderne |
| RecyclerView | 1.3.2 | Affichage des listes |
| ConstraintLayout | 2.1.4 | Mise en page flexible |
| Glide | 4.16.0 | Chargement d'images |
| SQLite | Intégré | Base de données locale |

### 4.3 Justification des Choix Technologiques

**Java vs Kotlin :** Le choix de Java a été motivé par sa maturité, sa documentation extensive et sa compatibilité avec les systèmes d'apprentissage académiques existants.

**SQLite vs Room :** SQLite a été préféré pour sa légèreté et pour permettre une compréhension approfondie des requêtes SQL, bien que Room aurait offert une abstraction plus moderne.

**Material Design 3 :** Garantit une interface cohérente avec les standards Google et une excellente expérience utilisateur.

---

## 5. Architecture de l'Application

### 5.1 Structure du Projet

```
app/src/main/java/com/jobfinderpro/
├── data/                    # Couche d'accès aux données
│   ├── JobOfferDBHelper.java
│   ├── JobOfferDataSource.java
│   └── UserDataSource.java
├── model/                   # Modèles de données (POJO)
│   ├── JobOffer.java
│   └── User.java
├── ui/                      # Couche présentation
│   ├── auth/
│   │   ├── LoginActivity.java
│   │   └── SignupActivity.java
│   ├── MainActivity.java
│   ├── JobDetailActivity.java
│   ├── AddJobActivity.java
│   ├── HomeFragment.java
│   ├── FavoritesFragment.java
│   └── ProfileFragment.java
└── utils/                   # Classes utilitaires
    ├── Constants.java
    └── SessionManager.java
```

### 5.2 Architecture en Couches

L'application suit une architecture en **3 couches** :

1. **Couche Présentation (UI)** : Activities et Fragments gérant l'affichage et les interactions utilisateur.

2. **Couche Métier (Data Sources)** : Classes DAO encapsulant la logique d'accès aux données.

3. **Couche Données (SQLite)** : Base de données locale via SQLiteOpenHelper.

```
┌─────────────────────────────────────┐
│         Couche Présentation         │
│  (Activities, Fragments, Adapters)  │
└─────────────────┬───────────────────┘
                  │
                  ▼
┌─────────────────────────────────────┐
│          Couche Métier              │
│  (DataSource, SessionManager)       │
└─────────────────┬───────────────────┘
                  │
                  ▼
┌─────────────────────────────────────┐
│          Couche Données             │
│       (SQLite via DBHelper)         │
└─────────────────────────────────────┘
```

### 5.3 Navigation

L'application utilise une **BottomNavigationView** pour la navigation principale entre trois sections :

- **Accueil** : Liste des offres d'emploi avec recherche et filtres
- **Favoris** : Offres sauvegardées par l'utilisateur
- **Profil** : Informations utilisateur et déconnexion

---

## 6. Implémentation

### 6.1 Système d'Authentification

#### 6.1.1 Gestion des Sessions

La classe `SessionManager` utilise `SharedPreferences` pour maintenir l'état de connexion :

```java
public void createLoginSession(long id, String name, String email, String role) {
    editor.putBoolean(Constants.PREF_IS_LOGGED_IN, true);
    editor.putLong(Constants.PREF_USER_ID, id);
    editor.putString(Constants.PREF_USER_NAME, name);
    editor.putString(Constants.PREF_USER_EMAIL, email);
    editor.putString(Constants.PREF_USER_ROLE, role);
    editor.commit();
}
```

#### 6.1.2 Gestion des Rôles

Deux rôles sont définis dans la classe `User` :

```java
public static final String ROLE_SEEKER = "SEEKER";     // Chercheur d'emploi
public static final String ROLE_RECRUITER = "RECRUITER"; // Recruteur
```

Le rôle détermine l'affichage du bouton flottant (FAB) permettant aux recruteurs de publier des offres.

### 6.2 Base de Données SQLite

#### 6.2.1 Schéma de la Base

```sql
CREATE TABLE users (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE,
    phone TEXT,
    password TEXT NOT NULL,
    role TEXT NOT NULL
);

CREATE TABLE job_offers (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    company_name TEXT NOT NULL,
    location TEXT NOT NULL,
    contract_type TEXT NOT NULL,
    salary_range TEXT,
    publication_date TEXT NOT NULL,
    image_url TEXT,
    is_favorite INTEGER DEFAULT 0,
    recruiter_id INTEGER
);
```

#### 6.2.2 Seeding Initial

La base de données est initialisée avec 16 offres d'emploi variées couvrant différents secteurs et types de contrats.

### 6.3 Interface Utilisateur

#### 6.3.1 Écrans Principaux

| Écran | Fonction | Composants Clés |
|-------|----------|-----------------|
| LoginActivity | Connexion | TextInputLayout, Button |
| SignupActivity | Inscription | RadioGroup (sélection rôle), TextInputLayout |
| MainActivity | Navigation principale | BottomNavigationView, FloatingActionButton |
| HomeFragment | Liste des offres | RecyclerView, SearchView, ChipGroup |
| JobDetailActivity | Détail d'une offre | CardView, MaterialButton |
| AddJobActivity | Publication d'offre | Formulaire complet |

#### 6.3.2 Composants Réutilisables

- **JobOfferAdapter** : Adapter RecyclerView pour l'affichage des offres
- **Chips de filtrage** : Sélection du type de contrat
- **CardView** : Présentation moderne des offres

---

## 7. Tests et Validation

### 7.1 Tests Fonctionnels

| Test | Description | Résultat |
|------|-------------|----------|
| Inscription | Création d'un compte chercheur/recruteur | ✅ Validé |
| Connexion | Authentification avec identifiants valides | ✅ Validé |
| Recherche | Recherche par mots-clés | ✅ Validé |
| Filtrage | Filtrage par type de contrat | ✅ Validé |
| Favoris | Ajout/suppression des favoris | ✅ Validé |
| Publication | Création d'une offre (recruteur) | ✅ Validé |
| Déconnexion | Fermeture de session | ✅ Validé |

### 7.2 Tests de Compatibilité

| Appareil/Émulateur | Version Android | Résultat |
|--------------------|-----------------|----------|
| Pixel 4 (Émulateur) | Android 11 (API 30) | ✅ |
| Pixel 6 (Émulateur) | Android 14 (API 34) | ✅ |
| Samsung Galaxy A52 | Android 12 | ✅ |

### 7.3 Captures d'Écran

*[Insérer les captures d'écran des différents écrans de l'application]*

---

## 8. Conclusion et Perspectives

### 8.1 Bilan du Projet

Le projet **JobFinder Pro** a permis d'atteindre les objectifs fixés :

- ✅ Application Android native fonctionnelle
- ✅ Système d'authentification avec gestion des rôles
- ✅ Recherche et filtrage des offres d'emploi
- ✅ Publication d'offres par les recruteurs
- ✅ Interface utilisateur moderne (Material Design 3)

### 8.2 Difficultés Rencontrées

1. **Gestion du cycle de vie** : Synchronisation des données entre fragments
2. **Migration de base de données** : Gestion des mises à jour du schéma SQLite
3. **Design responsive** : Adaptation à différentes tailles d'écran

### 8.3 Perspectives d'Amélioration

| Amélioration | Description | Priorité |
|--------------|-------------|----------|
| Backend Cloud | Migration vers Firebase/API REST | Haute |
| Notifications Push | Alertes pour nouvelles offres | Haute |
| Géolocalisation | Filtrage par proximité | Moyenne |
| CV Upload | Téléchargement du CV | Moyenne |
| Chat intégré | Messagerie recruteur/candidat | Basse |
| Mode hors-ligne | Synchronisation différée | Moyenne |

### 8.4 Compétences Acquises

Ce projet a permis de développer les compétences suivantes :

- Développement Android natif en Java
- Conception et gestion de bases de données SQLite
- Implémentation de systèmes d'authentification
- Application des principes de Material Design
- Gestion de projet et travail en équipe

---

## 9. Références

### 9.1 Documentation Officielle

1. **Android Developers** - Documentation officielle Android  
   https://developer.android.com/

2. **Material Design** - Guidelines d'interface utilisateur  
   https://material.io/design

3. **SQLite** - Documentation de la base de données  
   https://www.sqlite.org/docs.html

### 9.2 Bibliothèques Tierces

4. **Glide** - Bibliothèque de chargement d'images  
   https://github.com/bumptech/glide

### 9.3 Ressources Académiques

5. *Android Programming: The Big Nerd Ranch Guide* - Bill Phillips, Chris Stewart

6. *Head First Android Development* - Dawn Griffiths, David Griffiths

---

## Annexes

### Annexe A : Guide d'Installation

1. Cloner le repository du projet
2. Ouvrir le projet dans Android Studio
3. Synchroniser les dépendances Gradle
4. Lancer l'application sur un émulateur (API 24+) ou appareil physique

### Annexe B : Identifiants de Test

Pour tester l'application, créez un compte via l'écran d'inscription en sélectionnant le rôle souhaité (Chercheur d'emploi ou Recruteur).

### Annexe C : Structure des Fichiers du Projet

```
JobFinderPro/
├── app/
│   ├── src/main/
│   │   ├── java/com/jobfinderpro/
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   ├── values/
│   │   │   ├── drawable/
│   │   │   └── menu/
│   │   └── AndroidManifest.xml
│   └── build.gradle
├── build.gradle
├── settings.gradle
└── README.md
```

---

*Rapport généré le 16 décembre 2024*
