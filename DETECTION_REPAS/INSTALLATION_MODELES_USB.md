# Smart NutriFit — installation des quatre modèles USB

## Récupérer le code
```powershell
git clone --branch Detection_Repas --single-branch https://github.com/Yazidmsitta/NutriFit-.git C:\dev\NutriFit-
```
Commit vérifié : f82211fb9bf25bd6f0ed08bc76674d76eff9dda2. Utiliser un chemin court pour éviter les limites Windows.

## Copier les modèles
Depuis ce dossier USB, copier ses dossiers SmartNutriFit_FoodSeg et FoodCNN-main dans C:\dev\NutriFit- en fusionnant ces deux dossiers. Ils restent frères. Ne rien copier dans BACKEND ou frontEnd. Chaque chemin du tableau est relatif à C:\dev\NutriFit- :

| Chemin exact relatif au dépôt | Octets | SHA-256 |
|---|---:|---|
| `SmartNutriFit_FoodSeg/runs/segment/training_foodseg/runs/foodseg103_finetune_20epochs/weights/best.pt` | 7428852 | `7ff216c3e48f079835749057f79e7c902e3b2d66e10c8512489bac0f646c6d2b` |
| `SmartNutriFit_FoodSeg/models/yolov8_foodseg/yolov8_foodseg103.pt` | 7489863 | `d748fe6fdc83f7c3f650587ec71b42fffabdd614c2fdc5e873363468c243c855` |
| `SmartNutriFit_FoodSeg/models/dish_vit_food101/pytorch_model.bin` | 343584369 | `33d6b7d44c0bb524fbb6f6d3b7d1f7c8d7c703b58882bf2a845355d9411f566d` |
| `FoodCNN-main/best_finetuned_combined_model.pth` | 87568170 | `afd8462c5908778d3d0d0bb96f59d3ea082adce17c35e62e46cd41d8df7d50ad` |

Conserver LICENSES et SOURCES_CORRESPONDANTES avec la remise, dans un emplacement de votre choix. Ils contiennent les droits, notices, attributions et sources accompagnant les poids. HISTORIQUE_AVANT_AUTORISATION conserve les constats antérieurs ; ils ne décrivent pas l'état actuel.

## Installer et vérifier
Suivre INSTALLATION_SMART_NUTRIFIT.md du dépôt pour Python 3.12 et les dépendances. Puis :
```powershell
Set-Location C:\dev\NutriFit-\SmartNutriFit_FoodSeg
.\.venv\Scripts\python.exe -B verify_model_files.py
.\.venv\Scripts\python.exe -B analyse_nutrition.py --port 8768 --photo-workflow --device cuda:0
```
Ouvrir http://127.0.0.1:8768/photo . Sans CUDA, utiliser --device cpu. L'ancien checkpoint YOLO 44 époques est facultatif et n'est pas inclus ; le YOLO original sert aussi à vérifier la taxonomie. Aucun entraînement nécessaire.

Configurer sa propre clé Gemini via les variables GEMINI_API_KEY et GEMINI_MODEL=gemini-flash-latest si le chatbot est souhaité. Aucune clé ni fichier .env n'est inclus. Les estimations nutritionnelles restent expérimentales. L'installation neuve des dépendances sur le PC du collègue n'a pas été exécutée.

Get-FileHash -Algorithm SHA256 permet de contrôler les poids après transfert. VERIFICATION_MODELES.json et SHA256SUMS.txt enregistrent les empreintes. Les sources de secours sont jointes hors des dossiers d'installation. Aucun push ni modification des projets originaux réalisés pour ce paquet.
