from __future__ import annotations

from datetime import datetime
from typing import Any

from psycopg import AsyncConnection
from psycopg.rows import DictRow, dict_row
from psycopg_pool import AsyncConnectionPool

from task_api.domain.task.errors import TaskNotFoundError
from task_api.domain.task.models import Priority, Task


def _row_to_task(row: dict[str, Any]) -> Task:
    return Task(
        id=int(row["id"]),
        title=str(row["title"]),
        description=row["description"],
        completed=bool(row["completed"]),
        priority=Priority(str(row["priority"])),
        created_at=row["created_at"],
        updated_at=row["updated_at"],
    )


class PostgresTaskRepository:
    """PostgreSQL adapter implementing TaskRepositoryPort."""

    def __init__(self, pool: AsyncConnectionPool[AsyncConnection]) -> None:
        self._pool = pool

    async def list_all(self) -> list[Task]:
        sql = """
            SELECT id, title, description, completed, priority, created_at, updated_at
            FROM tasks
            ORDER BY id ASC
        """
        async with self._pool.connection() as conn:
            async with conn.cursor(row_factory=dict_row) as cur:
                await cur.execute(sql)
                rows: list[DictRow] = await cur.fetchall()
        return [_row_to_task(row) for row in rows]

    async def get_by_id(self, task_id: int) -> Task:
        sql = """
            SELECT id, title, description, completed, priority, created_at, updated_at
            FROM tasks
            WHERE id = %s
        """
        async with self._pool.connection() as conn:
            async with conn.cursor(row_factory=dict_row) as cur:
                await cur.execute(sql, (task_id,))
                row: DictRow | None = await cur.fetchone()
        if row is None:
            raise TaskNotFoundError(task_id)
        return _row_to_task(row)

    async def create(
        self,
        *,
        title: str,
        description: str | None,
        priority: Priority,
        now: datetime,
    ) -> Task:
        sql = """
            INSERT INTO tasks (title, description, completed, priority, created_at, updated_at)
            VALUES (%s, %s, %s, %s, %s, %s)
            RETURNING id, title, description, completed, priority, created_at, updated_at
        """
        async with self._pool.connection() as conn:
            async with conn.cursor(row_factory=dict_row) as cur:
                await cur.execute(
                    sql,
                    (title, description, False, priority.value, now, now),
                )
                row: DictRow | None = await cur.fetchone()
                await conn.commit()
        if row is None:
            raise RuntimeError("INSERT INTO tasks did not return a row")
        return _row_to_task(row)

    async def update(self, task: Task) -> Task:
        sql = """
            UPDATE tasks
            SET title = %s,
                description = %s,
                completed = %s,
                priority = %s,
                updated_at = %s
            WHERE id = %s
            RETURNING id, title, description, completed, priority, created_at, updated_at
        """
        async with self._pool.connection() as conn:
            async with conn.cursor(row_factory=dict_row) as cur:
                await cur.execute(
                    sql,
                    (
                        task.title,
                        task.description,
                        task.completed,
                        task.priority.value,
                        task.updated_at,
                        task.id,
                    ),
                )
                row: DictRow | None = await cur.fetchone()
                await conn.commit()
        if row is None:
            raise TaskNotFoundError(task.id)
        return _row_to_task(row)

    async def delete(self, task_id: int) -> None:
        sql = "DELETE FROM tasks WHERE id = %s"
        async with self._pool.connection() as conn:
            async with conn.cursor() as cur:
                await cur.execute(sql, (task_id,))
                deleted = cur.rowcount > 0
                await conn.commit()
        if not deleted:
            raise TaskNotFoundError(task_id)
