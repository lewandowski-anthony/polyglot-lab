from __future__ import annotations

from datetime import datetime

from pydantic import BaseModel, ConfigDict, Field

from task_api.domain.task.models import Priority, Task
from task_api.domain.task.service import TaskPatchCommand


class TaskCreateRequest(BaseModel):
    model_config = ConfigDict(extra="forbid")

    title: str = Field(min_length=1, max_length=255)
    description: str | None = Field(default=None, max_length=2000)
    priority: Priority = Priority.MEDIUM


class TaskPatchRequest(BaseModel):
    model_config = ConfigDict(extra="forbid")

    title: str | None = Field(default=None, min_length=1, max_length=255)
    description: str | None = Field(default=None, max_length=2000)
    completed: bool | None = None
    priority: Priority | None = None

    def to_command(self) -> TaskPatchCommand:
        fields = self.model_dump(exclude_unset=True)
        return TaskPatchCommand(
            title=fields.get("title", TaskPatchCommand.__dataclass_fields__["title"].default),
            description=fields.get(
                "description",
                TaskPatchCommand.__dataclass_fields__["description"].default,
            ),
            completed=fields.get(
                "completed",
                TaskPatchCommand.__dataclass_fields__["completed"].default,
            ),
            priority=fields.get(
                "priority",
                TaskPatchCommand.__dataclass_fields__["priority"].default,
            ),
        )


class TaskResponse(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: int
    title: str
    description: str | None
    completed: bool
    priority: Priority
    created_at: datetime
    updated_at: datetime

    @classmethod
    def from_domain(cls, task: Task) -> TaskResponse:
        return cls(
            id=task.id,
            title=task.title,
            description=task.description,
            completed=task.completed,
            priority=task.priority,
            created_at=task.created_at,
            updated_at=task.updated_at,
        )
