# FixIt – Plateforme de signalement des problèmes urbains

**FixIt** est une application mobile destinée à faciliter le signalement et le suivi des problèmes urbains en mettant en relation les citoyens avec les services responsables de la maintenance de leur ville.

Qu'il s'agisse de routes endommagées, d'éclairage public défectueux, d'accumulation de déchets ou de problèmes liés à l'eau, FixIt propose une plateforme centralisée permettant aux citoyens de signaler les incidents et de suivre leur évolution, contribuant ainsi à l'amélioration de leur environnement urbain.

## Fonctionnalités principales

- **Signalement des problèmes :** Permettre aux citoyens de déclarer différents types de problèmes urbains en précisant leur catégorie et les informations nécessaires.
- **Suivi des signalements :** Consulter l'évolution et l'état de traitement des problèmes signalés.
- **Gestion des signalements :** Offrir des fonctionnalités administratives pour gérer et superviser les incidents déclarés.
- **Centralisation des informations :** Regrouper les signalements au sein d'une plateforme unique facilitant leur gestion et leur suivi.

## Technologies utilisées

| Composant | Technologies |
|---|---|
| Frontend mobile | Java, Android |
| Backend | Java, Spring Boot |
| Base de données | PostgreSQL |
| Communication | API REST |

## Architecture du projet

FixIt repose sur deux composants principaux :

- **Backend :** Développé avec Spring Boot, il assure la gestion de la logique métier, l'exposition des API REST et la communication avec la base de données.
- **Frontend mobile :** Développé en Java sous Android Studio, il fournit l'interface utilisateur et communique avec le backend à travers les API REST.

## Structure du projet

```text
FixIt/
│
├── backend/          # Application Spring Boot
│   ├── src/
│   └── pom.xml
│
├── frontend/         # Application Android
│   ├── app/
│   └── ...
│
└── README.md
```

## Installation et exécution

### Prérequis

- Java JDK 17
- Android Studio
- Visual Studio Code (ou un autre IDE Java)
- PostgreSQL
- Maven

### 1. Cloner le dépôt

```bash
git clone ....
cd FixIt
```

### 2. Configurer la base de données

- Vérifier que PostgreSQL est installé et en cours d'exécution.
- Créer la base de données du projet.
- Configurer les paramètres de connexion dans le fichier `application.properties` du backend.
- Renseigner l'URL de connexion, le nom d'utilisateur et le mot de passe.

### 3. Lancer le Backend

- Ouvrir le dossier `backend` dans VS Code ou dans votre IDE préféré.
- Vérifier la configuration de la base de données.
- Démarrer l'application Spring Boot.

Le backend est accessible à l'adresse suivante :

```text
http://localhost:8081
```

### 4. Lancer l'application mobile

- Ouvrir le dossier `frontend` dans Android Studio.
- Attendre la synchronisation Gradle.
- Démarrer un émulateur Android.
- Exécuter l'application.

**Remarque :** Lors de l'utilisation d'un émulateur Android, l'adresse `10.0.2.2:8081` doit être utilisée pour accéder au backend hébergé sur la machine locale, à la place de `localhost`.

## Améliorations envisagées

- Enrichissement des fonctionnalités de suivi et de gestion des signalements.
- Amélioration des échanges entre citoyens et administrateurs.
- Évolution des outils de visualisation et de supervision des problèmes urbains.

## Équipe de développement

Projet réalisé dans le cadre d'un projet académique.

---

**FixIt – Signaler. Suivre. Améliorer sa ville.**
