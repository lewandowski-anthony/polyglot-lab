from __future__ import annotations

from typing import Annotated

from fastapi import APIRouter, Depends, Path, Request, status

from task_api.adapters.http.tasks.schemas import (
TaskCreateRequest,
TaskPatchRequest,
TaskResponse,
)
from task_api.domain.task.service import TaskService

router = APIRouter(prefix="/tasks", tags=["tasks"])


def get_task_service(request: Request) -> TaskService:
    service = getattr(request.app.state, "task_service", None)
    if not isinstance(service, TaskService):
        raise RuntimeError("TaskService is not initialized on app.state")
    return service


TaskServiceDep = Annotated[TaskService, Depends(get_task_service)]
TaskIdPath = Annotated[int, Path(ge=1)]


@router.get("", response_model=list[TaskResponse])
async def list_tasks(service: TaskServiceDep) -> list[TaskResponse]:
    tasks = await service.list_tasks()
    return [TaskResponse.from_domain(t) for t in tasks]


@router.get("/{task_id}", response_model=TaskResponse)
async def get_task(task_id: TaskIdPath, service: TaskServiceDep) -> TaskResponse:
    task = await service.get_task(task_id)
    return TaskResponse.from_domain(task)


@router.post("", response_model=TaskResponse, status_code=status.HTTP_201_CREATED)
async def create_task(
    payload: TaskCreateRequest,
    service: TaskServiceDep,
) -> TaskResponse:
    task = await service.create_task(
        title=payload.title,
        description=payload.description,
        priority=payload.priority,
    )
    return TaskResponse.from_domain(task)


@router.patch("/{task_id}", response_model=TaskResponse)
async def patch_task(
    task_id: TaskIdPath,
    payload: TaskPatchRequest,
    service: TaskServiceDep,
) -> TaskResponse:
    task = await service.patch_task(task_id, payload.to_command())
    return TaskResponse.from_domain(task)


@router.delete("/{task_id}", status_code=status.HTTP_204_NO_CONTENT)
async def delete_task(task_id: TaskIdPath, service: TaskServiceDep) -> None:
    await service.delete_task(task_id)
