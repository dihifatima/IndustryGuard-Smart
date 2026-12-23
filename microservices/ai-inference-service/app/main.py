from contextlib import asynccontextmanager

from fastapi import FastAPI, HTTPException

from app.predictor import registry
from app.schemas import PredictRequest, PredictResponse


@asynccontextmanager
async def lifespan(_: FastAPI):
    registry.load()
    yield


# Préfixe /ai : correspond à la route "ai-inference-route" de la gateway
app = FastAPI(
    title="ai-inference",
    lifespan=lifespan,
    docs_url="/ai/docs",
    openapi_url="/ai/openapi.json",
)


@app.get("/ai/health")
def health():
    return {"status": "UP", "models": sorted(registry.models)}


@app.get("/ai/models")
def models():
    return registry.meta


@app.post("/ai/predict", response_model=PredictResponse)
def predict(req: PredictRequest):
    try:
        return registry.predict(req.dataset, req.model, req.sequence)
    except KeyError:
        raise HTTPException(404, f"Modèle non chargé : {req.dataset}/{req.model}")
    except ValueError as e:
        raise HTTPException(422, str(e))