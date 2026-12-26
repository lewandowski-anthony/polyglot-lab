# Task Manager API

[![Java](https://img.shields.io/badge/Java-27-ED8B00?logo=openjdk&logoColor=white)](#tech-stack)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.1-6DB33F?logo=springboot&logoColor=white)](#tech-stack)
[![Maven](https://img.shields.io/badge/Maven-Build-C71A36?logo=apachemaven&logoColor=white)](#build--verification)
[![MapStruct](https://img.shields.io/badge/MapStruct-1.7.0-4B5563)](#tech-stack)
[![Lombok](https://img.shields.io/badge/Lombok-Enabled-BC4524)](#tech-stack)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-Database-4169E1?logo=postgresql&logoColor=white)](#configuration)
[![JUnit 5](https://img.shields.io/badge/JUnit-Jupiter-25A162?logo=junit5&logoColor=white)](#testing-strategy)
[![Mockito](https://img.shields.io/badge/Mockito-Extension-78A641)](#testing-strategy)
[![JaCoCo](https://img.shields.io/badge/JaCoCo-0.8.16-9C27B0)](#code-coverage--troubleshooting)

A Spring Boot REST API for managing tasks, structured around **Hexagonal Architecture (Ports & Adapters)** with Domain-Driven Design (DDD) building blocks, MapStruct mappers, Spring Data JPA persistence, and JUnit 5 / Mockito unit tests.

---

## Architecture Overview

The codebase separates HTTP/DTO concerns (`application.rest`), business models/ports (`domain`), and JPA/PostgreSQL persistence (`persistence`).

```mermaid
flowchart LR
    Client["HTTP Client"] --> Controller["TaskController /<br/>TaskControllerImplementation"]

    subgraph Application["Application Layer (REST)"]
        Controller --> DTOs["UpsertTaskDto / ResponseTaskDto /<br/>PageDto + TaskDtoValidator"]
        Controller --> AppMappers["TaskDtoMapper / PageDtoMapper"]
    end

    subgraph Domain["Domain Layer"]
        ReaderPort["TaskReaderPort"]
        WriterPort["TaskWriterPort"]
        TaskModel["Task (updateFrom)"]
        DomainPage["DomainPage / DomainPageable"]
        Exceptions["DomainException / NotFoundException"]
    end

    Controller --> ReaderPort
    Controller --> WriterPort
    Controller -.-> Exceptions

    subgraph Persistence["Persistence Layer (Adapters & JPA)"]
        ReaderAdapter["TaskReaderAdapter"]
        WriterAdapter["TaskWriterAdapter"]
        EntityMappers["TaskEntityMapper / PageMapper /<br/>PageableMapper"]
        Repository["TaskRepository (JpaRepository)"]
        TaskEntity["TaskEntity (@Entity)"]
    end

    ReaderPort --- ReaderAdapter
    WriterPort --- WriterAdapter
    ReaderAdapter --> Repository
    WriterAdapter --> Repository
    ReaderAdapter --> EntityMappers
    WriterAdapter --> EntityMappers
    EntityMappers --> TaskModel
    EntityMappers --> TaskEntity
    Repository --> TaskEntity
    TaskEntity --> DB[("PostgreSQL")]
```

---

## Tech Stack

- **Runtime & Framework:** Java 27 (`<java.version>27</java.version>`), Spring Boot `4.2.1` (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`)
- **Mapping & Boilerplate:** MapStruct `1.7.0`, `lombok-mapstruct-binding` `0.2.0`, Lombok, Apache Commons Lang3 `3.22.0`
- **Database:** PostgreSQL runtime driver (`org.postgresql:postgresql`)
- **Testing:** `spring-boot-starter-data-jpa-test`, `spring-boot-starter-webmvc-test` (JUnit Jupiter, Mockito, AssertJ)
- **Coverage:** `jacoco-maven-plugin` (`0.8.16` recommended for Java 27 class file major version 71 compatibility)

---

## Project Structure

```text
task-manager/
├── pom.xml
└── src/
    ├── main/
    │   ├── java/org/anthony/taskmanager/
    │   │   ├── TaskManagerApplication.java
    │   │   ├── application/rest/
    │   │   │   ├── controllers/
    │   │   │   │   ├── TaskController.java
    │   │   │   │   └── implementation/TaskControllerImplementation.java
    │   │   │   ├── dto/
    │   │   │   │   ├── PageDto.java
    │   │   │   │   └── task/
    │   │   │   │       ├── ResponseTaskDto.java
    │   │   │   │       ├── UpsertTaskDto.java
    │   │   │   │       └── validator/TaskDtoValidator.java
    │   │   │   └── mapper/
    │   │   │       ├── PageDtoMapper.java
    │   │   │       └── TaskDtoMapper.java
    │   │   ├── domain/
    │   │   │   ├── common/
    │   │   │   │   ├── exception/ (DomainException, NotFoundException)
    │   │   │   │   └── model/ (DomainPage, DomainPageable)
    │   │   │   └── task/
    │   │   │       ├── enumeration/TaskPriority.java
    │   │   │       ├── model/Task.java
    │   │   │       └── port/ (TaskReaderPort, TaskWriterPort)
    │   │   └── persistence/
    │   │       ├── common/mapper/ (PageMapper, PageableMapper)
    │   │       └── task/
    │   │           ├── adapter/ (TaskReaderAdapter, TaskWriterAdapter)
    │   │           ├── entity/TaskEntity.java
    │   │           ├── mapper/TaskEntityMapper.java
    │   │           └── repository/TaskRepository.java
    │   └── resources/application.yaml
    └── test/java/org/anthony/taskmanager/
        └── TaskManagerApplicationTests.java
```

---

## REST API Endpoints

Base path: `/tasks`

| Method   | Path                   | Parameters / Body                                     | Behavior / Notes                                                     |
| :------- | :--------------------- | :---------------------------------------------------- | :------------------------------------------------------------------- |
| `GET`    | `/tasks/{id}`          | `@PathVariable Long id`                               | Returns `ResponseTaskDto` or throws `NotFoundException`              |
| `GET`    | `/tasks`               | `page` (default `0`), `size` (default `10`)           | Returns `PageDto<ResponseTaskDto>`                                   |
| `POST`   | `/tasks`               | `@RequestBody UpsertTaskDto`                          | Creates task via `TaskWriterPort`                                    |
| `PUT`    | `/tasks/{id}`          | `@PathVariable Long id`, `@RequestBody UpsertTaskDto` | Updates task via `TaskWriterPort`                                    |
| `PATCH`  | `/tasks/{id}/complete` | `@PathVariable Long id`                               | Stubbed in `TaskControllerImplementation` (currently returns `null`) |
| `DELETE` | `/tasks/{id}`          | `@PathVariable Long id`                               | Deletes task via `TaskWriterPort`                                    |

### Validation & Domain Rules

- **`TaskDtoValidator`:** Requires non-blank `title` up to `255` characters; allows `priority` to be `null` or one of `LOW`, `MEDIUM`, `HIGH`; defaults `completed` to `false` when `null`.
- **`DomainPageable`:** Rejects negative `page` indices and non-positive (`<= 0`) `size` values; computes `offset()` as `(long) page * size`.
- **`Task.updateFrom(Task)`:** Rejects `null` updates; preserves existing `title` if blank, and preserves `description`, `completed`, and `priority` if `null`, while refreshing `updatedAt`.
- **`TaskEntity`:** Uses `@PrePersist` and `@PreUpdate` hooks to manage `createdAt` and `updatedAt` timestamps.

---

## Configuration

Database settings are read from `src/main/resources/application.yaml` using environment variables with local defaults:

| Variable              | Default                                         | Purpose             |
| :-------------------- | :---------------------------------------------- | :------------------ |
| `DATASOURCE_URL`      | `jdbc:postgresql://localhost:5432/task_manager` | JDBC connection URL |
| `DATASOURCE_USERNAME` | `admin`                                         | Database username   |
| `DATASOURCE_PASSWORD` | `password`                                      | Database password   |
| `DATASOURCE_DRIVER`   | `org.postgresql.Driver`                         | JDBC driver class   |

---

## Build & Verification

```bash
# Run unit tests
mvn clean test

# Run tests, package, and generate JaCoCo report
mvn clean verify
```

---

## Testing Strategy

- **Domain layer:** Pure JUnit 5 + AssertJ tests for `DomainPageable`, `Task`, and exceptions without Spring or Mockito.
- **DTO validation & mappers:** Tests for `TaskDtoValidator`, DTO record defaults, `TaskDtoMapper`, and `PageDtoMapper`.
- **Persistence adapters & mappers:** `MockitoExtension` unit tests for `TaskReaderAdapter` and `TaskWriterAdapter` using real/spied MapStruct mappers (`TaskEntityMapper`, `PageableMapper`, `PageMapper`).
- **Controller unit tests:** `MockitoExtension` tests for `TaskControllerImplementation` verifying delegation, mapping, and `NotFoundException` handling.
- **Integration tests (recommended separately):** `@DataJpaTest` (e.g., Testcontainers/PostgreSQL) for `TaskRepository` and lifecycle hooks, and `@WebMvcTest` for HTTP status codes, JSON serialization, and `@ControllerAdvice`.

---

## Code Coverage & Troubleshooting

- **JaCoCo report location:** `target/site/jacoco/index.html` and `target/site/jacoco/jacoco.xml` (execution data: `target/jacoco.exec`).
- **Java 27 bytecode error (`Unsupported class file major version 71`):** Older JaCoCo agent versions can fail to instrument JDK 27 classes; use `jacoco-maven-plugin` `0.8.16` and re-run `mvn clean verify`.
- **Known implementation note:** `TaskWriterAdapter.updateTaskById` currently passes the `void` result of `existingTask.updateFrom(task)` into `taskEntityMapper.toEntity(...)`, which needs to be corrected before compiling tests that exercise that branch.****
