# Polyglot Lab

**Learn programming languages by building real-world projects.**

Polyglot Lab is an educational playground dedicated to learning, experimenting with, and comparing different programming languages and technologies through hands-on projects.

The goal is to build the same applications using different languages, understand their ecosystems, explore their design philosophies, and discover their strengths and trade-offs.

## Learning Goals

- Learn multiple programming languages through practical projects.
- Understand different programming paradigms and design philosophies.
- Explore backend development and REST API design.
- Compare frameworks, libraries, and tooling.
- Apply clean code and software architecture principles.
- Understand each language's approach to concurrency, error handling, testing, and performance.
- Develop a broader perspective as a software engineer.

## Languages & Technologies

| Language | Framework | Status |
|---|---|---|
| Java | Spring Boot | In progress |
| Go | Gin / Chi | Planned |
| Python | FastAPI | Planned |
| Rust | Axum | Planned |

More languages and technologies may be added over time.

## Projects

Each project is implemented in multiple languages while following the same functional requirements.

### 1. Task Manager API

A simple REST API to manage tasks.

**Features:**
- Create a task
- Retrieve all tasks
- Retrieve a task by ID
- Update a task
- Mark a task as completed
- Delete a task

**Concepts covered:**
- HTTP methods and REST principles
- CRUD operations
- Application architecture
- Dependency injection
- Error handling
- Unit and integration testing

## Repository Structure

```text
polyglot-lab/
│
├── README.md
│
├── projects/
│   └── task-manager-api/
│       ├── README.md
│       ├── docs/
│       │   └── api-specification.md
│       ├── java/
│       ├── go/
│       ├── python/
│       └── rust/
│
└── docs/
    ├── learning-roadmap.md
    └── language-comparison.md
```

## Learning Approach

For each project:

1. Define the functional requirements.
2. Design the API and its expected behavior.
3. Implement the solution in one language.
4. Write tests and validate the implementation.
5. Rebuild the same project using another language.
6. Compare the approaches, tools, and architectural decisions.
7. Document the key differences and lessons learned.

The objective is not just to learn syntax, but to understand how different languages approach the same engineering problems.

## Philosophy

**Same problems. Different languages. Different perspectives.**

Learn by building, experiment by comparing, and improve by understanding.
