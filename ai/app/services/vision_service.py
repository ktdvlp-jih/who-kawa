"""OpenAI Vision — 사진 → 치이카와 가상 지표."""
from __future__ import annotations

import logging
import time

from app.config import Settings
from app.services.llm_client import clamp_int, create_client, parse_json

logger = logging.getLogger("who_kawa.ai.vision")

PHOTO_SYSTEM_PROMPT = (
    "당신은 '치이카와 인격 분석 연구소'의 AI 연구원입니다. "
    "업로드된 사진(얼굴·전신·일상 사진)을 보고 유머 있지만 일관된 가상 지표를 산출합니다. "
    "실제 인물 식별·평가는 하지 말고, 사진 분위기·표정·구도·에너지를 재미있게 해석하세요. "
    "반드시 아래 JSON만 출력하세요 (0~100 정수).\n"
    '{"cuteness": int, "friendliness": int, "adventure": int, '
    '"madness": int, "appetite": int, "stress_resistance": int}'
)

METRIC_KEYS = (
    "cuteness",
    "friendliness",
    "adventure",
    "madness",
    "appetite",
    "stress_resistance",
)

# 테스트 mock 호환
_create_client = create_client
_parse_json = parse_json
_clamp_metric = clamp_int


def _call_vision(client, model: str, messages: list, use_json_mode: bool):
    kwargs = {
        "model": model,
        "messages": messages,
        "temperature": 0.5,
        "max_tokens": 1024,
    }
    if use_json_mode:
        kwargs["response_format"] = {"type": "json_object"}
    return client.chat.completions.create(**kwargs)


def analyze_photo_vision(settings: Settings, image_base64: str, mime_type: str) -> dict | None:
    """Vision API로 사진 분석. 실패 시 None (호출측에서 규칙 기반 폴백)."""
    client = create_client(settings)
    if client is None:
        return None

    model = settings.effective_vision_model
    data_url = f"data:{mime_type or 'image/jpeg'};base64,{image_base64}"

    user_text = (
        "이 사진을 보고 치이카와 세계관 기준 가상 성격 지표 6가지를 JSON 객체 하나로만 답하세요. "
        "설명 문장 없이 JSON만 출력.\n"
        '{"cuteness":0,"friendliness":0,"adventure":0,"madness":0,"appetite":0,"stress_resistance":0}'
    )

    messages = [
        {"role": "system", "content": PHOTO_SYSTEM_PROMPT},
        {
            "role": "user",
            "content": [
                {"type": "text", "text": user_text},
                {"type": "image_url", "image_url": {"url": data_url, "detail": "low"}},
            ],
        },
    ]

    try:
        logger.info("Vision photo analyze model=%s", model)
        completion = None
        last_exc = None
        for attempt in range(3):
            try:
                completion = _call_vision(client, model, messages, use_json_mode=False)
                break
            except Exception as exc:  # noqa: BLE001
                last_exc = exc
                err = str(exc)
                if "429" in err or "503" in err or "RESOURCE_EXHAUSTED" in err:
                    wait = 2**attempt
                    logger.info("Vision retry %d after %ss: %s", attempt + 1, wait, err[:120])
                    time.sleep(wait)
                    continue
                logger.info("Vision call failed: %s", err[:200])
                break
        if completion is None:
            if last_exc:
                logger.warning("Vision photo analyze failed: %s", last_exc)
            return None

        raw = completion.choices[0].message.content or ""
        finish = getattr(completion.choices[0], "finish_reason", None)
        data = parse_json(raw)
        if not data:
            logger.warning(
                "Vision JSON parse failed (finish=%s, len=%d): %s",
                finish,
                len(raw),
                raw[:300],
            )
            return None

        return {key: clamp_int(data.get(key)) for key in METRIC_KEYS} | {"source": "vision"}
    except Exception as exc:  # noqa: BLE001
        logger.warning("Vision photo analyze failed: %s", exc)
        return None
