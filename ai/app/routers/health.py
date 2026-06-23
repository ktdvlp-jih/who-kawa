from fastapi import APIRouter

from app.config import get_settings

router = APIRouter(tags=["health"])


@router.get("/health")
async def health() -> dict[str, str]:
    settings = get_settings()
    if settings.llm_enabled:
        return {"status": "ok", "model": settings.effective_chat_model, "llm": "enabled"}
    return {"status": "ok", "model": "rule-based", "llm": "disabled"}
