"""LogSense AI analysis service (rule-based anomaly detection, v0.1)."""
import os
import statistics
from collections import Counter
from datetime import datetime

import requests
from fastapi import FastAPI, HTTPException

BACKEND = os.getenv("BACKEND_URL", "http://localhost:8080")
app = FastAPI(title="LogSense AI Analysis Service")


@app.get("/health")
def health():
    return {"status": "ok"}


@app.get("/analyze")
def analyze(limit: int = 1000, threshold: float = 2.0):
    """Bucket errors per minute; flag the latest minute if it is far above the average."""
    try:
        logs = requests.get(f"{BACKEND}/api/v1/logs", params={"limit": limit}, timeout=10).json()
    except requests.RequestException as e:
        raise HTTPException(502, f"Backend not reachable: {e}")

    errors = [l for l in logs if l["level"] in ("ERROR", "CRITICAL")]
    per_minute = Counter(datetime.fromisoformat(l["timestamp"].replace("Z", "+00:00")).strftime("%Y-%m-%d %H:%M")
                         for l in errors)
    top_messages = Counter(l["message"] for l in errors).most_common(5)
    by_app = Counter(l["applicationName"] for l in errors)

    anomaly = False
    detail = "Not enough data"
    if len(per_minute) >= 3:
        buckets = sorted(per_minute.items())
        *history, (last_minute, last_count) = buckets
        values = [c for _, c in history]
        mean, std = statistics.mean(values), statistics.pstdev(values)
        limit_value = mean + threshold * max(std, 1)
        anomaly = last_count > limit_value
        detail = f"Latest minute {last_minute}: {last_count} errors (normal ~{mean:.1f}, limit {limit_value:.1f})"

    return {
        "total_logs": len(logs), "total_errors": len(errors),
        "anomaly_detected": anomaly, "detail": detail,
        "top_error_messages": top_messages, "errors_by_application": dict(by_app),
    }
