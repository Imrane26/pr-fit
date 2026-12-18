"""Télécharge les 4 modèles de la détection de repas depuis la release GitHub du projet.

Usage, depuis la racine du projet :
    python DETECTION_REPAS\\telecharger_modeles.py

Les fichiers sont rangés aux chemins attendus par le service (port 8001) puis
vérifiés par leur empreinte SHA-256. Un fichier déjà présent et correct n'est pas
retéléchargé. Seule la bibliothèque standard de Python est utilisée.
"""
from __future__ import annotations

import hashlib
import sys
import urllib.request
from pathlib import Path

RELEASE_URL = "https://github.com/Imrane26/pr-fit/releases/download/modeles-v1"
ROOT = Path(__file__).resolve().parent  # dossier DETECTION_REPAS

# (nom du fichier dans la release, chemin local relatif à DETECTION_REPAS, SHA-256)
MODELS = [
    ("best.pt",
     "SmartNutriFit_FoodSeg/runs/segment/training_foodseg/runs/foodseg103_finetune_20epochs/weights/best.pt",
     "7ff216c3e48f079835749057f79e7c902e3b2d66e10c8512489bac0f646c6d2b"),
    ("yolov8_foodseg103.pt",
     "SmartNutriFit_FoodSeg/models/yolov8_foodseg/yolov8_foodseg103.pt",
     "d748fe6fdc83f7c3f650587ec71b42fffabdd614c2fdc5e873363468c243c855"),
    ("pytorch_model.bin",
     "SmartNutriFit_FoodSeg/models/dish_vit_food101/pytorch_model.bin",
     "33d6b7d44c0bb524fbb6f6d3b7d1f7c8d7c703b58882bf2a845355d9411f566d"),
    ("best_finetuned_combined_model.pth",
     "FoodCNN-main/best_finetuned_combined_model.pth",
     "afd8462c5908778d3d0d0bb96f59d3ea082adce17c35e62e46cd41d8df7d50ad"),
]


def sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as handle:
        for block in iter(lambda: handle.read(1 << 20), b""):
            digest.update(block)
    return digest.hexdigest()


def download(url: str, target: Path) -> None:
    partial = target.with_name(target.name + ".part")
    with urllib.request.urlopen(url, timeout=60) as response, partial.open("wb") as out:
        total = int(response.headers.get("Content-Length") or 0)
        done = 0
        while block := response.read(1 << 20):
            out.write(block)
            done += len(block)
            if total:
                print(f"\r    {done / 1e6:6.1f} / {total / 1e6:.1f} Mo", end="", flush=True)
    print()
    partial.replace(target)


def main() -> int:
    errors = 0
    for name, relative, expected in MODELS:
        target = ROOT / relative
        print(f"- {relative}")
        if target.is_file() and sha256(target) == expected:
            print("    déjà présent, OK")
            continue
        target.parent.mkdir(parents=True, exist_ok=True)
        try:
            download(f"{RELEASE_URL}/{name}", target)
        except OSError as error:
            print(f"    ÉCHEC du téléchargement : {error}")
            errors += 1
            continue
        if sha256(target) != expected:
            target.unlink()
            print("    ÉCHEC : fichier corrompu (empreinte SHA-256 différente), supprimé")
            errors += 1
        else:
            print("    téléchargé, OK")
    if errors:
        print(f"\n{errors} modèle(s) en échec. Relancez le script.")
        return 1
    print("\nLes 4 modèles sont en place. La détection de repas peut être lancée (npm run dev:repas).")
    return 0


if __name__ == "__main__":
    sys.exit(main())
