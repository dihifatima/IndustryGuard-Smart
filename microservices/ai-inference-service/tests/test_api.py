import numpy as np
from fastapi.testclient import TestClient

from app.main import app

SEQ = np.sin(np.linspace(0, 50, 500)).tolist()


def test_predict_les_deux_modeles():
    with TestClient(app) as client:
        for name in ("cnn1d", "tcn"):
            r = client.post("/ai/predict", json={"model": name, "sequence": SEQ})
            assert r.status_code == 200
            assert abs(sum(r.json()["probabilities"]) - 1) < 1e-4


def test_sequences_invalides():
    with TestClient(app) as client:
        for seq in (SEQ[:100], [1.0] * 500):
            assert client.post("/ai/predict", json={"sequence": seq}).status_code == 422
