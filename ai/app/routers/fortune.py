from fastapi import APIRouter

from app.config import get_settings
from app.schemas.personality import FortuneRequest, FortuneResponse
from app.services.personality_service import generate_fortune

router = APIRouter(prefix="/internal/v1/fortune", tags=["fortune"])


@router.post("", response_model=FortuneResponse)
def fortune(req: FortuneRequest) -> FortuneResponse:
    settings = get_settings()
    text, source = generate_fortune(settings, req.primary_character, req.happiness)
    return FortuneResponse(fortune_text=text, source=source)
