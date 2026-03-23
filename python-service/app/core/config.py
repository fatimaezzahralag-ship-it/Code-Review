import os


class Settings:
    OLLAMA_BASE_URL: str = os.getenv("OLLAMA_BASE_URL", "http://localhost:11434")
    OLLAMA_MODEL: str = os.getenv("OLLAMA_MODEL", "mistral:latest")
    JWT_SECRET: str = os.getenv("JWT_SECRET", "default_secret")
    DEBUG: bool = os.getenv("DEBUG", "False").lower() == "true"
