from fastapi import APIRouter

from app.config import get_settings
from app.schemas.personality import PhotoAnalyzeRequest, PhotoAnalyzeResponse
from app.services.personality_service import analyze_photo

router = APIRouter(prefix="/internal/v1/photo", tags=["photo"])


@router.post("/analyze", response_model=PhotoAnalyzeResponse)
def analyze(req: PhotoAnalyzeRequest) -> PhotoAnalyzeResponse:
    settings = get_settings()
    result = analyze_photo(settings, req.image_base64, req.mime_type)
    return PhotoAnalyzeResponse(
        cuteness=result["cuteness"],
        friendliness=result["friendliness"],
        adventure=result["adventure"],
        madness=result["madness"],
        appetite=result["appetite"],
        stress_resistance=result["stress_resistance"],
        source=result["source"],
    )
