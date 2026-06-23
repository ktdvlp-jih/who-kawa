import hashlib
import random
from typing import Any

from app.config import Settings
from app.services.vision_service import analyze_photo_vision

CHARACTERS = ["CHIIKAWA", "HACHIWARE", "USAGI", "MOMONGA", "KURIMANJU"]

CHARACTER_LABELS = {
    "CHIIKAWA": "치이카와",
    "HACHIWARE": "하치와레",
    "USAGI": "우사기",
    "MOMONGA": "모몽가",
    "KURIMANJU": "쿠리만쥬",
}


def _seed(*parts: str) -> int:
    digest = hashlib.sha256("".join(parts).encode()).hexdigest()
    return int(digest[:8], 16)


def analyze_photo(settings: Settings, image_base64: str, mime_type: str) -> dict[str, Any]:
    if settings.llm_enabled:
        vision = analyze_photo_vision(settings, image_base64, mime_type)
        if vision is not None:
            return vision

    seed = _seed(image_base64[:128], mime_type)
    rng = random.Random(seed)
    metrics = {
        "cuteness": rng.randint(35, 98),
        "friendliness": rng.randint(30, 95),
        "adventure": rng.randint(20, 92),
        "madness": rng.randint(10, 99),
        "appetite": rng.randint(25, 97),
        "stress_resistance": rng.randint(15, 90),
    }
    return {**metrics, "source": "rule"}


def _match_personality_rule(photo_metrics: dict[str, int], quiz_scores: dict[str, int]) -> dict[str, Any]:
    totals = {c: quiz_scores.get(c, 0) for c in CHARACTERS}
    photo_weight = {
        "CHIIKAWA": photo_metrics.get("cuteness", 0) + photo_metrics.get("stress_resistance", 0),
        "HACHIWARE": photo_metrics.get("stress_resistance", 0) + (100 - photo_metrics.get("madness", 0)),
        "USAGI": photo_metrics.get("madness", 0) + photo_metrics.get("adventure", 0),
        "MOMONGA": photo_metrics.get("appetite", 0) + photo_metrics.get("friendliness", 0),
        "KURIMANJU": photo_metrics.get("friendliness", 0) // 2,
    }
    for key in CHARACTERS:
        totals[key] += photo_weight.get(key, 0)

    max_total = max(totals.values()) or 1
    similarities = {k: min(99, int(40 + (v / max_total) * 59)) for k, v in totals.items()}
    primary = max(similarities, key=similarities.get)

    happiness = {
        "happiness": min(99, int((photo_metrics.get("cuteness", 0) + similarities[primary]) / 2)),
        "sociability": min(99, photo_metrics.get("friendliness", 50)),
        "cuteness": min(99, photo_metrics.get("cuteness", 50)),
        "survival": min(99, photo_metrics.get("stress_resistance", 50)),
    }
    return {
        "primary_character": primary,
        "similarities": similarities,
        "happiness": happiness,
        "source": "rule",
    }


def match_personality(
    settings: Settings,
    photo_metrics: dict[str, int],
    quiz_scores: dict[str, int],
) -> dict[str, Any]:
    if settings.llm_enabled:
        from app.services.personality_llm import match_personality_llm

        result = match_personality_llm(settings, photo_metrics, quiz_scores)
        if result is not None:
            return result
    return _match_personality_rule(photo_metrics, quiz_scores)


def _generate_report_rule(
    primary: str,
    similarities: dict[str, int],
    photo_metrics: dict[str, int],
) -> str:
    name = CHARACTER_LABELS.get(primary, primary)
    top = similarities.get(primary, 0)
    madness = photo_metrics.get("madness", 0)
    return (
        f"【연구소 분석 리포트】\n"
        f"피험자는 {name}형 정체성을 {top}% 확률로 보였습니다.\n"
        f"광기 지수는 평균 대비 {max(100, madness * 2)}% 높게 측정되었으며, "
        f"이는 전형적인 {name}형 행동 특성으로 분석됩니다.\n"
        f"본 연구는 치이카와 인격 분석 연구소의 엄격한(?) 방법론에 따라 작성되었습니다."
    )


def generate_report(
    settings: Settings,
    primary: str,
    similarities: dict[str, int],
    photo_metrics: dict[str, int],
    quiz_scores: dict[str, int],
) -> tuple[str, str]:
    if settings.llm_enabled:
        from app.services.personality_llm import generate_report_llm

        text = generate_report_llm(settings, primary, similarities, photo_metrics, quiz_scores)
        if text:
            return text, "llm"
    return _generate_report_rule(primary, similarities, photo_metrics), "rule"


def _generate_fortune_rule(primary: str, happiness: dict[str, int]) -> str:
    fortunes = [
        "오늘은 편의점에서 디저트를 구매하면 행운이 찾아올 확률이 17% 증가합니다.",
        "점심시간에 친구에게 먼저 인사하면 사회성 지수가 상승합니다.",
        "오후 3시, 갑자기 춤을 추면 예상치 못한 기회가 생깁니다.",
        "맛있는 냄새를 맡으면 오늘의 행복 지수가 최고조에 달합니다.",
    ]
    idx = _seed(primary, str(happiness.get("happiness", 0))) % len(fortunes)
    return fortunes[idx]


def generate_fortune(settings: Settings, primary: str, happiness: dict[str, int]) -> tuple[str, str]:
    if settings.llm_enabled:
        from app.services.personality_llm import generate_fortune_llm

        text = generate_fortune_llm(settings, primary, happiness)
        if text:
            return text, "llm"
    return _generate_fortune_rule(primary, happiness), "rule"
