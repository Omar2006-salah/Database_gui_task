# Library Console CRUD Application

A minimal 3-tier console Java 17 application for the Oracle Free library database (`UI -> Service -> DAO -> DB`).

## Prerequisites

- Java 17+ (`javac`, `java`)
- Oracle Free running at `jdbc:oracle:thin:@localhost:1521/FREEPDB1` (configured in `important/db.properties`)
- Oracle JDBC driver `ojdbc11-23.9.0.25.07.jar` at the project root

## Compile & Run

```bash
javac --release 17 -cp ojdbc11-23.9.0.25.07.jar -d out $(find src -name "*.java")
java -cp "out:ojdbc11-23.9.0.25.07.jar" com.library.Main
```

To enable debug logging of technical SQL/ORA details to `stderr`:

```bash
java -Ddebug=true -cp "out:ojdbc11-23.9.0.25.07.jar" com.library.Main
```

## Acceptance Checks

1. Add an author, list authors, update that author, delete it. Deleting an author linked to books shows a friendly "linked" message without crashing.
2. Add a book with a valid author and category ID. Adding one with an invalid author ID shows a friendly message.
3. Add a member with an email without `@` is rejected with a friendly message.
4. Borrow a book for an `ACTIVE` member with no open loan: succeeds and decrements `AVAILABLE_COPIES`.
5. Borrow for a member who already has an open loan: rejected with a friendly message.
6. Return the loan: sets `RETURN_DATE` and increments `AVAILABLE_COPIES`.
7. Invalid menu input (letters, out-of-range numbers, empty input) re-prompts without crashing.
