from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    model_config = SettingsConfigDict(env_prefix="", extra="ignore")

    database_url: str = "postgresql://postgres:postgres@localhost:5432/tasks"
    db_pool_min_size: int = 1
    db_pool_max_size: int = 10
    db_pool_timeout: float = 10.0

    http_host: str = "0.0.0.0"
    http_port: int = 8080
    shutdown_timeout: float = 10.0


def load_settings() -> Settings:
    return Settings()
