"""Vision service tests."""
from unittest.mock import MagicMock, patch

from app.config import Settings
from app.services.vision_service import analyze_photo_vision


def test_vision_returns_none_without_api_key():
    settings = Settings(openai_api_key="")
    assert analyze_photo_vision(settings, "abc", "image/jpeg") is None


@patch("app.services.vision_service._create_client")
def test_vision_parses_json_response(mock_create):
    mock_client = MagicMock()
    mock_create.return_value = mock_client
    mock_client.chat.completions.create.return_value = MagicMock(
        choices=[
            MagicMock(
                message=MagicMock(
                    content='{"cuteness":80,"friendliness":70,"adventure":60,'
                    '"madness":40,"appetite":55,"stress_resistance":65}'
                )
            )
        ]
    )
    settings = Settings(openai_api_key="sk-test")
    result = analyze_photo_vision(settings, "Zm9v", "image/jpeg")
    assert result is not None
    assert result["cuteness"] == 80
    assert result["source"] == "vision"
