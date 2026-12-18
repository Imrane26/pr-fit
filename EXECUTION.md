# NutriFit — Guide d'exécution

Ce guide explique comment lancer tout le projet sur Windows, étape par étape.
Les commandes sont à taper dans **PowerShell**, depuis le dossier du projet (`NutriFit`).

| Partie | Dossier | Adresse | Rôle |
|---|---|---|---|
| Base de données | `BACKEND/compose.yaml` | `localhost:5433` | PostgreSQL 16 dans Docker |
| Backend | `BACKEND/` | http://localhost:8081 | API Spring Boot (comptes, repas, séances, salles) |
| Frontend | `FRONTEND/` | http://localhost:3000 | Site Next.js |
| Coach virtuel | `FitMotion/` | http://localhost:8000 | IA de reconnaissance d'exercices |
| Détection de repas | `DETECTION_REPAS/` | http://localhost:8001 | IA photo de repas → calories |

Ordre de lancement : **base de données → backend → frontend (+ IA)**.

---

## 1. Logiciels à installer (une seule fois)

| Logiciel | Version | Pour |
|---|---|---|
| Docker Desktop | récent | la base de données |
| Java (Temurin) | 21 | le backend |
| Node.js | 18 ou plus | le frontend |
| Python | 3.11 ou 3.12 | les deux IA |
| Git | récent | récupérer le projet |

Récupérer le projet :

```powershell
git clone https://github.com/Imrane26/pr-fit.git NutriFit
cd NutriFit
```

---

## 2. Base de données (Docker)

Le fichier Docker de la base est `BACKEND/compose.yaml`. Il lance PostgreSQL 16 avec :

| Paramètre | Valeur |
|---|---|
| Hôte / port | `localhost` / `5433` |
| Base | `nutrifit_db` |
| Utilisateur | `nutrifit` |
| Mot de passe | `nutrifit_secret` |

Les données sont gardées dans le volume Docker `pgdata` (elles survivent à un redémarrage).

1. Ouvrir **Docker Desktop** et attendre qu'il indique « Engine running ».
2. Lancer la base :

```powershell
cd BACKEND
docker compose up -d
cd ..
```

Vérifier qu'elle tourne :

```powershell
docker ps
```

> Le backend lance aussi la base tout seul s'il la trouve arrêtée (module `spring-boot-docker-compose`),
> à condition que Docker Desktop soit ouvert. Le lancer à la main reste plus simple à comprendre.

Arrêter la base (les données sont conservées) :

```powershell
cd BACKEND; docker compose down; cd ..
```

Voir les tables avec une interface graphique (DBeaver, pgAdmin…) : nouvelle connexion PostgreSQL avec les
valeurs du tableau ci-dessus (port **5433**, pas 5432).

---

## 3. Backend (Spring Boot, port 8081)

```powershell
cd BACKEND
.\mvnw.cmd spring-boot:run
```

Le premier lancement télécharge les dépendances Maven (quelques minutes). Le backend est prêt quand la
console affiche `Started SmartNutriFitApplication`. Les tables sont créées automatiquement.

- Documentation de l'API (Swagger) : http://localhost:8081/swagger-ui.html
- Au premier démarrage, des données de départ sont créées : comptes de démonstration, exercices, salles.

| Compte de démonstration | E-mail | Mot de passe |
|---|---|---|
| Utilisateur | `user@smartnutrifit.fr` | `password123` |
| Administrateur | `admin@smartnutrifit.fr` | `admin123` |

Lancer les tests du backend :

```powershell
.\mvnw.cmd test
```

Laisser cette fenêtre ouverte et ouvrir un **nouveau PowerShell** pour la suite.

---

## 4. Frontend (Next.js, port 3000)

Première fois seulement, depuis la racine du projet :

```powershell
npm install
copy FRONTEND\.env.example FRONTEND\.env.local
```

`npm install` à la racine installe aussi les dépendances du dossier `FRONTEND`.
`FRONTEND/.env.local` contient les adresses du backend et des IA (les valeurs par défaut conviennent).

Lancer **seulement le site** :

```powershell
npm run dev:site
```

Puis ouvrir http://localhost:3000 et se connecter avec un compte de démonstration.

---

## 5. Les deux IA (Python) — facultatif

Sans elles, le site marche, mais les pages **Coach** et **Analyse de repas** affichent « service indisponible ».

### Installation (une seule fois)

Coach virtuel :

```powershell
cd FitMotion
python -m venv .venv
.venv\Scripts\python -m pip install -r requirements.txt
cd ..
```

Détection de repas :

```powershell
cd DETECTION_REPAS\SmartNutriFit_FoodSeg
python -m venv .venv
.venv\Scripts\python -m pip install torch torchvision --index-url https://download.pytorch.org/whl/cpu
.venv\Scripts\python -m pip install -r requirements-runtime.txt -r requirements-api.txt
cd ..\..
```

**Modèles de la détection de repas** : ils ne sont pas dans git (environ 450 Mo) mais dans la release
GitHub [`modeles-v1`](https://github.com/Imrane26/pr-fit/releases/tag/modeles-v1). Une seule commande, depuis
la racine du projet, les télécharge, les range au bon endroit et vérifie qu'ils sont intacts :

```powershell
python DETECTION_REPAS\telecharger_modeles.py
```

Le message final doit être « Les 4 modèles sont en place ». Sans Internet, on peut aussi les copier à la
main (clé USB) aux chemins indiqués dans `DETECTION_REPAS/INSTALLATION_MODELES_USB.md`.

### Lancement

Tout le site et les deux IA en une seule commande (le backend et la base se lancent à part, voir plus haut) :

```powershell
npm run dev
```

Ou chaque IA séparément :

```powershell
npm run dev:coach
```

```powershell
npm run dev:repas
```

Double-cliquer sur `lancer_nutrifit.bat` revient au même que `npm run dev`.

---

## 6. Résumé : lancement quotidien

1. Ouvrir Docker Desktop.
2. Terminal 1 — base + backend :

```powershell
cd BACKEND; docker compose up -d; .\mvnw.cmd spring-boot:run
```

3. Terminal 2 — site + IA :

```powershell
npm run dev
```

4. Ouvrir http://localhost:3000.

---

## 7. Problèmes fréquents

| Problème | Solution |
|---|---|
| `.\mvnw.cmd` n'est pas reconnu | Vous n'êtes pas dans `BACKEND` : faire `cd BACKEND` d'abord. |
| `Port 8081 was already in use` | Un ancien backend tourne encore : fermer sa fenêtre, ou `Get-NetTCPConnection -LocalPort 8081` pour trouver son processus. |
| `Connection refused` vers PostgreSQL | Docker Desktop n'est pas ouvert, ou la base n'est pas lancée (`docker compose up -d` dans `BACKEND`). |
| `Cannot run program "docker"` | Docker Desktop n'est pas installé ou pas démarré. |
| Connexion impossible, pages vides, ou « Backend injoignable » dans l'admin | Le backend n'est pas lancé, ou `NEXT_PUBLIC_API_URL` est faux dans `FRONTEND/.env.local`. |
| « Service indisponible » sur Coach / Analyse | L'IA correspondante n'est pas lancée (`npm run dev:coach` / `npm run dev:repas`). |
| « Modèles de détection manquants » | `python DETECTION_REPAS\telecharger_modeles.py` depuis la racine du projet. |
| Repartir d'une base vide | `cd BACKEND; docker compose down -v` (**efface toutes les données**), puis relancer. |
