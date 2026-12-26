from __future__ import annotations

from datetime import datetime
from typing import Protocol

from task_api.domain.task.models import Priority, Task


class TaskRepositoryPort(Protocol):
    """Persistence contract required by the task domain."""

    async def list_all(self) -> list[Task]: ...

    async def get_by_id(self, task_id: int) -> Task: ...

    async def create(
        self,
        *,
        title: str,
        description: str | None,
        priority: Priority,
        now: datetime,
    ) -> Task: ...

    async def update(self, task: Task) -> Task: ...

    async def delete(self, task_id: int) -> None: ...


class ClockPort(Protocol):
    """Time provider so domain rules remain deterministic in unit tests."""

    def now_utc(self) -> datetime: ...
