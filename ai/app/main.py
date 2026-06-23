import logging
import time
from contextlib import asynccontextmanager

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from starlette.middleware.base import BaseHTTPMiddleware

from app.config import get_settings
from app.core.exceptions import AiServiceError, ai_service_error_handler
from app.routers import fortune, health, personality, photo, report

logger = logging.getLogger("who_kawa.ai")


class RequestLogMiddleware(BaseHTTPMiddleware):
    async def dispatch(self, request, call_next):
        start = time.perf_counter()
        response = await call_next(request)
        ms = (time.perf_counter() - start) * 1000
        logger.info("%s %s -> %s (%.0fms)", request.method, request.url.path, response.status_code, ms)
        return response


@asynccontextmanager
async def lifespan(app: FastAPI):
    settings = get_settings()
    logging.basicConfig(
        level=settings.who_kawa_ai_log_level.upper(),
        format="%(levelname)s:%(name)s:%(message)s",
    )
    logging.getLogger("who_kawa.ai").info(
        "Who-Kawa AI started (llm_enabled=%s, model=%s)", settings.llm_enabled, settings.openai_model
    )
    yield


def create_app() -> FastAPI:
    settings = get_settings()
    app = FastAPI(title="Who-Kawa AI", version="0.1.0", lifespan=lifespan)
    app.add_middleware(RequestLogMiddleware)

    if settings.cors_origins:
        app.add_middleware(
            CORSMiddleware,
            allow_origins=settings.cors_origins,
            allow_methods=["*"],
            allow_headers=["*"],
        )

    app.add_exception_handler(AiServiceError, ai_service_error_handler)

    app.include_router(health.router)
    app.include_router(photo.router)
    app.include_router(personality.router)
    app.include_router(report.router)
    app.include_router(fortune.router)
    return app


app = create_app()
