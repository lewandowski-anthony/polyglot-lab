# Task Manager API (Go)

A pragmatic hexagonal HTTP API in Go 1.22+ backed by PostgreSQL (`database/sql` + `pgx`), migrated from a Java Spring Boot mindset without heavy abstractions, reflection-based DI containers, or code generation.

## Architecture & Dependency Flow

Dependencies point inward toward the domain package (`internal/domain/task`). `cmd/api` is only a thin process entrypoint; `internal/app` owns lifecycle wiring, timeouts, and graceful shutdown.

```mermaid
flowchart LR
    Client["HTTP Client / curl"] --> Router["adapters/http\nrouter.go (ServeMux)"]
    Router --> Health["GET /health\nDB.PingContext"]
    Router --> TaskH["TaskHandler\nDTOs + validation"]
    TaskH --> Port["domain/task\nTaskPort + ErrNotFound"]
    Port --> Repo["adapters/postgres\nTaskRepository"]
    Repo --> Pool["*sql.DB pool\n(pgx driver)"]
    Pool --> PG[("PostgreSQL\nDocker Compose")]

    subgraph Lifecycle["internal/app/app.go"]
        Config["config.Load()"] --> OpenDB["postgres.OpenDB()"]
        OpenDB --> Repo
        Repo --> TaskH
        TaskH --> Router
        Shutdown["ctx.Done() -> srv.Shutdown()"]
    end
```

```mermaid
sequenceDiagram
    autonumber
    participant C as Client
    participant R as ServeMux Router
    participant H as TaskHandler
    participant P as task.TaskPort
    participant DB as postgres.TaskRepository
    participant PG as PostgreSQL

    C->>R: PATCH /tasks/{id} (JSON body)
    R->>H: Dispatch via "PATCH /tasks/{id}"
    H->>H: parseID(r) & decode patchTaskRequest (*T pointers)
    H->>P: GetByID(ctx, id)
    P->>DB: QueryRowContext
    DB->>PG: SELECT ... WHERE id = $1
    PG-->>DB: row or ErrNoRows
    DB-->>P: task.Task or task.ErrNotFound
    H->>H: Apply non-nil pointer fields + UpdatedAt = UTC
    H->>P: Update(ctx, existing)
    P->>DB: ExecContext / QueryRowContext
    DB->>PG: UPDATE tasks SET ...
    PG-->>DB: updated row
    H-->>C: 200 OK (taskResponse JSON)
```

## Project Structure

```text
cmd/api/
  main.go                      # Signal handling (SIGINT/SIGTERM), root context, calls app.Run
internal/
  app/
    app.go                     # Config load, DB pool ownership, explicit DI wiring, graceful shutdown
  config/
    config.go                  # Reads env vars, parses durations/addrs, validates required fields
  domain/
    task/
      task.go                  # Task entity, Priority type, TaskPort interface, ErrNotFound
  adapters/
    http/
      router.go                # Central ServeMux assembly, Pinger interface, GET /health
      respond.go               # writeJSON, parseID, writeTaskError (shared HTTP helpers)
      task_handler.go          # Task endpoints + scoped request/response DTOs + mappers
    postgres/
      db.go                    # OpenDB (*sql.DB pool config, timeouts, PingContext)
      task_repository.go       # TaskRepository implementing task.TaskPort
```

## Configuration & Environment (12-Factor Externalized)

Go does not read or parse `.env` files internally. Variables are sourced into the shell process before running `go run` or the compiled binary.

```dotenv
export DATABASE_URL="postgres://admin:password@localhost:5432/task_manager?sslmode=disable"
export DB_USER="admin"
export DB_PASSWORD="password"
export HTTP_ADDR=":8080"
export SHUTDOWN_TIMEOUT="10s"
```

### PowerShell

```powershell
# env.ps1 (dot-source into current process)
Get-Content .env.local | ForEach-Object {
    $line = $_.Trim()
    if (-not $line -or $line.StartsWith('#')) { return }
    $line = $line -replace '^export\s+', ''
    $k, $v = $line -split '=', 2
    if ($k -and $null -ne $v) {
        [Environment]::SetEnvironmentVariable($k.Trim(), $v.Trim().Trim('"').Trim("'"), 'Process')
    }
}

. .\env.ps1
go run ./cmd/api
```

### Bash / Git Bash / WSL

```bash
set -a
source .env.local
set +a
go run ./cmd/api
```

## HTTP Endpoints & Contract Details

* `GET /health` — Calls `db.PingContext(r.Context())`. Returns `200 OK` (`ok`) or `503 Service Unavailable` (`database unavailable`).
* `GET /tasks` — Lists tasks, mapped to `[]taskResponse`.
* `GET /tasks/{id}` — Parses path ID via `r.PathValue("id")`. Returns `400 Bad Request` on invalid ID, `404 Not Found` on `task.ErrNotFound`, `200 OK` with `taskResponse`.
* `POST /tasks` — Decodes `createTaskRequest`, validates `Title != ""`, stamps `CreatedAt`/`UpdatedAt` in UTC, delegates to `TaskPort.Create`, returns `201 Created`.
* `PATCH /tasks/{id}` — Decodes `patchTaskRequest` using pointers (`*string`, `*bool`, `*task.Priority`) so omitted fields stay untouched while explicit `false` or non-empty strings apply cleanly. Loads existing record first, rejects empty `*Title` with `400`, updates `UpdatedAt`, returns `200 OK`.
* `DELETE /tasks/{id}` — Calls `TaskPort.Delete`, maps `task.ErrNotFound` to `404`, returns `204 No Content` on success.

## Key Differences from Java Spring Boot

* **Packages are folders, not classes:** Every `.go` file in `internal/adapters/postgres` declares `package postgres`, so `OpenDB`, `TaskRepository`, and `NewTaskRepository` share one namespace. Imports reference the folder path, and exported vs. unexported visibility is determined by identifier capitalization rather than `public`/`private`/`package-private` modifiers.
* **Explicit wiring & ownership instead of DI containers:** No classpath scanning, `@Component`, or reflection proxies. `app.Run` constructs `db`, `repo`, `taskHandler`, and `router` in order. Ownership is explicit: `app.Run` owns `defer db.Close()`, while repositories borrow `*sql.DB` and never close it.
* **Handler-scoped routing without annotations:** Routes are not registered in `app.go` and not scattered across `@RestController` annotations. `router.go` assembles `http.NewServeMux()` with Go 1.22+ method+pattern rules (`"PATCH /tasks/{id}"`), and each resource exposes a `Register(mux *http.ServeMux)` method so adding `UserHandler` later does not bloat a single handler struct.
* **Lean, local DTOs over per-verb DTO packages:** `createTaskRequest`, `patchTaskRequest`, and `taskResponse` live inside `task_handler.go` next to their mappers (`toTaskResponse`). This prevents clients from mutating server-managed fields (`id`, `created_at`, `updated_at`) while avoiding Spring-style `dto/request/response/mapper` sprawl.
* **Multi-repo & explicit transactions without `@Transactional`:** Multiple repositories (`TaskRepository`, `UserRepository`) share the single `*sql.DB` pool without creating a monolithic `Store`. When an operation must span multiple repositories atomically, transactions are made explicit (for example via a shared `DBTX` interface covering `*sql.DB` and `*sql.Tx`, or a `WithTx` helper in `app`/use-case code) instead of relying on AOP proxies that can silently fail on internal calls.
* **Value errors instead of exception hierarchies:** Domain failures like `task.ErrNotFound` are returned as explicit `error` values and translated at the HTTP boundary in `respond.go` using `errors.Is`, keeping control flow visible and avoiding global `@ControllerAdvice` magic.
