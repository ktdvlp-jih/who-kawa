from pydantic import BaseModel, ConfigDict


def camel_model(**kwargs):
    return ConfigDict(populate_by_name=True, alias_generator=lambda s: _to_camel(s), **kwargs)


def _to_camel(name: str) -> str:
    parts = name.split("_")
    return parts[0] + "".join(p.title() for p in parts[1:])


class PhotoAnalyzeRequest(BaseModel):
    model_config = camel_model()

    image_base64: str
    mime_type: str = "image/jpeg"


class PhotoAnalyzeResponse(BaseModel):
    model_config = camel_model()

    cuteness: int
    friendliness: int
    adventure: int
    madness: int
    appetite: int
    stress_resistance: int
    source: str


class PersonalityMatchRequest(BaseModel):
    model_config = camel_model()

    photo_metrics: PhotoAnalyzeResponse
    quiz_scores: dict[str, int]


class PersonalityMatchResponse(BaseModel):
    model_config = camel_model()

    primary_character: str
    similarities: dict[str, int]
    happiness: dict[str, int]
    source: str


class ReportGenerateRequest(BaseModel):
    model_config = camel_model()

    primary_character: str
    similarities: dict[str, int]
    photo_metrics: PhotoAnalyzeResponse
    quiz_scores: dict[str, int]


class ReportGenerateResponse(BaseModel):
    model_config = camel_model()

    report_text: str
    source: str


class FortuneRequest(BaseModel):
    model_config = camel_model()

    primary_character: str
    happiness: dict[str, int]


class FortuneResponse(BaseModel):
    model_config = camel_model()

    fortune_text: str
    source: str
