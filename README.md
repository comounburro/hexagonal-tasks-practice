# Tasks

A small task-management CLI built as a learning project for **Hexagonal
Architecture** (ports and adapters). Tasks are created and read through a
command-line interface, with an in-memory store behind a driven port.

There are no external dependencies and no build tool: it is plain Java,
compiled with `javac` or run from VS Code.

## What it does

The CLI exposes the current use cases:

| Command | Description |
| --- | --- |
| `tasks create <title> [description]` | Create a task and print it |
| `tasks list` | List all tasks |
| `tasks get <id>` | Print a single task by its UUID |
| `tasks help` / `-h` / `--help` | Show usage |

Example:

```bash
java -cp bin App create "Buy milk" "2% milk"
java -cp bin App list
java -cp bin App get 3f2b1c4e-...
```

## Architecture

The code is organized around a dependency rule: **adapters depend inward on
the application, and the application depends on the domain. The domain depends
on nothing.**

```
                 calls                         implements
  ┌──────────────┐        ┌──────────────────┐        ┌────────────────────────┐
  │ CLI adapter  │───────▶│  Input ports     │        │ InMemoryTaskRepository │
  │ (driving)    │        │  (For...)        │        │ (driven adapter)       │
  └──────────────┘        │       ▲          │        └───────────▲────────────┘
                          │       │ implements│                    │ implements
                          │  Use cases        │                    │
                          │       │ uses      │                    │
                          │  Output ports ────┼────────────────────┘
                          │  (For...)         │
                          │       │ uses      │
                          │  Domain (Task)    │
                          └──────────────────┘
```

- **Driving adapter** (`adapters/in/cli`): parses CLI arguments and calls input
  ports. It contains no business rules.
- **Input ports** (`application/ports/in`): the use-case contracts the outside
  world can call.
- **Use cases** (`application/usecases`): orchestrate the domain and driven
  ports. They own the flow, not the rules.
- **Output ports** (`application/ports/out`): what the application needs from
  the outside (here, saving and finding tasks).
- **Driven adapter** (`adapters/out/persistence`): implements output ports.
  Currently an in-memory `ConcurrentHashMap`; no database yet.
- **Domain** (`domain/Task`): the entity and its invariants.

## Project structure

```
src/
  App.java                         composition root (wires adapters + use cases)
  tasks/
    domain/
      Task.java                    entity, validation, identity
    application/
      ports/in/
        ForCreatingTasks.java
        ForRetrievingTasks.java
      ports/out/
        ForSavingTasks.java
        ForFindingTasks.java
      usecases/
        CreateTaskUseCase.java
        ReadingTasksUseCase.java
    adapters/
      in/cli/TaskCli.java          driving adapter
      out/persistence/
        InMemoryTaskRepository.java driven adapter
```

## Domain rules

`Task` is created through `Task.createTask(...)` and loaded through
`Task.reconstitute(...)`. Both enforce the same invariants:

- `id` must not be null and is a `UUID`.
- `title` must be non-null and non-blank.
- `description` is optional but must not exceed 2000 characters.

Identity is the `id`: `equals`/`hashCode` are based on it.

## Running

### VS Code

Open the folder and run `App` using the Java extension. Output classes go to
`bin/` as configured in `.vscode/settings.json`.

### Command line

Requires Java 17+.

```bash
# compile everything into bin/
javac -d bin $(find src -name "*.java")

# run
java -cp bin App list
```

On Windows without a bash shell, compile with:

```bat
dir /s /b src\*.java > sources.txt
javac -d bin @sources.txt
java -cp bin App list
```

### Windows executable

`build-windows.bat` compiles the project and packages it with `jpackage` into a
self-contained Windows application that bundles its own Java runtime, so the
target machine does not need Java installed.

```bat
build-windows.bat
```

This produces:

- `dist\tasks\tasks.exe` — the executable (keep it next to the `app\` and
  `runtime\` folders)
- `dist\tasks-windows.zip` — the same folder zipped for distribution

Requires a full JDK 17+ (for `javac`, `jar`, and `jpackage`).

## Current limitations

- Storage is in-memory only; data is lost when the process exits.
- Only create and read use cases exist; update and delete are not implemented.
- There are no automated tests yet.

## Possible next steps

- Add `ForUpdatingTasks` / `ForDeletingTasks` input ports and use cases.
- Add a persistent driven adapter (e.g. file or JDBC) behind the existing
  output ports.
- Add tests for the domain and use cases.
