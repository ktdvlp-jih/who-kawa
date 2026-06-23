from fastapi import APIRouter

from app.config import get_settings
from app.schemas.personality import PersonalityMatchRequest, PersonalityMatchResponse
from app.services.personality_service import match_personality

router = APIRouter(prefix="/internal/v1/personality", tags=["personality"])


@router.post("/match", response_model=PersonalityMatchResponse)
def match(req: PersonalityMatchRequest) -> PersonalityMatchResponse:
    settings = get_settings()
    photo = {
        "cuteness": req.photo_metrics.cuteness,
        "friendliness": req.photo_metrics.friendliness,
        "adventure": req.photo_metrics.adventure,
        "madness": req.photo_metrics.madness,
        "appetite": req.photo_metrics.appetite,
        "stress_resistance": req.photo_metrics.stress_resistance,
    }
    result = match_personality(settings, photo, req.quiz_scores)
    return PersonalityMatchResponse(**result)
