# Purpose: Protects Pocket Bot API routes with a deployment-specific bearer token.
# Responsibility: Rejects unauthorised requests without exposing the configured secret.
import hmac
from fastapi import Depends, HTTPException, status
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer

from .config import settings

bearer = HTTPBearer(auto_error=False)


def require_access_token(
    credentials: HTTPAuthorizationCredentials | None = Depends(bearer),
) -> None:
    supplied = credentials.credentials if credentials else ""
    if not supplied or not hmac.compare_digest(supplied, settings.pocket_bot_access_token):
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="A valid Pocket Bot access token is required.",
            headers={"WWW-Authenticate": "Bearer"},
        )
