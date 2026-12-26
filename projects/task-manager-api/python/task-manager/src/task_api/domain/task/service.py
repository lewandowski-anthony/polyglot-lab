from __future__ import annotations

from dataclasses import dataclass
from datetime import UTC, datetime
from typing import Final

from task_api.domain.task.errors import DomainError, TaskNotFoundError
from task_api.domain.task.models import Priority, Task
from task_api.domain.task.ports import ClockPort, TaskRepositoryPort

_UNSET: Final[object] = object()


class SystemClock:
    def now_utc(self) -> datetime:
        return datetime.now(UTC)


@dataclass(slots=True)
class TaskPatchCommand:
    """Explicit patch command distinguishing omitted fields from explicit values."""

    title: str | object = _UNSET
    description: str | None | object = _UNSET
    completed: bool | object = _UNSET
    priority: Priority | object = _UNSET


class TaskService:
    """Application use cases orchestrating domain rules over TaskRepositoryPort."""

    def __init__(
        self,
        repo: TaskRepositoryPort,
        clock: ClockPort | None = None,
    ) -> None:
        self._repo = repo
        self._clock: ClockPort = clock if clock is not None else SystemClock()

    async def list_tasks(self) -> list[Task]:
        return await self._repo.list_all()

    async def get_task(self, task_id: int) -> Task:
        return await self._repo.get_by_id(task_id)

    async def create_task(
        self,
        *,
        title: str,
        description: str | None = None,
        priority: Priority = Priority.MEDIUM,
    ) -> Task:
        normalized_title = _validate_title(title)
        now = self._clock.now_utc()
        return await self._repo.create(
            title=normalized_title,
            description=description,
            priority=priority,
            now=now,
        )

    async def patch_task(self, task_id: int, cmd: TaskPatchCommand) -> Task:
        existing = await self._repo.get_by_id(task_id)

        title = existing.title
        if cmd.title is not _UNSET:
            if not isinstance(cmd.title, str):
                raise DomainError("Task title must be a string")
            title = _validate_title(cmd.title)

        description = existing.description
        if cmd.description is not _UNSET:
            if cmd.description is not None and not isinstance(cmd.description, str):
                raise DomainError("Task description must be a string or None")
            description = cmd.description

        completed = existing.completed
        if cmd.completed is not _UNSET:
            if not isinstance(cmd.completed, bool):
                raise DomainError("Task completed flag must be a boolean")
            completed = cmd.completed

        priority = existing.priority
        if cmd.priority is not _UNSET:
            if not isinstance(cmd.priority, Priority):
                raise DomainError("Task priority must be a Priority")
            priority = cmd.priority

        updated = Task(
            id=existing.id,
            title=title,
            description=description,
            completed=completed,
            priority=priority,
            created_at=existing.created_at,
            updated_at=self._clock.now_utc(),
        )
        return await self._repo.update(updated)

    async def delete_task(self, task_id: int) -> None:
        try:
            await self._repo.delete(task_id)
        except TaskNotFoundError:
            raise


def _validate_title(title: str) -> str:
    cleaned = title.strip()
    if not cleaned:
        raise DomainError("Task title must not be empty")
    return cleaned
