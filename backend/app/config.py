# Purpose: Loads backend configuration from environment variables.
# Responsibility: Keeps credentials and deployment settings outside source code.
from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    app_env: str = "development"
    pocket_bot_access_token: str
    database_url: str = "sqlite:///./pocket_bot.db"
    openai_api_key: str | None = None
    gemini_api_key: str | None = None
    anthropic_api_key: str | None = None
    ai_request_timeout_seconds: float = 90.0

    model_config = SettingsConfigDict(
        env_file=".env",
        env_file_encoding="utf-8",
        extra="ignore",
    )


settings = Settings()
