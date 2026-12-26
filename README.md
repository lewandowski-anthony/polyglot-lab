# Polyglot Lab

**Learn programming languages by building real-world projects.**

Polyglot Lab is an educational playground dedicated to learning, experimenting with, and comparing different programming languages and technologies through hands-on projects.

The goal is to build the same applications using different languages, understand their ecosystems, explore their design philosophies, and discover their strengths and trade-offs.

## Why Polyglot Lab?

Learning a programming language is not just about understanding its syntax or memorizing its standard library. It is about understanding how to solve problems, structure applications, and make engineering decisions using that language.

As developers, we often become comfortable with a particular language and its ecosystem. While this expertise is valuable, exploring other languages helps us challenge our habits, question familiar patterns, and discover alternative ways of thinking.

Polyglot Lab was created with this idea in mind.

By implementing the same projects in different programming languages, we can:

- **Understand different philosophies:** Discover how languages approach typing, memory management, concurrency, error handling, and abstraction.
- **Challenge established habits:** Avoid blindly applying patterns from one ecosystem to another.
- **Compare architectural approaches:** Explore how the same architecture can be implemented differently depending on the language and its ecosystem.
- **Understand trade-offs:** Identify the strengths, weaknesses, and practical implications of different technical choices.
- **Become better engineers:** Develop the ability to choose the right tools and approaches based on the problem rather than personal familiarity.

The purpose is not to find the "best" programming language, but to understand why different languages exist, what they are good at, and when to use them.

Ultimately, the goal is to grow beyond language-specific knowledge and develop a broader software engineering mindset.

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
├── .gitignore
│
├── projects/task-manager-api/infrastructure/
│   └── docker-compose.yml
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

1. **Define the requirements:** Understand the problem and identify the expected features.
2. **Design the solution:** Define the API contract, architecture, and expected behavior.
3. **Implement:** Build the application using one programming language.
4. **Test:** Write unit and integration tests to validate the implementation.
5. **Rebuild:** Implement the same project using another programming language.
6. **Compare:** Analyze the approaches, tools, design choices, and architectural decisions.
7. **Document:** Record key differences, lessons learned, and personal observations.

The objective is not just to learn syntax, but to understand how different languages approach the same engineering problems.

### Important Principle

All implementations should respect the same functional requirements and API contract.

However, the internal architecture and code organization should follow each language's conventions and best practices.

The goal is not to force every language into the same structure, but to understand how each ecosystem solves the same problem in its own way.

## Philosophy

**Same problems. Different languages. Different perspectives.**

Learn by building, experiment by comparing, and improve by understanding.
