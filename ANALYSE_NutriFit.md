# Analyse du dépôt NutriFit- (Yazidmsitta/NutriFit-)

*Analyse du 8 décembre 2026, faite sur les 5 branches distantes.*

## 1. Vue d'ensemble

Le projet est réparti sur **5 branches**, et chaque branche contient une partie différente. Aucune n'a été fusionnée.

| Branche | Auteur | Contenu | Technologie |
|---|---|---|---|
| `main` = `backEnd` | ECH-CHOURFI | API REST `BACKEND/` | Java 21, Spring Boot 4.1, PostgreSQL, JWT |
| `frontEnd` | Yasser Aboulkacem | Application web (`src/`) + copie du backend | Next.js 14, React 18, Tailwind, MediaPipe (navigateur) |
| `fitMotion` | Imrane26 | `FitMotion/` : reconnaissance d'exercices et comptage de répétitions | Python, FastAPI, TensorFlow/Keras, MediaPipe |
| `Detection_Repas` | Amine Chekkouri | `SmartNutriFit_FoodSeg/` + `FoodCNN-main/` : photo de repas → calories | Python 3.12, PyTorch, YOLOv8-seg, ViT, `http.server` |

À savoir :
- `frontEnd` et `Detection_Repas` partent de `main` et contiennent un `BACKEND/` **identique** à celui de `main` (aucune modification).
- `fitMotion` a **un historique git séparé**, sans ancêtre commun avec `main`, et ne contient pas `BACKEND/`. Pour la fusionner, il faudra `git merge --allow-unrelated-histories` ou simplement copier le dossier.
- Le README racine contient seulement `# NutriFit-`.

## 2. Analyse par partie

### 2.1 Backend (Spring Boot), dans `main`, `backEnd` et les autres branches

**Endpoints**

| Méthode | Route | Accès |
|---|---|---|
| POST | `/api/v1/auth/register`, `/api/v1/auth/login` | public |
| GET | `/api/v1/users/me` | authentifié |
| GET | `/api/v1/nutrition/my-plan` (BMR Mifflin-St Jeor, TDEE, macros) | authentifié |
| GET | `/api/v1/gyms?ville=&prixMax=`, `/api/v1/gyms/{id}` | public |
| POST, DELETE | `/api/v1/gyms` | ADMIN |

**Modèle de données** : `User` (age, taille, poids, objectif, rôle), `Gym` ↔ `Equipement` (relation N-N). Rôles : `ROLE_USER` et `ROLE_ADMIN`.

**Points à corriger**
- Le mot de passe de la base et le `jwt.secret` sont committés dans `application.properties`, et le bloc JWT y apparaît en double.
- Aucune configuration CORS n'est définie (seulement `.cors(withDefaults())`), donc le frontend sur le port 3000 sera bloqué.
- Le BMR applique toujours la formule « homme » (+5) : le modèle n'a pas de champ sexe.
- Pas de repas, d'aliments, de séances, d'avis ni de statistiques. Le frontend en a besoin (voir 3.1).
- Il n'y a qu'un seul test (`contextLoads`).

### 2.2 Frontend (Next.js), dans la branche `frontEnd`

**Pages**
- Publiques : landing, login, register.
- Application : dashboard, onboarding, profile, gyms (carte Leaflet), journal, `nutrition/analyze` et `nutrition/scan`, coach (session webcam, résumé, historique).
- Admin.

**Authentification** : le JWT est stocké dans localStorage, puis recopié dans des cookies httpOnly par `/api/auth/session`. `middleware.ts` s'en sert pour protéger les routes.

**Coach** : la détection de pose tourne **dans le navigateur** (MediaPipe WASM, environ 39 Mo committés dans `public/`). Les exercices gérés sont squat, pompes, planche et fentes. Le frontend n'appelle **pas** le service FitMotion.

**Analyse de repas** : l'image est envoyée à `POST {API}/meals/analyze`, route qui n'existe pas dans le backend. En cas d'échec, l'interface affiche de fausses détections.

**Problèmes**
- **Le build échoue** : `src/app/page.tsx` et `src/app/(app)/page.tsx` correspondent tous les deux à `/`.
- **Données fictives partout** : si l'API échoue, le login renvoie un faux token `demo-jwt-token-*` (`src/services/index.ts:103`), si bien que n'importe quel mot de passe fonctionne. Les salles, repas, statistiques et notifications sont mockés. L'interface « marche » donc même sans backend.
- Le frontend appelle `/api/...` alors que le backend expose `/api/v1/...`.
- Deux couches de services font doublon (`services/index.ts` et `services/*Api*.ts`).

### 2.3 FitMotion (reconnaissance d'exercices), dans la branche `fitMotion`

**Pipeline** : image webcam → MediaPipe Pose → angles articulaires → BiLSTM. Le modèle reconnaît squat, push-up, biceps curl, shoulder press et deadlift, puis compte les répétitions et donne un retour sur la posture.

**API FastAPI** (port 8000) :
- `GET /api/health`, `GET /api/exercises`
- `POST /api/session/start`, `POST /api/frame` (image base64, environ 10 fps), `POST /api/session/end`
- `GET /api/session/history`

Les poids des modèles (`.keras`, environ 2 Mo) sont bien dans le dépôt. Il y a des tests pytest.

**Problèmes**
- **Une clé API Mistral est en dur** dans `inference/app/llm.py:49`. Il faut la révoquer.
- L'authentification attend des **tokens Firebase**, pas le JWT du backend Spring.
- Les chemins des modèles par défaut (`config.py`) pointent vers des fichiers absents : le service ne fonctionne qu'avec les variables d'environnement définies dans le `.bat`.
- Les `.bat` codent en dur `C:\Users\admin\...\Python311`.
- Les sessions sont gardées en mémoire et l'historique dans SQLite local, donc une seule instance est possible.
- La licence est **GPL-3.0** (fork de PoseFit) : à prendre en compte si la plateforme est distribuée.
- Le module `/api/llm` (proxy Mistral) est un reste d'un autre projet.

### 2.4 Détection de repas (FoodSeg), dans la branche `Detection_Repas`

**Pipeline** : photo → segmentation YOLOv8 FoodSeg103 (104 classes) → plat reconnu par ViT Food-101 → masse estimée par FoodCNN, répartie selon la surface de chaque aliment → calories et macros via la table **Ciqual** (environ 33 aliments).

**Serveur** : `analyse_nutrition.py` est un `http.server` qui renvoie **du HTML et non du JSON**. Il écoute uniquement sur 127.0.0.1 (port 8767/8768) et traite une analyse à la fois.

**Problèmes**
- **Aucun poids de modèle dans le dépôt**, soit environ 450 Mo à récupérer à part (`CHECKPOINTS.md`). Le modèle entraîné `best.pt` n'a aucune source publique.
- Le GPU CUDA est obligatoire par défaut : sans GPU, il faut passer `--device cpu`.
- Les versions de torch se contredisent (2.11 cu128 contre 2.6 cu124).
- Les licences sont à clarifier : Ultralytics est sous AGPL-3.0.
- `FoodCNN-main` est une copie d'un dépôt tiers sous licence MIT. Il est réellement utilisé pour estimer la masse.

## 3. Pour tout réunir dans une seule plateforme

### 3.1 Architecture cible proposée

```
                 ┌──────────────────────┐
  Navigateur ──► │  frontend (Next.js)  │  :3000
                 └──────────┬───────────┘
                            │  /api/v1/*  (JWT)
                 ┌──────────▼───────────┐
                 │ backend (Spring Boot)│  :8080 ── PostgreSQL :5432
                 └─────┬───────────┬────┘
        appels internes│           │appels internes
          ┌────────────▼──┐   ┌────▼──────────────┐
          │ fitmotion     │   │ food-detection     │
          │ FastAPI :8000 │   │ FastAPI :8001 (GPU)│
          └───────────────┘   └────────────────────┘
```

Le backend reste **la seule porte d'entrée**. Il vérifie le JWT, appelle les deux services IA sur le réseau interne et enregistre les résultats (repas, séances) dans PostgreSQL. Les services Python n'ont alors plus besoin de Firebase.

### 3.2 Arborescence du dépôt unique (monorepo)

```
NutriFit/
├── backend/            ← BACKEND/ (main)
├── frontend/           ← src/, public/, package.json... (frontEnd)
├── ai/
│   ├── fitmotion/      ← FitMotion/ (fitMotion)
│   └── food-detection/ ← SmartNutriFit_FoodSeg/ + FoodCNN-main/ (Detection_Repas)
├── docs/design/        ← stitch_smart_nutrifit_design_system/ + maquettes HTML
├── docker-compose.yml  ← postgres + backend + frontend + 2 services IA
├── .env.example
└── README.md
```

### 3.3 Travaux à prévoir, par ordre

1. **Fusion git** : `main` ← `frontEnd` ← `Detection_Repas` (sans conflit attendu sur `BACKEND/`), puis `fitMotion` avec `--allow-unrelated-histories`. Déplacer ensuite les dossiers selon l'arborescence ci-dessus.
2. **Sécurité** : révoquer la clé Mistral, sortir les secrets (`jwt.secret`, mot de passe de la base, clé LLM) vers `.env`, et ajouter une configuration CORS au backend.
3. **Faire compiler le frontend** : supprimer le doublon de route `/`, passer `NEXT_PUBLIC_API_URL` à `http://localhost:8080/api/v1` et retirer les faux tokens de login.
4. **Aligner le contrat d'API frontend ↔ backend** :
   - format de réponse du login (`user{...}`) ;
   - rôles (le frontend attend aussi COACH et GYM_OWNER) ;
   - endpoints manquants : `PUT /users/me`, `/gyms/{id}/reviews`, `/meals`, `/meals/analyze`, `/foods`, `/sessions`, `/exercises`, `/stats/me`, `/notifications`.
5. **Service de détection de repas** : l'envelopper dans FastAPI (`POST /analyze` en multipart, réponse JSON au format `detections[]` attendu par le frontend), écouter sur 0.0.0.0, et fournir les poids via un volume.
6. **FitMotion** : remplacer l'authentification Firebase par une clé interne ou le JWT du backend, corriger les chemins des modèles par défaut, et choisir entre la détection navigateur (déjà dans le frontend) et la détection serveur (FitMotion, plus d'exercices et un classifieur entraîné). Les deux font en partie la même chose.
7. **Docker Compose** : un Dockerfile par service (le frontend en a déjà un) et un `compose.yaml` racine.
8. **Licences** : GPL-3.0 (FitMotion) et AGPL-3.0 (Ultralytics) imposent des obligations si la plateforme est distribuée ou exposée publiquement.
