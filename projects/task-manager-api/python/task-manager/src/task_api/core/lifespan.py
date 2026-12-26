from collections.abc import AsyncGenerator
from contextlib import asynccontextmanager
from typing import Any

from fastapi import FastAPI
from psycopg_pool import AsyncConnectionPool

from task_api.adapters.postgres.pool import create_db_pool
from task_api.adapters.postgres.task_repo import PostgresTaskRepository
from task_api.core.config import load_settings
from task_api.domain.task.service import TaskService


@asynccontextmanager
async def lifespan(app: FastAPI) -> AsyncGenerator[None, None]:
    settings = load_settings()
    pool: AsyncConnectionPool[Any] = create_db_pool(
        settings.database_url,
        min_size=settings.db_pool_min_size,
        max_size=settings.db_pool_max_size,
        timeout=settings.db_pool_timeout,
    )

    await pool.open(wait=True)

    repo = PostgresTaskRepository(pool)
    service = TaskService(repo)

    app.state.settings = settings
    app.state.db_pool = pool
    app.state.task_service = service

    try:
        yield
    finally:
        await pool.close()
