# GamesUP — API REST (Spring Boot)

API REST développée avec **Spring Boot** pour la gestion d'une plateforme de vente de jeux de société : catalogue de jeux, avis, achats, wishlists, gestion des comptes utilisateurs, et système de recommandation basé sur le machine learning (via une API Python dédiée).

## Sommaire

- [Stack technique](#stack-technique)
- [Prérequis](#prérequis)
- [Installation et lancement](#installation-et-lancement)
- [Configuration](#configuration)
- [Base de données](#base-de-données)
- [Sécurité et authentification](#sécurité-et-authentification)
- [Endpoints](#endpoints)
- [Intégration avec l'API de recommandation](#intégration-avec-lapi-de-recommandation)
- [Tests](#tests)
- [Couverture de test](#couverture-de-test)
- [Structure du projet](#structure-du-projet)

## Stack technique

- **Java 21**
- **Spring Boot 3.3.4**
    - Spring Web (API REST)
    - Spring Data JPA (persistance)
    - Spring Security (authentification/autorisation)
    - Spring Validation (validation des DTOs)
- **H2 Database** (base en mémoire, pour le développement)
- **JWT** (`io.jsonwebtoken` / jjwt 0.11.5) pour l'authentification stateless
- **Maven** (gestion de projet et dépendances)
- **JUnit 5 / Mockito / AssertJ / Spring Test** (tests unitaires et d'intégration)
- **JaCoCo** (couverture de test)

## Prérequis

- JDK 21
- Maven 3.9+ (ou le wrapper Maven fourni)
- (Optionnel) L'[API Python de recommandation](#intégration-avec-lapi-de-recommandation) démarrée en parallèle pour bénéficier des fonctionnalités de recommandation

## Installation et lancement

```bash
# Cloner le projet puis se placer à la racine
cd gamesUP

# Lancer l'application (télécharge les dépendances au premier lancement)
mvn spring-boot:run
```

L'API démarre par défaut sur **`http://localhost:8080`**.

## Configuration

Les propriétés principales se trouvent dans `src/main/resources/application.properties` :

```properties
# Base de données H2 (en mémoire)
spring.datasource.url=jdbc:h2:mem:gamesUp;DB_CLOSE_DELAY=-1
spring.jpa.hibernate.ddl-auto=none
spring.sql.init.mode=always
spring.jpa.defer-datasource-initialization=true

# Console H2 (visualisation de la base en développement)
spring.h2.console.enabled=true
spring.h2.console.path=/h2-console

# JWT
jwt.secret=<clé secrète encodée en Base64>
jwt.expiration=86400000

# API de recommandation (Python)
recommendation.api.url=http://localhost:8000
```

Le schéma de base de données et les données de test sont entièrement définis dans `src/main/resources/data.sql` — Hibernate ne génère jamais le schéma lui-même (`ddl-auto=none`), afin d'éviter tout conflit entre les deux mécanismes.

## Base de données

- **Console H2** accessible sur `http://localhost:8080/h2-console` une fois l'application lancée.
- **JDBC URL** : `jdbc:h2:mem:gamesUp`
- **Utilisateur** : `sa` — **Mot de passe** : `sa`

Les tables et données de démonstration (utilisateurs, jeux, avis, achats...) sont chargées automatiquement au démarrage depuis `data.sql`. Les comptes de test disponibles incluent notamment `alice.martin@mail.com` (rôle CLIENT) et `david.admin@mail.com` (rôle ADMIN).

## Sécurité et authentification

L'API utilise une authentification **JWT stateless** (aucune session côté serveur). Le flux est le suivant :

1. `POST /auth/register` ou `POST /auth/login` renvoie un token JWT.
2. Ce token doit être transmis dans le header `Authorization` de chaque requête protégée :
   ```
   Authorization: Bearer <token>
   ```
3. Chaque endpoint est protégé par un rôle (`CLIENT` ou `ADMIN`) via `@PreAuthorize`.

Deux rôles existent : **CLIENT** et **ADMIN**. Le rôle par défaut à l'inscription est `CLIENT` ; un compte `ADMIN` doit être créé/promu explicitement (voir `PATCH /api/user/role/{role}/user/{userId}`).

## Endpoints

### Authentification (`/auth`) — public

| Méthode | Endpoint | Description |
|---|---|---|
| POST | `/auth/register` | Créer un compte (rôle CLIENT par défaut) |
| POST | `/auth/login` | Se connecter et récupérer un token JWT |

### Jeux (`/api/game`)

| Méthode | Endpoint | Rôle | Description |
|---|---|---|---|
| GET | `/api/game` | CLIENT, ADMIN | Liste tous les jeux |
| GET | `/api/game/{gameId}` | CLIENT, ADMIN | Détail d'un jeu |
| GET | `/api/game/search` | CLIENT, ADMIN | Recherche par nom / auteur / genre |
| GET | `/api/game/recommendation` | CLIENT | Recommandations personnalisées (voir intégration ML) |
| POST | `/api/game/add` | ADMIN | Créer un jeu |
| PATCH | `/api/game/{gameId}` | ADMIN | Modifier un jeu |
| DELETE | `/api/game/{gameId}` | ADMIN | Supprimer un jeu |

### Avis (`/api/advice`)

| Méthode | Endpoint | Rôle | Description |
|---|---|---|---|
| POST | `/api/advice` | CLIENT | Ajouter un avis sur un jeu |
| GET | `/api/advice/{gameId}` | CLIENT | Lister les avis d'un jeu |
| PATCH | `/api/advice` | CLIENT | Modifier son propre avis |
| DELETE | `/api/advice/advice/{adviceId}` | CLIENT | Supprimer son propre avis |
| DELETE | `/api/advice/{adviceId}` | ADMIN | Supprimer n'importe quel avis |

### Achats (`/api/purchase`)

| Méthode | Endpoint | Rôle | Description |
|---|---|---|---|
| POST | `/api/purchase` | CLIENT | Passer commande (vérifie et décrémente le stock) |
| GET | `/api/purchase` | CLIENT | Lister ses propres achats |
| GET | `/api/purchase/{purchaseId}` | CLIENT | Détail d'un de ses achats |
| GET | `/api/purchase/user/{userId}` | ADMIN | Lister les achats d'un utilisateur |
| GET | `/api/purchase/admin/{purchaseId}` | ADMIN | Détail de n'importe quel achat |
| PATCH | `/api/purchase/{purchaseId}/status` | ADMIN | Changer le statut d'une commande |

### Compte utilisateur (`/api/user`)

| Méthode | Endpoint | Rôle | Description |
|---|---|---|---|
| PATCH | `/api/user` | CLIENT | Modifier ses informations personnelles |
| DELETE | `/api/user` | CLIENT | Supprimer son compte (soft delete) |
| PATCH | `/api/user/role/{role}/user/{userId}` | ADMIN | Changer le rôle d'un utilisateur |

### Liste de souhaits (`/api/wish`)

| Méthode | Endpoint | Rôle | Description |
|---|---|---|---|
| POST | `/api/wish/{gameId}` | CLIENT | Ajouter un jeu à sa wishlist |
| GET | `/api/wish` | CLIENT | Consulter sa wishlist |
| DELETE | `/api/wish/{gameId}` | CLIENT | Retirer un jeu de sa wishlist |

## Intégration avec l'API de recommandation

Le catalogue de jeux est envoyé à une **API Python (FastAPI)** dédiée au calcul de recommandations (modèle KNN basé sur les caractéristiques des jeux). La synchronisation est automatique :

- **Au démarrage** de l'application Spring (`StartupGameCatalogSync`).
- **À chaque création de jeu** (`createGame`).

L'endpoint `GET /api/game/recommendation` construit l'historique d'interactions de l'utilisateur connecté (notes laissées via `Advice`, jeux achetés via `Purchase`), l'envoie à l'API Python, puis retourne la liste des jeux recommandés.

> L'API Python doit être démarrée séparément et accessible à l'URL définie par `recommendation.api.url`. Si elle est indisponible, l'endpoint de recommandation renvoie une erreur `503 Service Unavailable` plutôt que de faire planter la requête.

## Tests

Le projet inclut des tests unitaires (services, avec Mockito) et des tests d'intégration (controllers, avec `MockMvc` et une vraie base H2).

```bash
# Lancer toute la suite de tests
mvn test
```

Convention de nommage des tests : `méthodeTestée_scénario_résultatAttendu`.

## Couverture de test

La couverture est mesurée avec **JaCoCo**.

```bash
mvn clean test
```

Le rapport HTML est généré dans :
```
target/site/jacoco/index.html
```

## Structure du projet

```
src/main/java/com/gamesUP/gamesUP/
├── config/            # Sécurité (JWT, filtres), configuration CORS, RestClient
├── controller/         # Contrôleurs REST
├── Dto/
│   ├── Request/        # DTOs de requête (entrée)
│   └── Response/        # DTOs de réponse (sortie)
├── entities/            # Entités JPA
├── exceptions/          # Exceptions métier + gestion centralisée (@ControllerAdvice)
├── Repository/          # Interfaces Spring Data JPA
└── Service/
    └── ServiceImpl/     # Implémentations de la logique métier

src/main/resources/
├── application.properties
└── data.sql             # Schéma + données de démonstration
```