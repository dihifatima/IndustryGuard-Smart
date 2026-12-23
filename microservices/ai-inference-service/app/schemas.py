from typing import Literal

from pydantic import BaseModel, ConfigDict, Field


class PredictRequest(BaseModel):
    model_config = ConfigDict(protected_namespaces=())

    dataset: Literal["forda", "cwru_p1", "cwru_p2"] = "forda"
    model: Literal["cnn1d", "tcn"] = "tcn"
    sequence: list[float] = Field(..., min_length=2, max_length=10000)


class PredictResponse(BaseModel):
    model_config = ConfigDict(protected_namespaces=())

    dataset: str
    model: str
    classe: int
    label: str
    score: float
    probabilities: list[float]
    latence_ms: float