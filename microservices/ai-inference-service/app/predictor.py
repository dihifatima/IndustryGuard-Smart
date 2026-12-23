import json
import os
import time
from pathlib import Path

import numpy as np

MODELS_DIR = Path(os.getenv("MODELS_DIR", "models"))


class Registry:
    """Charge les modèles une seule fois, au démarrage."""

    def __init__(self):
        self.models = {}
        self.meta = {}


    def load(self, models_dir: Path = MODELS_DIR):
        import keras

        self.meta = json.loads((models_dir / "metadata.json").read_text(encoding="utf-8"))
        for dataset, ds in self.meta["datasets"].items():
            for name, info in ds["models"].items():
                model = keras.models.load_model(models_dir / info["file"], compile=False)
                # Préchauffage : évite une latence anormale à la première requête
                model(np.zeros((1, ds["length"], 1), np.float32), training=False)
                self.models[f"{dataset}/{name}"] = model

    def predict(self, dataset: str, name: str, sequence: list[float]) -> dict:
        key = f"{dataset}/{name}"
        if key not in self.models:
            raise KeyError(key)

        ds = self.meta["datasets"][dataset]
        length = ds["length"]
        x = np.asarray(sequence, dtype=np.float32)
        if x.shape != (length,):
            raise ValueError(f"La séquence doit contenir {length} valeurs (reçu : {x.size}).")
        if not np.isfinite(x).all():
            raise ValueError("La séquence contient des valeurs NaN ou infinies.")
        std = x.std()
        if std < 1e-8:
            raise ValueError("Séquence constante : signal inexploitable.")
        x = (x - x.mean()) / std  # z-score par séquence, comme à l'entraînement

        start = time.perf_counter()
        proba = np.asarray(self.models[key](x[None, :, None], training=False))[0]
        latency = (time.perf_counter() - start) * 1000


        k = int(proba.argmax())
        return {
            "dataset": dataset,
            "model": name,
            "classe": k,
            "label": ds["classes"][k],
            "score": float(proba[k]),
            "probabilities": [float(p) for p in proba],
            "latence_ms": round(latency, 2),
        }


registry = Registry()