from fastapi import FastAPI

from task_api.adapters.http.exception_handlers import register_exception_handlers
from task_api.adapters.http.router import router as api_router
from task_api.core.lifespan import lifespan


def create_app() -> FastAPI:
    app = FastAPI(title="Task Manager API", lifespan=lifespan)
    register_exception_handlers(app)
    app.include_router(api_router)
    return app


app = create_app()
