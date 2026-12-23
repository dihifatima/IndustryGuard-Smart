# ai-inference (FastAPI) : CNN 1D et TCN sur FordA

## 1. Modèles
Le dossier `models/` doit contenir :

    forda_cnn1d.keras
    forda_tcn.keras
    metadata.json

Pour les régénérer : sur Kaggle, ajouter en Input les résultats contenant les fichiers
`.weights.h5` et `forda_final.json`, exécuter `notebook/export_models.py` dans une cellule
(GPU non nécessaire), puis décompresser `export_models.zip` dans `models/`.

## 2. Lancer avec Docker
Le service est déclaré dans `docker/docker-compose-base.yml`.
Depuis la racine `IndustryGuard-Smart`, Docker Desktop démarré :

    docker compose -f docker/docker-compose-infra.yml -f docker/docker-compose-base.yml up -d --build ai-inference

Consulter les logs :

    docker compose -f docker/docker-compose-infra.yml -f docker/docker-compose-base.yml logs --tail=50 ai-inference

- Santé : http://localhost:8000/ai/health
- Swagger : http://localhost:8000/ai/docs
- Via la gateway : `POST http://localhost:9000/ai/predict`, avec un token Keycloak (rôle ADMIN ou MANAGER)

## 3. Contrat
`POST /ai/predict`

Requête (`model` : `tcn` par défaut, ou `cnn1d`) :

    {"model": "tcn", "sequence": [500 valeurs]}

La liste doit contenir exactement 500 nombres.

Réponse :

    {model, classe, label, score, probabilities, latence_ms}

## 4. Tests
Depuis `microservices/ai-inference-service`, avec les modèles présents dans `models/` :

    pip install -r requirements-dev.txt
    python -m pytest