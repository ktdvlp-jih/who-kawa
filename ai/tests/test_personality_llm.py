"""Personality LLM service tests."""
from unittest.mock import patch

from app.config import Settings
from app.services.personality_service import generate_fortune, generate_report, match_personality


PHOTO = {
    "cuteness": 80,
    "friendliness": 70,
    "adventure": 60,
    "madness": 40,
    "appetite": 55,
    "stress_resistance": 65,
}
QUIZ = {"CHIIKAWA": 10, "HACHIWARE": 5, "USAGI": 20, "MOMONGA": 8, "KURIMANJU": 3}


def test_match_falls_back_to_rule_without_key():
    settings = Settings(openai_api_key="")
    result = match_personality(settings, PHOTO, QUIZ)
    assert result["source"] == "rule"
    assert result["primary_character"] in {"CHIIKAWA", "HACHIWARE", "USAGI", "MOMONGA", "KURIMANJU"}


@patch("app.services.personality_llm.chat_completion")
def test_match_uses_llm_when_available(mock_chat):
    mock_chat.return_value = (
        '{"primary_character":"USAGI","similarities":{'
        '"CHIIKAWA":45,"HACHIWARE":50,"USAGI":88,"MOMONGA":60,"KURIMANJU":40},'
        '"happiness":{"happiness":75,"sociability":70,"cuteness":80,"survival":65}}'
    )
    settings = Settings(openai_api_key="sk-test")
    result = match_personality(settings, PHOTO, QUIZ)
    assert result["source"] == "llm"
    assert result["primary_character"] == "USAGI"
    assert result["similarities"]["USAGI"] == 88


@patch("app.services.personality_llm.chat_completion")
def test_report_uses_llm(mock_chat):
    mock_chat.return_value = "【연구소 분석 리포트】\n" + ("분석 결과입니다. " * 10)
    settings = Settings(openai_api_key="sk-test")
    text, source = generate_report(settings, "USAGI", {"USAGI": 88}, PHOTO, QUIZ)
    assert source == "llm"
    assert "연구소" in text


@patch("app.services.personality_llm.chat_completion")
def test_fortune_uses_llm(mock_chat):
    mock_chat.return_value = "오늘은 편의점 라면이 당신을 부릅니다."
    settings = Settings(openai_api_key="sk-test")
    text, source = generate_fortune(settings, "USAGI", {"happiness": 80})
    assert source == "llm"
    assert "편의점" in text
