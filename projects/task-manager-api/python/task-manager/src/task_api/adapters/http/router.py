from typing import Any

from fastapi import APIRouter, Request, Response, status
from psycopg_pool import AsyncConnectionPool

from task_api.adapters.http.tasks.router import router as tasks_router
from task_api.adapters.postgres.pool import ping_db

router = APIRouter()
router.include_router(tasks_router)


@router.get("/health", tags=["health"])
async def health(request: Request, response: Response) -> dict[str, str]:
    pool = getattr(request.app.state, "db_pool", None)
    if not isinstance(pool, AsyncConnectionPool):
        response.status_code = status.HTTP_503_SERVICE_UNAVAILABLE
        return {"status": "degraded", "db": "uninitialized"}

    db_ok = await ping_db(pool)
    if not db_ok:
        response.status_code = status.HTTP_503_SERVICE_UNAVAILABLE
        return {"status": "degraded", "db": "unreachable"}

    return {"status": "ok", "db": "ok"}
