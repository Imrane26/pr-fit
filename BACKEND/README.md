# Smart NutriFit — Backend API

API REST du projet **Smart NutriFit**, plateforme de suivi nutritionnel intelligent, de coaching sportif assisté par vision par ordinateur (IA) et de découverte de salles de sport.

---

## Stack Technique

- **Langage :** Java 21
- **Framework :** Spring Boot 4.1.2 (Web MVC, Data JPA, Validation, Security)
- **Base de données :** PostgreSQL 16 (via Docker Compose)
- **Sécurité :** Authentification stateless JWT (`jjwt` 0.12.6) + hachage BCrypt + `@PreAuthorize`
- **Documentation API :** Springdoc OpenAPI 3.0 / Swagger UI
- **Outils & Tests :** Lombok, Maven Wrapper (`mvnw`), JUnit 5, Mockito

---

## Architecture

Le projet suit une architecture en couches stricte :

`Controller -> Service -> Repository`

- **Controllers :** Exposition des endpoints REST, validation des entrées (`@Valid`), documentation Swagger, aucune logique métier.
- **Services :** Logique métier, calculs nutritionnels/sportifs, contrôle de propriété et transactions (`@Transactional`).
- **Repositories :** Accès aux données via Spring Data JPA, `JpaSpecificationExecutor` (filtres dynamiques) et requêtes JPQL d'agrégation.
- **DTOs :** Java `record`s immuables séparés en `dto/request` et `dto/response`.
- **Gestion des erreurs :** Centralisée dans `GlobalExceptionHandler` (`@RestControllerAdvice`).

### Structure des packages (`com.example.Smart_NutriFit`)

```text
├── config/          # SecurityConfig, JwtAuthenticationFilter, OpenApiConfig, ApplicationConfig
├── controller/      # AuthController, UserController, GymController, AvisController,
│                    # NutritionController, AlimentController, RepasController,
│                    # ExerciceController, SeanceController, DashboardController, AdminUserController
├── dto/
│   ├── request/     # Records de requêtes avec validation Jakarta
│   └── response/    # Records de réponses
├── entity/          # Entités JPA et Enums (User, Gym, Equipement, Avis, Aliment, Repas, LigneRepas, Exercice, Seance, ErreurPosture...)
├── exception/       # GlobalExceptionHandler, ResourceNotFoundException, EmailAlreadyExistsException
├── repository/      # Interfaces Spring Data JPA et GymSpecification
└── service/         # Interfaces et implémentations métier
```

---

## Démarrage rapide

### Prérequis
- **Java 21** (JDK)
- **Docker** & **Docker Compose**

### 1. Démarrer PostgreSQL
À la racine du projet (`BACKEND/`) :
```powershell
docker compose up -d
```
Cela démarre PostgreSQL 16 sur le port **`5433`** (base `nutrifit_db`, configurée dans `compose.yaml` et `src/main/resources/application.properties`).

### 2. Lancer l'application
```powershell
.\mvnw.cmd spring-boot:run
```
L'API démarre sur **`http://localhost:8081`**.

### 3. Accéder à Swagger UI
Ouvrir dans un navigateur :
- **Swagger UI :** `http://localhost:8081/swagger-ui.html`
- **OpenAPI JSON :** `http://localhost:8081/v3/api-docs`

---

## Endpoints API

### Authentification (`/api/v1/auth`) — Public
| Méthode | Endpoint | Description |
| :--- | :--- | :--- |
| `POST` | `/api/v1/auth/register` | Inscription d'un nouvel utilisateur |
| `POST` | `/api/v1/auth/login` | Connexion et récupération du token JWT |

### Profil Utilisateur (`/api/v1/users`) — Authentifié
| Méthode | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/v1/users/me` | Récupérer le profil de l'utilisateur connecté |
| `PUT` | `/api/v1/users/me` | Mettre à jour le profil (âge, taille, poids, objectif) |

### Salles de sport & Avis (`/api/v1/gyms`)
| Méthode | Endpoint | Accès | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/gyms` | Public | Rechercher/filtrer les salles (`ville`, `prixMax`, `equipement`, `sortBy`, `direction`) |
| `GET` | `/api/v1/gyms/{id}` | Public | Détail d'une salle |
| `POST` | `/api/v1/gyms` | `ADMIN` | Créer une salle |
| `PUT` | `/api/v1/gyms/{id}` | `ADMIN` | Modifier une salle |
| `DELETE` | `/api/v1/gyms/{id}` | `ADMIN` | Supprimer une salle |
| `GET` | `/api/v1/gyms/{gymId}/avis` | Public | Lister les avis d'une salle |
| `POST` | `/api/v1/gyms/{gymId}/avis` | Authentifié | Publier un avis (1 par utilisateur/salle, recalcule `noteMoyenne`) |
| `DELETE` | `/api/v1/gyms/{gymId}/avis/{avisId}` | Auteur / `ADMIN` | Supprimer un avis et recalculer `noteMoyenne` |

### Module Nutrition (`/api/v1/nutrition`, `/api/v1/aliments`, `/api/v1/repas`)
| Méthode | Endpoint | Accès | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/nutrition/my-plan` | Authentifié | Calcul BMR, TDEE et cibles macros personnalisées |
| `GET` | `/api/v1/aliments` | Authentifié | Lister ou rechercher des aliments (`?recherche=...`) |
| `GET` | `/api/v1/aliments/{id}` | Authentifié | Détail d'un aliment (valeurs pour 100g) |
| `POST` | `/api/v1/aliments` | `ADMIN` | Ajouter un aliment au référentiel |
| `PUT` | `/api/v1/aliments/{id}` | `ADMIN` | Modifier un aliment |
| `DELETE` | `/api/v1/aliments/{id}` | `ADMIN` | Supprimer un aliment |
| `POST` | `/api/v1/repas` | Authentifié | Créer un repas manuel avec calcul automatique des macros |
| `POST` | `/api/v1/repas/ia-detection` | Authentifié | Créer un repas depuis l'IA (fallback `IA_ESTIME` à `0.0` si aliment inconnu) |
| `GET` | `/api/v1/repas` | Authentifié | Historique des repas de l'utilisateur connecté |
| `GET` | `/api/v1/repas/{id}` | Authentifié | Détail d'un repas (vérification de propriété) |
| `DELETE` | `/api/v1/repas/{id}` | Authentifié | Supprimer un repas (vérification de propriété) |

### Module Entraînement (`/api/v1/exercices`, `/api/v1/seances`)
| Méthode | Endpoint | Accès | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/exercices` | Authentifié | Lister les exercices (filtre optionnel `?typeExercice=`) |
| `GET` | `/api/v1/exercices/{id}` | Authentifié | Détail d'un exercice et de ses `seuilsAngulaires` IA |
| `POST` | `/api/v1/exercices` | `ADMIN` | Créer un exercice |
| `PUT` | `/api/v1/exercices/{id}` | `ADMIN` | Modifier un exercice |
| `DELETE` | `/api/v1/exercices/{id}` | `ADMIN` | Supprimer un exercice |
| `POST` | `/api/v1/seances` | Authentifié | Enregistrer une séance (manuelle ou IA) + erreurs de posture |
| `GET` | `/api/v1/seances` | Authentifié | Historique filtrable (`exerciceId`, `debut`, `fin`) |
| `GET` | `/api/v1/seances/stats` | Authentifié | Bilan global (taux de réussite pondéré + erreurs fréquentes) |
| `GET` | `/api/v1/seances/{id}` | Authentifié | Détail d'une séance (vérification de propriété) |
| `DELETE` | `/api/v1/seances/{id}` | Authentifié | Supprimer une séance (vérification de propriété) |

### Dashboard (`/api/v1/dashboard`)
| Méthode | Endpoint | Accès | Description |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/dashboard/summary` | Authentifié | Agrégation en 1 appel : nutrition du jour vs objectifs, sport de la semaine et 5 dernières activités |

### Administration Utilisateurs (`/api/v1/admin/users`) — `ADMIN` uniquement
| Méthode | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/v1/admin/users` | Lister tous les comptes (sans mots de passe) |
| `PUT` | `/api/v1/admin/users/{id}/role` | Modifier le rôle d'un utilisateur |
| `DELETE` | `/api/v1/admin/users/{id}` | Désactiver un compte (`enabled = false`, soft-delete) |

---

## Tests

Des tests unitaires isolés (**JUnit 5 + Mockito**) couvrent les services critiques (`RepasServiceImplTest`, `SeanceServiceImplTest`, `AvisServiceImplTest`) :

```powershell
.\mvnw.cmd test "-Dtest=RepasServiceImplTest,SeanceServiceImplTest,AvisServiceImplTest"
```
