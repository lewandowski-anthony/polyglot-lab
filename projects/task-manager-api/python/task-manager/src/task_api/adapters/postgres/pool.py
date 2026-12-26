from __future__ import annotations

from collections.abc import AsyncGenerator
from contextlib import asynccontextmanager

from psycopg import AsyncConnection
from psycopg_pool import AsyncConnectionPool


def create_db_pool(
    database_url: str,
    *,
    min_size: int = 1,
    max_size: int = 10,
    timeout: float = 10.0,
) -> AsyncConnectionPool[AsyncConnection]:

    return AsyncConnectionPool(
        conninfo=database_url,
        min_size=min_size,
        max_size=max_size,
        timeout=timeout,
        open=False,
    )


@asynccontextmanager
async def acquire_connection(
    pool: AsyncConnectionPool[AsyncConnection],
) -> AsyncGenerator[AsyncConnection, None]:

    async with pool.connection() as conn:
        yield conn


async def ping_db(pool: AsyncConnectionPool[AsyncConnection]) -> bool:
    
    try:
        async with pool.connection() as conn:
            async with conn.cursor() as cur:
                await cur.execute("SELECT 1")
                row = await cur.fetchone()
                return row is not None and row[0] == 1
    except Exception:
        return False
