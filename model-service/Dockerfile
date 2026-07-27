FROM python:3.12-slim
WORKDIR /app
COPY requirements.txt .

# Split into separate layers so a mid-build network failure (common with
# xgboost's ~100MB wheel on a slow connection) doesn't force re-downloading
# packages that already succeeded - each RUN below is cached independently.
# --default-timeout and --retries make pip more patient with slow/unstable links.
RUN pip install --no-cache-dir --default-timeout=200 --retries=10 fastapi "uvicorn[standard]" pydantic joblib
RUN pip install --no-cache-dir --default-timeout=200 --retries=10 numpy pandas
RUN pip install --no-cache-dir --default-timeout=200 --retries=10 scikit-learn
RUN pip install --no-cache-dir --default-timeout=200 --retries=10 xgboost
RUN pip install --no-cache-dir --default-timeout=200 --retries=10 shap

COPY app.py .
EXPOSE 8000
CMD ["uvicorn", "app:app", "--host", "0.0.0.0", "--port", "8000"]