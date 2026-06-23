"""One-off vision smoke test (run inside ai container)."""
from app.config import get_settings
from app.services.vision_service import analyze_photo_vision

PNG_1X1 = (
    "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mP8z8BQDwAEhQGAhKmMIQAAAABJRU5ErkJggg=="
)

if __name__ == "__main__":
    settings = get_settings()
    result = analyze_photo_vision(settings, PNG_1X1, "image/png")
    print("llm_enabled:", settings.llm_enabled)
    print("model:", settings.effective_vision_model)
    print("result:", result)
