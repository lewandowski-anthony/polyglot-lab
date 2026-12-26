# Complete Guide — `src/task_api/adapters/postgres/task_repo.py` (Priority Case Normalization + Annotations)

This guide provides the updated `task_repo.py` (handling uppercase `'LOW' | 'MEDIUM' | 'HIGH'` values from PostgreSQL, seeds, or the Go service), a Mermaid diagram of the read/write boundary, and a detailed breakdown of **every type annotation and Python syntax construct** in the file.

---

## 1. Architecture & Case-Normalization Flow

```mermaid
flowchart LR
    subgraph HTTP["HTTP Adapter (FastAPI)"]
        R["router.py"]
        S["schemas.py"]
    end

    subgraph Domain["Domain Layer (Pure Python)"]
        TS["TaskService"]
        M["Task & Priority (StrEnum)"]
        E["TaskNotFoundError"]
    end

    subgraph Adapter["Postgres Adapter"]
        Repo["PostgresTaskRepository"]
        Parser["_parse_priority(raw) -> lower().strip()"]
        Mapper["_row_to_task(row) -> Task"]
    end

    subgraph DB["PostgreSQL (task_manager)"]
        T[("tasks table\npriority: 'MEDIUM' / 'low'")]
    end

    R --> S --> TS
    TS --> Repo
    Repo <--> T
    T -->|"DictRow (e.g. 'MEDIUM')"| Mapper
    Mapper --> Parser --> M
    Repo -.->|"rowcount == 0 / None"| E
```

---

## 2. Ready-to-Copy Code

```python
from __future__ import annotations

from datetime import datetime
from typing import Any

from psycopg import AsyncConnection
from psycopg.rows import DictRow, dict_row
from psycopg_pool import AsyncConnectionPool

from task_api.domain.task.errors import TaskNotFoundError
from task_api.domain.task.models import Priority, Task


def _parse_priority(raw: object) -> Priority:
  """Normalize a SQL/API priority value (e.g. 'MEDIUM' -> Priority.MEDIUM)."""
  value = str(raw).strip().lower()
  return Priority(value)


def _row_to_task(row: dict[str, Any]) -> Task:
  """Convert a PostgreSQL row (dict_row) into a Task domain entity."""
  return Task(
    id=int(row["id"]),
    title=str(row["title"]),
    description=row["description"],
    completed=bool(row["completed"]),
    priority=_parse_priority(row["priority"]),
    created_at=row["created_at"],
    updated_at=row["updated_at"],
  )


class PostgresTaskRepository:
  """PostgreSQL adapter structurally implementing TaskRepositoryPort."""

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
```

---

## 3. Detailed Breakdown of Every Annotation & Construct

### Imports & Directives
- `from __future__ import annotations` — Enables postponed evaluation of annotations (PEP 563). Type hints are stored as strings at runtime, preventing circular imports and reducing import-time overhead.
- `from datetime import datetime` — Timestamp type used for `now`, `created_at`, and `updated_at` (ideally UTC timezone-aware).
- `from typing import Any` — Escape-hatch type telling `basedpyright` that a value can have any static type; used here for loosely typed column values inside `row`.
- `AsyncConnection` (`psycopg`) — Asynchronous PostgreSQL connection type.
- `DictRow` & `dict_row` (`psycopg.rows`) — `dict_row` is the row factory that materializes rows as dictionaries; `DictRow` is its typing alias.
- `AsyncConnectionPool` (`psycopg_pool`) — Generic async connection pool parameterized by the connection type.

### Helper Functions
- `raw: object` in `_parse_priority(raw: object) -> Priority` — `object` is the top type in Python (safer than `Any` on inputs because type checkers require explicit narrowing/conversion such as `str(raw)`).
- `-> Priority` — Return annotation guaranteeing a `Priority` enum member on success (or raising `ValueError` if invalid).
- `row: dict[str, Any]` in `_row_to_task(row: dict[str, Any]) -> Task` — Expects a string-keyed mapping with `Any` values and returns a domain `Task` dataclass.

### `PostgresTaskRepository` Methods & Signatures
- `__init__(self, pool: AsyncConnectionPool[AsyncConnection]) -> None`
  - `self`: implicitly typed as the class instance.
  - `pool: AsyncConnectionPool[AsyncConnection]`: generic pool yielding `AsyncConnection` instances.
  - `-> None`: explicit unit return required under strict type checking.
- `async def list_all(self) -> list[Task]:` — Coroutine returning a `list[Task]`. `rows: list[DictRow]` clarifies the result of `await cur.fetchall()`.
- `async def get_by_id(self, task_id: int) -> Task:` — `task_id: int` enforces integer IDs; `row: DictRow | None` (PEP 604 union) forces a `None` check before mapping.
- `async def create(self, *, title: str, description: str | None, priority: Priority, now: datetime) -> Task:`
  - `*`: keyword-only argument separator (prevents positional mix-ups between `title` and `description`).
  - `description: str | None`: nullable text column.
  - `priority: Priority`: domain enum serialized via `priority.value` in `INSERT`.
- `async def update(self, task: Task) -> Task:` — Persists a full domain `Task` entity and returns the updated row from `RETURNING`.
- `async def delete(self, task_id: int) -> None:` — Deletes by ID and raises `TaskNotFoundError` if `cur.rowcount == 0`.

---

## 4. Watchouts & Polyglot Notes

1. **Read vs. write casing**: `_parse_priority` protects reads, while writes still send `priority.value`. Align `Priority` (`StrEnum`) and Pydantic schemas with your shared Go/SQL contract if uppercase JSON is expected.
2. **Transaction scope**: each method commits on its own borrowed connection. If you later introduce a multi-repository `UnitOfWork`, pass `AsyncConnection` in instead of committing per repository.
3. **`basedpyright` variance**: if your `psycopg-pool` stubs complain about `AsyncConnectionPool[AsyncConnection]`, narrow only the field/container annotation to `AsyncConnectionPool[Any]`.

