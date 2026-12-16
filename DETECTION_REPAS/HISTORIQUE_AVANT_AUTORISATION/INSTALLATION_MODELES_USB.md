# Installation des modèles par USB

## État : paquet incomplet, deux modèles sur quatre
FoodCNN et ViT sont copiés et vérifiés. Les deux YOLO restent absents car la conformité des licences et des sources correspondantes n’est pas établie. Les mentions Apache/AGPL ne sont pas, à elles seules, une interdiction de partage. Voir LICENCES_YOLO_ANALYSE.md. Le pipeline ne pourra pas démarrer complètement avant de disposer des deux YOLO aux chemins exacts indiqués ci-dessous. Ne pas substituer un autre best.pt.

## Installation sur le PC du collègue
1. Cloner le code dans un chemin court, par exemple C:\dev\NutriFit- :
```powershell
git clone --branch Detection_Repas --single-branch https://github.com/Yazidmsitta/NutriFit-.git C:\dev\NutriFit-
```
2. Depuis le dossier USB, copier les dossiers SmartNutriFit_FoodSeg et FoodCNN-main dans la RACINE du dépôt cloné. Fusionner uniquement ces deux dossiers ; ils doivent rester frères. Les chemins relatifs du tableau sont relatifs à cette racine, pas au sous-dossier Python. Aucun remplacement de BACKEND ou frontEnd.
3. Les fichiers présents sont exactement les deux poids listés « Copié et vérifié ». La version facultative YOLO 44 époques ne remplace pas la version finale 20 époques.
4. Suivre INSTALLATION_SMART_NUTRIFIT.md du dépôt pour installer Python et les dépendances. Configurer sa propre clé Gemini dans son terminal ; aucune clé ni fichier .env n'est fourni.
5. Après clarification des licences et récupération des deux YOLO, depuis SmartNutriFit_FoodSeg :
```powershell
.\.venv\Scripts\python.exe -B verify_model_files.py
.\.venv\Scripts\python.exe -B analyse_nutrition.py --port 8768 --photo-workflow --device cuda:0
```
Ouvrir http://127.0.0.1:8768/photo . Un PC sans CUDA peut utiliser --device cpu, plus lentement.

## Fichiers et intégrité
| Chemin relatif à la racine du dépôt | Octets | SHA-256 | État |
|---|---:|---|---|
| `SmartNutriFit_FoodSeg/runs/segment/training_foodseg/runs/foodseg103_finetune_20epochs/weights/best.pt` | 7428852 | `7ff216c3e48f079835749057f79e7c902e3b2d66e10c8512489bac0f646c6d2b` | Absent — licence à clarifier |
| `SmartNutriFit_FoodSeg/models/yolov8_foodseg/yolov8_foodseg103.pt` | 7489863 | `d748fe6fdc83f7c3f650587ec71b42fffabdd614c2fdc5e873363468c243c855` | Absent — licence à clarifier |
| `SmartNutriFit_FoodSeg/models/dish_vit_food101/pytorch_model.bin` | 343584369 | `33d6b7d44c0bb524fbb6f6d3b7d1f7c8d7c703b58882bf2a845355d9411f566d` | Copié et vérifié |
| `FoodCNN-main/best_finetuned_combined_model.pth` | 87568170 | `afd8462c5908778d3d0d0bb96f59d3ea082adce17c35e62e46cd41d8df7d50ad` | Copié et vérifié |

Pour contrôler un fichier après transfert, utiliser Get-FileHash -Algorithm SHA256 avec son chemin et comparer au tableau. VERIFICATION_MODELES.json conserve aussi les tailles et empreintes des quatre sources contrôlées. LICENSES contient les licences et attributions à conserver avec ces copies.

Aucun entraînement ni changement du projet original. Aucun secret, photo, historique de conversation ou donnée personnelle n'est inclus. Ce paquet ne constitue pas une validation de précision des modèles. Les droits YOLO restent à clarifier avant transmission : contacter le mainteneur sur les conditions exactes des poids et du dérivé, puis respecter les obligations applicables ; le transfert USB ne les dispense pas.
