# To Do List

Command-line to-do manager written in Java with in-memory storage.
Software Design Principles, individual midterm.
Ilkay Farivar, student ID 40313427.

## Requirements

JDK 17 or newer (`java -version`, `javac -version`).

## Run

    ./run.sh        # Linux / macOS
    run.bat         # Windows

Data is kept in memory and is lost when the program exits.

## Test

    ./test.sh       # Linux / macOS
    test.bat        # Windows

- `tests/scenarios/*.in` are scripted CLI sessions for all user stories. The `*.out` files were
  recorded from the initial version (before refactoring); the final version must match them exactly.
- `tests/ServiceTest.java` checks services, ownership and repository failures.

## Project structure

    src/ir/aut/todo/
      app/                 Main: creates and wires all objects
      cli/                 menu and one command class per action
      service/             use cases, session, ownership checks, password hashing
      domain/              entities, value objects, business rules
      repository/          repository interfaces and their contracts
      repository/memory/   in-memory implementations
    tests/                 behaviour scenarios and service tests
    diagrams/              PlantUML sources (.puml) with rendered .svg and .png
    report/                project report (Persian)

Dependency direction: `cli -> service -> repository interfaces`; all layers may use `domain`.
