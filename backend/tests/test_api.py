# Purpose: Verifies the API health check, access-token protection and provider catalogue.
# Responsibility: Catches basic backend regressions without making paid AI requests.
import os
import sys
from pathlib import Path

os.environ.setdefault("POCKET_BOT_ACCESS_TOKEN", "test-access-token")
os.environ.setdefault("DATABASE_URL", "sqlite:///./test_pocket_bot.db")
sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from fastapi.testclient import TestClient
from app.main import app

client = TestClient(app)


def test_health_is_public():
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json()["status"] == "ok"


def test_provider_catalogue_requires_authentication():
    response = client.get("/v1/providers")
    assert response.status_code == 401


def test_provider_catalogue_accepts_access_token():
    response = client.get(
        "/v1/providers",
        headers={"Authorization": f"Bearer {os.environ['POCKET_BOT_ACCESS_TOKEN']}"},
    )
    assert response.status_code == 200
    ids = {item["id"] for item in response.json()["providers"]}
    assert ids == {"openai", "gemini", "anthropic"}
    assert all(item["byok_supported"] for item in response.json()["providers"])
