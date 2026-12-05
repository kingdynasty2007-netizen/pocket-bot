# Purpose: Implements a common streaming interface for supported cloud AI providers.
# Responsibility: Routes requests to OpenAI, Gemini or Anthropic without persisting BYOK keys.
import json
from collections.abc import AsyncIterator

import httpx

from .config import settings

SUPPORTED_PROVIDERS = ("openai", "gemini", "anthropic")


def managed_key(provider: str) -> str | None:
    return {
        "openai": settings.openai_api_key,
        "gemini": settings.gemini_api_key,
        "anthropic": settings.anthropic_api_key,
    }.get(provider)


def provider_is_configured(provider: str) -> bool:
    return provider in SUPPORTED_PROVIDERS and bool(managed_key(provider))


async def stream_completion(
    provider: str,
    model: str,
    messages: list[dict[str, str]],
    api_key: str,
    temperature: float,
    max_output_tokens: int,
) -> AsyncIterator[str]:
    timeout = httpx.Timeout(settings.ai_request_timeout_seconds)
    async with httpx.AsyncClient(timeout=timeout) as client:
        if provider == "openai":
            async for text in _stream_openai(client, model, messages, api_key, temperature, max_output_tokens):
                yield text
        elif provider == "gemini":
            async for text in _stream_gemini(client, model, messages, api_key, temperature, max_output_tokens):
                yield text
        elif provider == "anthropic":
            async for text in _stream_anthropic(client, model, messages, api_key, temperature, max_output_tokens):
                yield text
        else:
            raise ValueError("Unsupported provider.")


def _openai_messages(messages: list[dict[str, str]]) -> list[dict[str, str]]:
    return [{"role": item["role"], "content": item["content"]} for item in messages]


async def _stream_openai(client, model, messages, key, temperature, max_tokens):
    payload = {
        "model": model,
        "messages": _openai_messages(messages),
        "temperature": temperature,
        "max_tokens": max_tokens,
        "stream": True,
    }
    async with client.stream(
        "POST",
        "https://api.openai.com/v1/chat/completions",
        headers={"Authorization": f"Bearer {key}"},
        json=payload,
    ) as response:
        response.raise_for_status()
        async for line in response.aiter_lines():
            if not line.startswith("data:"):
                continue
            raw = line[5:].strip()
            if raw == "[DONE]":
                break
            try:
                data = json.loads(raw)
                text = data["choices"][0]["delta"].get("content")
                if text:
                    yield text
            except (ValueError, KeyError, IndexError, TypeError):
                continue


async def _stream_gemini(client, model, messages, key, temperature, max_tokens):
    system_parts = [m["content"] for m in messages if m["role"] == "system"]
    contents = [
        {"role": "model" if m["role"] == "assistant" else "user", "parts": [{"text": m["content"]}]}
        for m in messages if m["role"] != "system"
    ]
    payload = {
        "contents": contents,
        "generationConfig": {"temperature": temperature, "maxOutputTokens": max_tokens},
    }
    if system_parts:
        payload["systemInstruction"] = {"parts": [{"text": "\n\n".join(system_parts)}]}
    url = f"https://generativelanguage.googleapis.com/v1beta/models/{model}:streamGenerateContent?alt=sse"
    async with client.stream("POST", url, headers={"x-goog-api-key": key}, json=payload) as response:
        response.raise_for_status()
        async for line in response.aiter_lines():
            if not line.startswith("data:"):
                continue
            try:
                data = json.loads(line[5:].strip())
                for candidate in data.get("candidates", []):
                    for part in candidate.get("content", {}).get("parts", []):
                        if part.get("text"):
                            yield part["text"]
            except (ValueError, TypeError):
                continue


async def _stream_anthropic(client, model, messages, key, temperature, max_tokens):
    system_parts = [m["content"] for m in messages if m["role"] == "system"]
    payload = {
        "model": model,
        "max_tokens": max_tokens,
        "temperature": temperature,
        "system": "\n\n".join(system_parts),
        "messages": [
            {"role": m["role"], "content": m["content"]}
            for m in messages if m["role"] != "system"
        ],
        "stream": True,
    }
    headers = {
        "x-api-key": key,
        "anthropic-version": "2023-06-01",
        "content-type": "application/json",
    }
    async with client.stream("POST", "https://api.anthropic.com/v1/messages", headers=headers, json=payload) as response:
        response.raise_for_status()
        async for line in response.aiter_lines():
            if not line.startswith("data:"):
                continue
            try:
                data = json.loads(line[5:].strip())
                if data.get("type") == "content_block_delta":
                    text = data.get("delta", {}).get("text")
                    if text:
                        yield text
            except (ValueError, TypeError):
                continue
