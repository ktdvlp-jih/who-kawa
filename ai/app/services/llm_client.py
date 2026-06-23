"""OpenAI-compatible LLM client helpers (OpenAI / Gemini)."""
from __future__ import annotations

import json
import logging
import re
import time
from typing import Any

from app.config import Settings

logger = logging.getLogger("who_kawa.ai.llm")

RETRYABLE_MARKERS = ("429", "503", "RESOURCE_EXHAUSTED", "UNAVAILABLE")


def create_client(settings: Settings):
    if not settings.llm_enabled:
        return None
    try:
        from openai import OpenAI

        kwargs: dict[str, Any] = {"api_key": settings.openai_api_key.strip()}
        if settings.openai_base_url.strip():
            kwargs["base_url"] = settings.openai_base_url.strip()
        return OpenAI(**kwargs)
    except Exception as exc:  # noqa: BLE001
        logger.warning("OpenAI client init failed: %s", exc)
        return None


def parse_json(content: str) -> dict | None:
    if not content or not content.strip():
        return None
    text = content.strip()

    fence = re.search(r"```(?:json)?\s*(\{.*?\})\s*```", text, re.DOTALL | re.IGNORECASE)
    if fence:
        try:
            return json.loads(fence.group(1))
        except json.JSONDecodeError:
            pass

    fence = re.match(r"^```(?:json)?\s*(.*?)\s*```$", text, re.DOTALL | re.IGNORECASE)
    if fence:
        text = fence.group(1).strip()

    try:
        return json.loads(text)
    except json.JSONDecodeError:
        pass

    start, end = text.find("{"), text.rfind("}")
    if start != -1 and end > start:
        try:
            return json.loads(text[start : end + 1])
        except json.JSONDecodeError:
            return None
    return None


def clamp_int(value: Any, lo: int = 0, hi: int = 100) -> int:
    try:
        n = int(round(float(value)))
    except (TypeError, ValueError):
        return 50
    return max(lo, min(hi, n))


def _is_retryable(exc: Exception) -> bool:
    err = str(exc)
    return any(marker in err for marker in RETRYABLE_MARKERS)


def chat_completion(
    settings: Settings,
    messages: list[dict[str, Any]],
    *,
    max_tokens: int = 1024,
    temperature: float = 0.7,
) -> str | None:
    client = create_client(settings)
    if client is None:
        return None

    model = settings.effective_chat_model
    completion = None
    last_exc: Exception | None = None

    for attempt in range(3):
        try:
            completion = client.chat.completions.create(
                model=model,
                messages=messages,
                temperature=temperature,
                max_tokens=max_tokens,
            )
            break
        except Exception as exc:  # noqa: BLE001
            last_exc = exc
            if _is_retryable(exc):
                wait = 2**attempt
                logger.info("LLM retry %d after %ss: %s", attempt + 1, wait, str(exc)[:120])
                time.sleep(wait)
                continue
            logger.warning("LLM call failed: %s", str(exc)[:200])
            return None

    if completion is None:
        if last_exc:
            logger.warning("LLM call exhausted retries: %s", last_exc)
        return None

    return (completion.choices[0].message.content or "").strip() or None
