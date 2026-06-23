from fastapi import APIRouter

from app.schemas.personality import ReportGenerateRequest, ReportGenerateResponse
from app.services.personality_service import generate_report

router = APIRouter(prefix="/internal/v1/report", tags=["report"])


@router.post("/generate", response_model=ReportGenerateResponse)
def report(req: ReportGenerateRequest) -> ReportGenerateResponse:
    photo = {
        "cuteness": req.photo_metrics.cuteness,
        "friendliness": req.photo_metrics.friendliness,
        "adventure": req.photo_metrics.adventure,
        "madness": req.photo_metrics.madness,
        "appetite": req.photo_metrics.appetite,
        "stress_resistance": req.photo_metrics.stress_resistance,
    }
    text = generate_report(req.primary_character, req.similarities, photo)
    return ReportGenerateResponse(report_text=text, source="rule")
