# Analyse des licences YOLO — 15 décembre 2026

## Conclusion
Apache-2.0 et AGPL-3.0 autorisent le transfert de copies sous conditions. Le fait de transférer par USB à un collègue pour une soutenance n'est pas interdit en soi. L'ancienne explication « deux mentions différentes donc transfert interdit » serait trop forte : la question est le périmètre et le respect des obligations, pas une interdiction de copie inhérente à ces licences.

Les deux poids ne sont pas ajoutés à ce stade : les conditions de conformité du travail couvert ne sont pas établies. Ce n'est pas une conclusion d'illégalité du transfert. Les deux fichiers autorisés précédemment restent intacts.

## Source exacte et empreintes
Original : https://huggingface.co/magnusdtd/yolov8-foodseg103/tree/cd5730d1f55638b304a9ec249931301e069d3f88
Fichier : yolov8_foodseg103.pt ; 7489863 octets ; SHA-256 d748fe6fdc83f7c3f650587ec71b42fffabdd614c2fdc5e873363468c243c855.
La fiche de cette source déclare Apache-2.0 ; elle ne contient pas de justification détaillée du périmètre de licence des composants amont. Les attributions disponibles identifient le compte magnusdtd, sans inventer un nom légal d'auteur.

Dérivé local final : SmartNutriFit_FoodSeg/runs/segment/training_foodseg/runs/foodseg103_finetune_20epochs/weights/best.pt ; 7428852 octets ; SHA-256 7ff216c3e48f079835749057f79e7c902e3b2d66e10c8512489bac0f646c6d2b. Fine-tuning local, pas un modèle nouvellement licencié par une simple sauvegarde. La chaîne des droits amont reste applicable ; la licence du dérivé n'est pas déterminée par son nom best.pt ni uniquement par le nombre d'époques.

## Pourquoi Apache et AGPL ?
Lecture locale des deux checkpoints fiables : original Ultralytics 8.3.228, champ license « AGPL-3.0 License (https://ultralytics.com/license) » ; final 8.4.203, champ license « AGPL-3.0 (https://ultralytics.com/license) ». Architecture SegmentationModel.
Inspection du code installé : Model.save et BaseTrainer.save_model inscrivent automatiquement ces mentions. Ce champ n'est ni la preuve d'une double licence offerte au choix par tous les titulaires, ni la preuve que la licence Apache de la fiche couvre les droits Ultralytics. Les champs train_args indiquent respectivement epochs=200 et epochs=20 ; epoch=-1 après préparation du checkpoint. Ce ne sont pas des journaux prouvant le nombre d'époques réellement exécutées.

## Obligations et transfert au collègue
Apache-2.0, section 4 : fournir le texte de licence, conserver les attributions pertinentes et les éventuels NOTICE, signaler les modifications. Pas d'obligation générale de publier le code source sous Apache seule.
AGPL-3.0 : conserver la licence et les avis, signaler les modifications, fournir le travail couvert sous les conditions applicables et rendre les sources correspondantes disponibles selon la forme de remise (sections 4 à 6). Une remise sur support physique peut être accompagnée des sources correspondantes sur le support ; remettre seulement un binaire et un texte AGPL ne démontre pas la conformité. La section 13 prévoit l'accès aux sources pour les utilisateurs interagissant à distance avec une version modifiée lorsqu'elle s'applique.
Le texte AGPL n'impose pas de publier au monde entier toute copie privée uniquement parce qu'elle existe. La page Ultralytics défend cependant une interprétation large pour ses modèles et applications dérivées : projet ouvert AGPL ou licence Enterprise. Il faut distinguer cette position du fournisseur et le texte de licence. Le périmètre juridique du travail dérivé ne se déduit pas automatiquement de l'ensemble d'un dépôt ; les travaux simplement agrégés et séparables ne sont pas automatiquement relicenciés.
Être deux étudiants du même projet ne suffit pas à prouver qu'il s'agit d'un usage au sein d'une seule entité juridique. Je ne m'appuie donc pas sur une exemption supposée de partage interne. Le seul caractère non commercial ne supprime pas les obligations.

## Ce qui manque exactement pour finaliser
1. Déterminer et autoriser la licence du code original couvert par l'intégration YOLO : le module livré n'a pas de licence AGPL propre explicitement accordée. Un dépôt visible publiquement n'est pas en soi une autorisation de redistribution sous AGPL. Il faut l'accord des titulaires concernés ; aucune contribution de collègue n'est relicenciée ici.
2. Identifier puis fournir les sources correspondantes du travail couvert et les scripts/configurations nécessaires, avec leurs notices : inference, architecture/dependance versionnée, modifications et entraînement pertinent selon le périmètre retenu. Les sources nécessaires ne doivent pas être remplacées par une simple liste de poids. Ne pas inclure automatiquement les datasets ou secrets.
3. Clarifier auprès du mainteneur FoodSeg103 le périmètre de sa déclaration Apache concernant le poids amont, ou faire valider une remise conforme aux obligations AGPL applicables sans prétendre qu'Apache les élimine. Une confirmation Enterprise serait une autre voie si le projet doit rester propriétaire ; aucune licence Enterprise n'est constatée.

Une fois cette voie choisie et les droits/sources correspondants confirmés, les deux poids peuvent être remis avec le dossier de conformité et leurs SHA-256. Une autorisation spéciale de copier n'est pas nécessaire si toutes les conditions d'une licence applicable sont déjà respectées ; ce rapport ne présume simplement pas leur respect sans éléments.

## Références
- Source exacte : https://huggingface.co/magnusdtd/yolov8-foodseg103/tree/cd5730d1f55638b304a9ec249931301e069d3f88
- Apache 2.0 section 4 : https://www.apache.org/licenses/LICENSE-2.0
- AGPL 3.0 sections 1, 4, 5, 6 et 13 : https://www.gnu.org/licenses/agpl-3.0.html ; texte local LICENSES/YOLO-ULTRALYTICS-AGPL-3.0.txt
- Position Ultralytics : https://www.ultralytics.com/license

Aucun checkpoint, code original ou dépôt modifié. Aucun push. Ce document constate les éléments vérifiables et les conditions non établies, sans remplacer une analyse juridique du périmètre combiné.
