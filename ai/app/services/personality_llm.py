"""LLM — 캐릭터 매칭 · 리포트 · 운세."""
from __future__ import annotations

import logging
from typing import Any

from app.config import Settings
from app.services.llm_client import chat_completion, clamp_int, parse_json
from app.services.personality_service import CHARACTERS, CHARACTER_LABELS

logger = logging.getLogger("who_kawa.ai.personality_llm")

MATCH_SYSTEM = (
    "당신은 '치이카와 인격 분석 연구소'의 AI 연구원입니다. "
    "사진 가상 지표와 성격 검사 점수를 바탕으로 치이카와 세계관 캐릭터 유사도를 분석합니다. "
    "유머 있지만 일관된 과학(?) 톤을 유지하세요. "
    "반드시 JSON 객체 하나만 출력하세요.\n"
    '{"primary_character":"USAGI","similarities":{"CHIIKAWA":0,"HACHIWARE":0,'
    '"USAGI":0,"MOMONGA":0,"KURIMANJU":0},'
    '"happiness":{"happiness":0,"sociability":0,"cuteness":0,"survival":0}}\n'
    "primary_character는 CHIIKAWA|HACHIWARE|USAGI|MOMONGA|KURIMANJU 중 하나. "
    "similarities·happiness 값은 0~99 정수."
)

REPORT_SYSTEM = (
    "당신은 '치이카와 인격 분석 연구소'의 수석 연구원입니다. "
    "분석 데이터를 바탕으로 가짜 학술 논문 톤의 리포트를 한국어로 작성하세요. "
    "진지한 척 하지만 밈·유머·치이카와 세계관 농담을 섞으세요. "
    "4~8문장, 줄바꿈으로 단락을 나누세요. JSON 없이 본문만 출력."
)

FORTUNE_SYSTEM = (
    "당신은 '치이카와 인격 분석 연구소'의 오늘의 운세 담당 AI입니다. "
    "캐릭터 정체성과 행복 지수를 반영해 오늘의 운세를 한국어로 1~2문장 작성하세요. "
    "가볍고 유머 있게, 편의점·디저트·친구·갑작스러운 행동 등 치이카와 밈을 활용하세요. "
    "JSON 없이 운세 문장만 출력."
)


def _format_metrics(photo_metrics: dict[str, int]) -> str:
    labels = {
        "cuteness": "귀여움",
        "friendliness": "친화력",
        "adventure": "모험심",
        "madness": "광기",
        "appetite": "식탐",
        "stress_resistance": "스트레스 내성",
    }
    parts = [f"{labels[k]} {photo_metrics.get(k, 0)}" for k in labels]
    return ", ".join(parts)


def _format_quiz(quiz_scores: dict[str, int]) -> str:
    return ", ".join(f"{CHARACTER_LABELS.get(k, k)} {v}" for k, v in quiz_scores.items())


def _normalize_match(data: dict[str, Any]) -> dict[str, Any] | None:
    primary = str(data.get("primary_character", "")).upper().strip()
    if primary not in CHARACTERS:
        return None

    raw_sim = data.get("similarities") or {}
    similarities = {c: clamp_int(raw_sim.get(c), 0, 99) for c in CHARACTERS}

    raw_happy = data.get("happiness") or {}
    happiness = {
        "happiness": clamp_int(raw_happy.get("happiness"), 0, 99),
        "sociability": clamp_int(raw_happy.get("sociability"), 0, 99),
        "cuteness": clamp_int(raw_happy.get("cuteness"), 0, 99),
        "survival": clamp_int(raw_happy.get("survival"), 0, 99),
    }

    return {
        "primary_character": primary,
        "similarities": similarities,
        "happiness": happiness,
        "source": "llm",
    }


def match_personality_llm(
    settings: Settings,
    photo_metrics: dict[str, int],
    quiz_scores: dict[str, int],
) -> dict[str, Any] | None:
    user = (
        f"사진 가상 지표: {_format_metrics(photo_metrics)}\n"
        f"성격 검사 캐릭터 점수: {_format_quiz(quiz_scores)}\n"
        "위 데이터로 primary_character, similarities, happiness JSON을 출력하세요."
    )
    raw = chat_completion(
        settings,
        [{"role": "system", "content": MATCH_SYSTEM}, {"role": "user", "content": user}],
        max_tokens=512,
        temperature=0.6,
    )
    if not raw:
        return None

    data = parse_json(raw)
    if not data:
        logger.warning("Match LLM JSON parse failed: %s", raw[:200])
        return None

    result = _normalize_match(data)
    if result is None:
        logger.warning("Match LLM invalid primary: %s", data.get("primary_character"))
    return result


def generate_report_llm(
    settings: Settings,
    primary: str,
    similarities: dict[str, int],
    photo_metrics: dict[str, int],
    quiz_scores: dict[str, int],
) -> str | None:
    name = CHARACTER_LABELS.get(primary, primary)
    top = similarities.get(primary, 0)
    user = (
        f"주 캐릭터: {name} ({primary}), 유사도 {top}%\n"
        f"전체 유사도: {_format_quiz(similarities)}\n"
        f"사진 지표: {_format_metrics(photo_metrics)}\n"
        f"검사 점수: {_format_quiz(quiz_scores)}\n"
        "【연구소 분석 리포트】 형식으로 작성하세요."
    )
    text = chat_completion(
        settings,
        [{"role": "system", "content": REPORT_SYSTEM}, {"role": "user", "content": user}],
        max_tokens=900,
        temperature=0.75,
    )
    if not text or len(text) < 40:
        return None
    return text.strip()


def generate_fortune_llm(
    settings: Settings,
    primary: str,
    happiness: dict[str, int],
) -> str | None:
    name = CHARACTER_LABELS.get(primary, primary)
    user = (
        f"캐릭터: {name} ({primary})\n"
        f"행복 지수: 행복 {happiness.get('happiness', 0)}, "
        f"사회성 {happiness.get('sociability', 0)}, "
        f"귀여움 {happiness.get('cuteness', 0)}, "
        f"생존 {happiness.get('survival', 0)}\n"
        "오늘의 운세 한두 문장."
    )
    text = chat_completion(
        settings,
        [{"role": "system", "content": FORTUNE_SYSTEM}, {"role": "user", "content": user}],
        max_tokens=200,
        temperature=0.85,
    )
    if not text or len(text) < 10:
        return None
    return text.strip()
