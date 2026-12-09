"""Sends fake logs to LogSense AI.  Usage: python generate_logs.py [--burst]"""
import random, sys, time
from datetime import datetime, timezone
import requests

URL = "http://localhost:8080/api/v1/logs/ingest"
APPS = ["Payment-Service", "Auth-Service", "Order-Service"]
NORMAL = [("INFO", "User login successful"), ("INFO", "Order placed"), ("WARNING", "API response time exceeded"),
          ("ERROR", "Database connection failed"), ("ERROR", "Payment service unavailable")]
burst = "--burst" in sys.argv

print("Sending logs... Ctrl+C to stop", "(BURST mode)" if burst else "")
while True:
    if burst:
        level, msg, app = "ERROR", "Payment service unavailable", "Payment-Service"
    else:
        level, msg = random.choices(NORMAL, weights=[50, 30, 10, 5, 5])[0]
        app = random.choice(APPS)
    body = {"applicationName": app, "level": level, "message": msg,
            "timestamp": datetime.now(timezone.utc).isoformat()}
    try:
        print(requests.post(URL, json=body, timeout=5).status_code, level, msg)
    except requests.RequestException as e:
        print("Backend not reachable:", e)
    time.sleep(0.1 if burst else random.uniform(0.3, 1.5))
