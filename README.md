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

## Running the GUI

- `javac -cp ojdbc11-23.9.0.25.07.jar -d out $(find src -name "*.java")`
- `java -cp "out:ojdbc11-23.9.0.25.07.jar" com.library.gui.GuiMain`

To enable debug logging of technical SQL/ORA details to `stderr`, set `Main.DEBUG = true` and recompile.

## Acceptance Checks

1. Add author `"omar"`, country `"eygypt"`, empty birth date: succeeds and prints the generated ID (not NULL, no error).
2. Add author with a birth date in `YYYY-MM-DD`: stored correctly.
3. Add author with empty country and empty birth date: succeeds, stores `NULL`.
4. List, find by ID, update, and delete an author. Deleting an author linked to books shows the "linked" message.
5. Add a book with a valid author and category: succeeds. With an invalid author ID: friendly "does not exist" message.
6. Add a member with an email without `@`: rejected with a friendly message.
7. Borrow for an `ACTIVE` member with no open loan: succeeds, `AVAILABLE_COPIES` decreases. Borrow again for the same member: rejected.
8. Return the loan: `RETURN_DATE` set, `AVAILABLE_COPIES` increases.
9. Invalid menu input (letters, out-of-range numbers, empty input) never crashes the app.
