from __future__ import annotations


class DomainError(Exception):
    """Base error for domain rule violations."""


class TaskNotFoundError(DomainError):
    def __init__(self, task_id: int) -> None:
        self.task_id = task_id
        super().__init__(f"Task {task_id} not found")
