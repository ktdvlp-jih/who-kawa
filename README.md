# Who-Kawa · 치이카와 인격 분석 연구소

AI가 사진과 성격 검사를 분석해 치이카와 세계관 속 캐릭터 유사도를 알려주는 풀스택 웹 서비스입니다.

## 스택

- **Backend:** Java 21, Spring Boot 3.5, PostgreSQL 17
- **Frontend:** React 19, TypeScript, Vite, Tailwind CSS 4
- **AI:** Python 3.12, FastAPI
- **Infra:** Docker Compose, Tailscale + GitHub Actions SSH 배포

## LLM / Vision (사진 분석)

`OPENAI_API_KEY`만 설정하면 사진 업로드 시 **OpenAI Vision**(`gpt-4o-mini`)으로 6가지 지표를 분석합니다.  
키가 없거나 API 호출이 실패하면 기존 **규칙 기반 폴백**으로 동작합니다.

```env
# 프로젝트 루트 .env (Docker compose) 또는 ai/.env (로컬 uvicorn)
OPENAI_API_KEY=sk-...
OPENAI_MODEL=gpt-4o-mini
OPENAI_VISION_MODEL=gpt-4o-mini
```

Docker 사용 시: `.env`에 키 추가 후 `docker compose up -d --build ai`

## 빠른 시작 (로컬 개발)

```powershell
# 1. DB (집 PC Docker 또는 로컬 compose db)
docker compose up db -d

# 2. AI 서비스
cd ai
python -m uvicorn app.main:app --reload --port 8000

# 3. Spring Boot
.\gradlew.bat bootRun

# 4. 프론트엔드
cd frontend
npm install
npm run dev
```

- 사용자 앱: http://localhost:5173
- 관리자: http://localhost:5174
- API 헬스: http://localhost:8080/api/health

## 문서

| 문서 | 설명 |
|------|------|
| [docs/MVP.md](docs/MVP.md) | 서비스 기획·플로우 |
| [docs/onboarding/SETUP.md](docs/onboarding/SETUP.md) | 집 PC·개발 PC 전체 설정 |
| [docs/template/TECH_STACK.md](docs/template/TECH_STACK.md) | 기술 스택 상세 |

## Docker 배포 (집 PC)

```powershell
docker compose up -d --build
# http://localhost:9080/api/health
```

GitHub 원격 레포: [ktdvlp-jih/who-kawa](https://github.com/ktdvlp-jih/who-kawa.git)
