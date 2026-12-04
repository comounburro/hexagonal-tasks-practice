# Tasks

A small task-management CLI built as a learning project for **Hexagonal
Architecture** (ports and adapters). Tasks are created, read, and deleted
through a command-line interface. Storage is SQLite by default, with an
in-memory adapter available for experiments and tests.

The only external dependency is the SQLite JDBC driver in `lib/`. There is
still no build tool: the project is plain Java, compiled with `javac` or run
from VS Code.

## What it does

The CLI exposes the current use cases:

| Command | Description |
| --- | --- |
| `tasks create <title> [description]` | Create a task and print it |
| `tasks list` | List all tasks |
| `tasks get <id>` | Print a single task by its UUID |
| `tasks delete <id>` | Delete a task by its UUID |
| `tasks help` / `-h` / `--help` | Show usage |

Example:

```bash
java -cp "bin:lib/*" App create "Buy milk" "2% milk"
java -cp "bin:lib/*" App list
java -cp "bin:lib/*" App get 3f2b1c4e-...
java -cp "bin:lib/*" App delete 3f2b1c4e-...
```

`get` prints `Task not found.` for an unknown id. `delete` reports an error and
exits with code `1` when the id does not exist.

## Storage

By default, the CLI stores tasks in `tasks.db` in the current directory. The
schema is created automatically on first use.

| Environment variable | Default | Meaning |
| --- | --- | --- |
| `TASKS_STORAGE` | `sqlite` | `sqlite` or `memory` |
| `TASKS_DB` | `tasks.db` | SQLite database file path |

Examples:

```bash
# SQLite (default)
java -cp "bin:lib/*" App create "Buy milk" "2% milk"

# In-memory ConcurrentHashMap adapter
TASKS_STORAGE=memory java -cp "bin:lib/*" App list

# A different SQLite file
TASKS_DB=/tmp/tasks.db java -cp "bin:lib/*" App list
```

On Windows, replace `bin:lib/*` with `bin;lib\*` and set variables with `set`.

## Architecture

The code is organized around a dependency rule: **adapters depend inward on
the application, and the application depends on the domain. The domain depends
on nothing.**

```
                 calls                         implements
  ┌──────────────┐        ┌──────────────────┐        ┌────────────────────────┐
  │ CLI adapter  │───────▶│  Input ports     │        │ SqliteTaskRepository   │
  │ (driving)    │        │  (For...)        │        │ InMemoryTaskRepository │
  └──────────────┘        │       ▲          │        │ (driven adapters)      │
                          │       │ implements│        └───────────▲────────────┘
                          │  Use cases        │                    │ implements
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
  ports. They own the flow, not the rules. Deleting a missing task raises
  `TaskNotFound`.
- **Output ports** (`application/ports/out`): what the application needs from
  the outside (here, saving, finding, and deleting tasks).
- **Driven adapters** (`adapters/out/persistence`): implement the output ports.
  SQLite is the default; the in-memory `ConcurrentHashMap` adapter remains
  available for experiments and tests.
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
        ForRemovingTasks.java
        ForRetrievingTasks.java
      ports/out/
        ForDeletingTasks.java
        ForSavingTasks.java
        ForFindingTasks.java
      usecases/
        CreateTaskUseCase.java
        DeleteTasksUseCase.java
        ReadingTasksUseCase.java
      exceptions/
        TaskNotFound.java
    adapters/
      in/cli/TaskCli.java          driving adapter
      out/persistence/
        InMemoryTaskRepository.java driven adapter
        SqliteTaskRepository.java   driven adapter
        exceptions/
          TaskPersistenceException.java
lib/
  sqlite-jdbc-3.54.1.0.jar         JDBC driver (runtime dependency)
test/
  tasks/adapters/out/persistence/
    SqliteTaskRepositorySmokeTest.java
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
`bin/` as configured in `.vscode/settings.json`, and the SQLite driver in
`lib/` is already on the project classpath.

### Command line

Requires Java 17+.

```bash
# compile everything into bin/
javac -cp "lib/*" -d bin $(find src -name "*.java")

# run
java -cp "bin:lib/*" App list
```

On Windows without a bash shell, compile with:

```bat
dir /s /b src\*.java > sources.txt
javac -cp "lib\*" -d bin @sources.txt
java -cp "bin;lib\*" App list
```

On JDK 24+, the SQLite driver may print a native-access warning. If your JDK
supports it (JDK 22+), add `--enable-native-access=ALL-UNNAMED` to the `java`
command to silence it.

### Tests

The smoke test uses an in-memory SQLite database and does not touch `tasks.db`:

```bash
javac -cp "bin:lib/*" -d bin-test \
  test/tasks/adapters/out/persistence/SqliteTaskRepositorySmokeTest.java
java -cp "bin:bin-test:lib/*" \
  tasks.adapters.out.persistence.SqliteTaskRepositorySmokeTest
```

On Windows, use `;` as the classpath separator.

### Windows executable

`build-windows.bat` compiles the project and packages it with `jpackage` into a
self-contained Windows application that bundles its own Java runtime, so the
target machine does not need Java installed. The script also copies the SQLite
driver into the packaged app and adds it to the manifest classpath.

```bat
build-windows.bat
```

This produces:

- `dist\tasks\tasks.exe` — the executable (keep it next to the `app\` and
  `runtime\` folders)
- `dist\tasks-windows.zip` — the same folder zipped for distribution

Requires a full JDK 17+ (for `javac`, `jar`, and `jpackage`).

## Current limitations

- The SQLite repository holds a single JDBC connection and is not thread-safe.
  The CLI is single-threaded, so this is sufficient for now.
- Schema creation uses `CREATE TABLE IF NOT EXISTS`; there are no migrations.
- Only create, read, and delete use cases exist; update is not implemented.
- Tests are a small main-based smoke test, not a full test suite.

## Possible next steps

- Add a `ForUpdatingTasks` input port and update use case.
- Add migrations (Flyway/Liquibase) or a versioned schema.
- Add JUnit tests for the domain, use cases, and adapters.
- Consider Maven or Gradle if the project grows beyond a learning exercise.
