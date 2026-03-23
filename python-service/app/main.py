from fastapi import FastAPI, UploadFile, File, HTTPException, Depends, Request
from fastapi.security import HTTPBearer, HTTPAuthorizationCredentials
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import JSONResponse
import logging
import os
import json
from typing import List
from typing import Optional
from datetime import datetime
import asyncio

from app.services.ollama_service import OllamaService
from app.services.code_analyzer import CodeAnalyzer
from app.core.config import Settings
from app.core.security import verify_jwt_token

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

settings = Settings()
app = FastAPI(
    title="AI Code Review Python Service",
    description="Code analysis using Ollama LLM",
    version="1.0.0"
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["http://localhost:4200", "http://localhost:8080"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

security = HTTPBearer(auto_error=False)
ollama_service = OllamaService(settings.OLLAMA_BASE_URL)
code_analyzer = CodeAnalyzer(ollama_service)


@app.on_event("startup")
async def startup():
    logger.info("Starting Python service...")
    try:
        models = await ollama_service.list_models()
        logger.info(f"Ollama models available: {len(models)}")
    except Exception as e:
        logger.error(f"Ollama not available: {str(e)}")


@app.get("/health")
async def health():
    return {"status": "healthy", "service": "python-service"}


async def get_current_user(credentials: Optional[HTTPAuthorizationCredentials] = Depends(security)):
    # Backend service calls this API without end-user bearer tokens.
    if credentials is None:
        return "backend-service"

    token = credentials.credentials
    user_id = await verify_jwt_token(token)
    if not user_id:
        raise HTTPException(status_code=401, detail="Invalid token")
    return user_id


@app.post("/api/review/code")
async def review_code(
    request: dict,
    user_id: str = Depends(get_current_user)
):
    try:
        code = request.get("code", "")
        language = request.get("language", "auto")
        focus_areas = request.get("focus_areas", [])

        if not code:
            raise HTTPException(status_code=400, detail="Code is required")

        if len(code) > 10_485_760:
            raise HTTPException(status_code=413, detail="Code too large")

        logger.info(f"Analyzing code for user: {user_id}")

        # Detect language
        if language == "auto":
            language = code_analyzer.detect_language(code)

        # Analyze
        result = await code_analyzer.analyze_code(code, language, focus_areas)

        return {
            "id": f"review_{user_id}_{int(datetime.utcnow().timestamp())}",
            "user_id": user_id,
            "language": language,
            "code_snippet": code[:500],
            "issues": result.get("issues", []),
            "suggestions": result.get("suggestions", []),
            "improvements": result.get("improvements", []),
            "score": result.get("score", 0),
            "summary": result.get("summary", ""),
            "created_at": datetime.utcnow().isoformat()
        }

    except HTTPException as e:
        raise e
    except Exception as e:
        logger.error(f"Error: {str(e)}")
        raise HTTPException(status_code=500, detail=str(e))


@app.post("/api/review/file")
async def review_file(
    file: UploadFile = File(...),
    user_id: str = Depends(get_current_user)
):
    try:
        if not file.filename:
            raise HTTPException(status_code=400, detail="Filename required")

        file_ext = file.filename.split('.')[-1].lower()
        content = await file.read()

        if len(content) > 5_242_880:
            raise HTTPException(status_code=413, detail="File too large")

        code = content.decode('utf-8')
        language = code_analyzer.detect_language_from_extension(file_ext)

        result = await code_analyzer.analyze_code(code, language)

        return {
            "id": f"review_{user_id}_{int(datetime.utcnow().timestamp())}",
            "user_id": user_id,
            "filename": file.filename,
            "language": language,
            "code_snippet": code[:500],
            "issues": result.get("issues", []),
            "suggestions": result.get("suggestions", []),
            "improvements": result.get("improvements", []),
            "score": result.get("score", 0),
            "summary": result.get("summary", ""),
            "created_at": datetime.utcnow().isoformat()
        }

    except Exception as e:
        logger.error(f"Error: {str(e)}")
        raise HTTPException(status_code=500, detail=str(e))


if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8001)
