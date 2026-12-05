# Purpose: Exposes the Pocket Bot AI API, authentication, provider routing and chat history.
# Responsibility: Serves authenticated streaming chat and persists conversations without saving API keys.
import asyncio
import json
from datetime import datetime, timezone
from uuid import uuid4

from fastapi import Depends, FastAPI, HTTPException, Query
from fastapi.responses import StreamingResponse
from pydantic import BaseModel, Field
from sqlalchemy import select
from sqlalchemy.orm import Session

from .config import settings
from .db import Conversation, Message, get_session, initialise_database
from .providers import SUPPORTED_PROVIDERS, managed_key, provider_is_configured, stream_completion
from .security import require_access_token

app = FastAPI(title="Pocket Bot API", version="0.1.0")


@app.on_event("startup")
def startup() -> None:
    initialise_database()


class ChatMessage(BaseModel):
    role: str = Field(pattern="^(system|user|assistant)$")
    content: str = Field(min_length=1, max_length=100000)


class ChatRequest(BaseModel):
    provider: str = Field(pattern="^(openai|gemini|anthropic)$")
    model: str = Field(min_length=1, max_length=120)
    credential_mode: str = Field(default="managed", pattern="^(managed|byok)$")
    api_key: str | None = Field(default=None, min_length=8, max_length=500)
    conversation_id: str | None = None
    messages: list[ChatMessage] = Field(min_length=1, max_length=100)
    temperature: float = Field(default=0.7, ge=0, le=2)
    max_output_tokens: int = Field(default=2048, ge=1, le=16000)


@app.get("/health")
def health():
    return {"status": "ok", "service": "pocket-bot-api"}


@app.get("/v1/providers", dependencies=[Depends(require_access_token)])
def list_providers():
    return {
        "providers": [
            {
                "id": provider,
                "name": {"openai": "OpenAI", "gemini": "Google Gemini", "anthropic": "Anthropic"}[provider],
                "managed_available": provider_is_configured(provider),
                "byok_supported": True,
            }
            for provider in SUPPORTED_PROVIDERS
        ]
    }


@app.get("/v1/conversations", dependencies=[Depends(require_access_token)])
def list_conversations(
    limit: int = Query(default=30, ge=1, le=100),
    session: Session = Depends(get_session),
):
    rows = session.scalars(
        select(Conversation).order_by(Conversation.updated_at.desc()).limit(limit)
    ).all()
    return [
        {"id": row.id, "title": row.title, "created_at": row.created_at, "updated_at": row.updated_at}
        for row in rows
    ]


@app.get("/v1/conversations/{conversation_id}", dependencies=[Depends(require_access_token)])
def get_conversation(conversation_id: str, session: Session = Depends(get_session)):
    row = session.get(Conversation, conversation_id)
    if not row:
        raise HTTPException(status_code=404, detail="Conversation not found.")
    return {
        "id": row.id,
        "title": row.title,
        "messages": [
            {"id": m.id, "role": m.role, "content": m.content, "provider": m.provider,
             "model": m.model, "created_at": m.created_at}
            for m in row.messages
        ],
    }


@app.post("/v1/chat/stream", dependencies=[Depends(require_access_token)])
async def chat_stream(payload: ChatRequest, session: Session = Depends(get_session)):
    if payload.credential_mode == "managed":
        api_key = managed_key(payload.provider)
        if not api_key:
            raise HTTPException(status_code=503, detail=f"{payload.provider} is not configured for managed use.")
    else:
        api_key = payload.api_key
        if not api_key:
            raise HTTPException(status_code=422, detail="A provider API key is required for BYOK mode.")

    conversation_id = payload.conversation_id or str(uuid4())
    conversation = session.get(Conversation, conversation_id)
    if conversation is None:
        conversation = Conversation(id=conversation_id, title=" ".join(
            next((m.content for m in payload.messages if m.role == "user"), "New chat").split()[:8]
        )[:160])
        session.add(conversation)

    latest_user = next((m for m in reversed(payload.messages) if m.role == "user"), None)
    if latest_user is None:
        raise HTTPException(status_code=422, detail="At least one user message is required.")

    session.add(Message(
        id=str(uuid4()), conversation_id=conversation_id, role="user",
        content=latest_user.content, provider=payload.provider, model=payload.model,
    ))
    conversation.updated_at = datetime.now(timezone.utc)
    session.commit()

    provider_messages = [m.model_dump() for m in payload.messages]

    async def events():
        answer_parts: list[str] = []
        try:
            yield "data: " + json.dumps({"type": "start", "conversation_id": conversation_id}) + "\n\n"
            async for part in stream_completion(
                payload.provider, payload.model, provider_messages, api_key,
                payload.temperature, payload.max_output_tokens,
            ):
                answer_parts.append(part)
                yield "data: " + json.dumps({"type": "delta", "text": part}) + "\n\n"

            answer = "".join(answer_parts)
            if answer:
                session.add(Message(
                    id=str(uuid4()), conversation_id=conversation_id, role="assistant",
                    content=answer, provider=payload.provider, model=payload.model,
                ))
                conversation.updated_at = datetime.now(timezone.utc)
                session.commit()
            yield "data: " + json.dumps({"type": "done", "conversation_id": conversation_id}) + "\n\n"
        except asyncio.CancelledError:
            session.rollback()
            raise
        except Exception:
            session.rollback()
            # Provider error details are intentionally not returned because they may contain sensitive request data.
            yield "data: " + json.dumps({"type": "error", "message": "The AI provider request failed. Check provider configuration and try again."}) + "\n\n"
        finally:
            session.close()

    return StreamingResponse(
        events(),
        media_type="text/event-stream",
        headers={"Cache-Control": "no-cache", "X-Accel-Buffering": "no"},
    )
