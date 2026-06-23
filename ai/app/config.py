from functools import lru_cache

from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    model_config = SettingsConfigDict(env_file=".env", env_file_encoding="utf-8", extra="ignore")

    openai_api_key: str = ""
    openai_base_url: str = ""
    openai_model: str = "gpt-4o-mini"
    openai_vision_model: str = "gpt-4o-mini"

    who_kawa_ai_log_level: str = "info"
    who_kawa_ai_cors_origins: str = ""

    @property
    def llm_enabled(self) -> bool:
        return bool(self.openai_api_key.strip())

    @property
    def effective_vision_model(self) -> str:
        """Gemini 호환 엔드포인트면 gemini 모델명 자동 사용."""
        base = self.openai_base_url.lower()
        if "generativelanguage.googleapis.com" in base or "google" in base:
            if self.openai_vision_model.startswith("gpt-"):
                return "gemini-2.5-flash"
            return self.openai_vision_model or "gemini-2.5-flash"
        return self.openai_vision_model or self.openai_model

    @property
    def effective_chat_model(self) -> str:
        """텍스트 생성용 모델 (Gemini 호환 시 자동 전환)."""
        base = self.openai_base_url.lower()
        if "generativelanguage.googleapis.com" in base or "google" in base:
            if self.openai_model.startswith("gpt-"):
                return "gemini-2.5-flash"
            return self.openai_model or "gemini-2.5-flash"
        return self.openai_model or "gpt-4o-mini"

    @property
    def cors_origins(self) -> list[str]:
        if not self.who_kawa_ai_cors_origins.strip():
            return []
        return [o.strip() for o in self.who_kawa_ai_cors_origins.split(",") if o.strip()]


@lru_cache
def get_settings() -> Settings:
    return Settings()
