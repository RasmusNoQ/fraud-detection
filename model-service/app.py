"""
model-service/app.py
----------------------
Wraps the trained fraud_xgb_model.joblib behind a REST endpoint the
Spring Boot backend calls per transaction. Applies the exact same
feature engineering used at training time (features.py in the main
fraud_system project) so a live transaction is scored consistently
with how the model was trained.

Endpoints:
    POST /score   - score a single transaction, returns probability +
                    top SHAP reasons (for the notification/case file)
    GET  /health  - liveness check for docker-compose 
"""
import os
from datetime import datetime, timezone

import joblib
import numpy as np
import pandas as pd
import shap
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field

MODEL_PATH = os.environ.get("MODEL_PATH", "artifacts/fraud_xgb_model.joblib")
ENCODERS_PATH = os.environ.get("ENCODERS_PATH", "artifacts/label_encoders.joblib")

app = FastAPI(title="Fraud Model Scoring Service")

model = joblib.load(MODEL_PATH)
encoders = joblib.load(ENCODERS_PATH)
explainer = shap.TreeExplainer(model)

# Must match feature_cols from train_model.py / features.py exactly (order matters for XGBoost)
FEATURE_COLS = (
    [f"V{i+1}" for i in range(28)]
    + ["CustomerAge", "AccountTenureMonths", "IsNewBeneficiary", "DeviceChangeFlag",
       "IsNightTransaction", "HourOfDay", "AmountLog", "HighRiskHour",
       "NewBeneficiary_x_LargeAmt", "State_enc", "Channel_enc", "TransactionType_enc"]
)


class Transaction(BaseModel):
    transaction_id: str
    timestamp: datetime = Field(default_factory=lambda: datetime.now(timezone.utc))
    amount: float
    state: str
    channel: str
    transaction_type: str
    customer_age: int
    account_tenure_months: int
    is_new_beneficiary: bool
    device_change_flag: bool
    is_night_transaction: bool
    # V1-V28: anonymized PCA-style features from your fraud/velocity feature
    # pipeline upstream. They are accepted directly; in a real
    # system these would come from a feature store, not the caller.
    v_features: list[float] = Field(min_length=28, max_length=28)


class ScoreResponse(BaseModel):
    transaction_id: str
    fraud_probability: float
    predicted_fraud: bool
    top_reasons: list[dict]


def safe_encode(encoder, value: str) -> int:
    """Falls back to a neutral code for categories the encoder has never
    seen (e.g. a new state added after training) rather than raising -
    a live system must degrade gracefully, not 500 on an unseen category."""
    if value in encoder.classes_:
        return int(encoder.transform([value])[0])
    return int(len(encoder.classes_) // 2)  # neutral middle code


def build_feature_row(tx: Transaction) -> pd.DataFrame:
    hour_of_day = tx.timestamp.hour
    amount_log = np.log1p(tx.amount)
    high_risk_hour = 1 if (hour_of_day < 5 or hour_of_day >= 22) else 0
    # NewBeneficiary_x_LargeAmt was derived at train time using a 90th percentile
    # amount cutoff over the training set. NGN 300,000 approximates that cutoff
    # for this synthetic dataset 
    large_amount_cutoff = 300000
    new_ben_x_large = 1 if (tx.is_new_beneficiary and tx.amount > large_amount_cutoff) else 0

    row = {f"V{i+1}": tx.v_features[i] for i in range(28)}
    row.update({
        "CustomerAge": tx.customer_age,
        "AccountTenureMonths": tx.account_tenure_months,
        "IsNewBeneficiary": int(tx.is_new_beneficiary),
        "DeviceChangeFlag": int(tx.device_change_flag),
        "IsNightTransaction": int(tx.is_night_transaction),
        "State_enc": safe_encode(encoders["State"], tx.state),
        "Channel_enc": safe_encode(encoders["Channel"], tx.channel),
        "TransactionType_enc": safe_encode(encoders["TransactionType"], tx.transaction_type),
        "HourOfDay": hour_of_day,
        "AmountLog": amount_log,
        "HighRiskHour": high_risk_hour,
        "NewBeneficiary_x_LargeAmt": new_ben_x_large,
    })
    return pd.DataFrame([row], columns=FEATURE_COLS)


@app.get("/health")
def health():
    return {"status": "ok"}


@app.post("/score", response_model=ScoreResponse)
def score(tx: Transaction):
    try:
        X = build_feature_row(tx)
    except Exception as e:
        raise HTTPException(status_code=400, detail=f"Feature construction failed: {e}")

    proba = float(model.predict_proba(X)[:, 1][0])
    threshold = 0.35  # mirrors the tuned operating threshold from train_model.py; adjust via env var in prod
    predicted_fraud = proba >= threshold

    shap_values = explainer.shap_values(X)[0]
    ranked = sorted(zip(FEATURE_COLS, shap_values), key=lambda t: -abs(t[1]))[:5]
    top_reasons = [{"feature": f, "shap_value": float(v)} for f, v in ranked]

    return ScoreResponse(
        transaction_id=tx.transaction_id,
        fraud_probability=round(proba, 4),
        predicted_fraud=predicted_fraud,
        top_reasons=top_reasons,
    )