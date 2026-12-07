# Campus Event Registration System: LSP Semester Project

A Java application that manages Howard University campus events, attendees, and
event registrations. It enforces the project's business rules: unique identifiers,
event capacity, no duplicate registrations, and no registrations for CLOSED or CANCELED
events. It reports every invalid operation with a custom exception.

As the project specification allows, the application has no GUI, command-line menu,
or driver program. **All functionality is demonstrated by the JUnit 5 test suite**, so
"running the application" means compiling it and running the tests (see below).

## Deliverables

| File | Contents |
| --- | --- |
| `project/LSP_Project.zip` | Official software submission: `src/org/howard/edu/lsp/project/` and `test/org/howard/edu/lsp/project/` only |
| `project/CloudArchitecture.pdf` | Cloud architecture document with diagram (AWS) |
| `project/README.md` | This file |

## Requirements

- **JDK 17 or later** (developed and tested with OpenJDK 21). Check with `java -version`.
- **JUnit 5 console launcher**: `junit-platform-console-standalone-1.11.4.jar`. It is
  included in this repository at `lib/`. If you are working from the ZIP file only,
  download it from Maven Central:
  <https://repo1.maven.org/maven2/org/junit/platform/junit-platform-console-standalone/1.11.4/junit-platform-console-standalone-1.11.4.jar>
  and save it as `lib/junit-platform-console-standalone-1.11.4.jar` next to `src/` and `test/`.

The project has no other dependencies and needs no build tool such as Maven or Gradle.

## Compile and run the tests

Run all commands from the **repository root**, the folder that contains `src/`, `test/`, and `lib/`.

### Windows (PowerShell)

```powershell
# 1. Compile the application
javac -d out/main src/org/howard/edu/lsp/project/exception/*.java src/org/howard/edu/lsp/project/model/*.java src/org/howard/edu/lsp/project/repository/*.java src/org/howard/edu/lsp/project/service/*.java

# 2. Compile the tests
javac -d out/test -cp "out/main;lib/junit-platform-console-standalone-1.11.4.jar" test/org/howard/edu/lsp/project/model/*.java test/org/howard/edu/lsp/project/repository/*.java test/org/howard/edu/lsp/project/service/*.java

# 3. Run the tests
java -jar lib/junit-platform-console-standalone-1.11.4.jar execute --class-path "out/main;out/test" --select-package org.howard.edu.lsp.project
```

### macOS / Linux (bash or zsh)

These are the same commands, except that the classpath separator is `:` instead of `;`.

```bash
javac -d out/main src/org/howard/edu/lsp/project/{exception,model,repository,service}/*.java

javac -d out/test -cp "out/main:lib/junit-platform-console-standalone-1.11.4.jar" test/org/howard/edu/lsp/project/{model,repository,service}/*.java

java -jar lib/junit-platform-console-standalone-1.11.4.jar execute --class-path "out/main:out/test" --select-package org.howard.edu.lsp.project
```

### Expected result

The launcher prints a tree of test results and ends with a summary like this:

```
[        84 tests successful      ]
[         0 tests failed          ]
```

### Running in an IDE

- **VS Code** (with the Extension Pack for Java): open the repository folder, then open the
  Testing view (beaker icon) and run the `org.howard.edu.lsp.project` tests.
- **Eclipse / IntelliJ**: mark `src` as a source folder and `test` as a test source folder,
  add JUnit 5 to the build path, then right-click the `test/org/howard/edu/lsp/project`
  folder and choose *Run As > JUnit Test*.

## Design overview

All code is in the base package `org.howard.edu.lsp.project`:

| Package | Classes | Responsibility |
| --- | --- | --- |
| `model` | `Event`, `Attendee`, `Registration`, `EventStatus`, `RegistrationStatus` | Domain objects. Each validates its own data and controls its own status changes (for example, `Event.close()` and `Registration.cancel()`). |
| `exception` | `EventSystemException` and 10 subclasses | Checked custom exceptions, one per kind of invalid operation. All share a common base type. |
| `repository` | `EventRepository`, `AttendeeRepository`, `RegistrationRepository` and their `InMemory…` versions | Storage behind interfaces, so the storage technology can change (for example, to DynamoDB in the cloud design) without touching business logic. |
| `service` | `EventService`, `AttendeeService`, `RegistrationService` | Business rules that involve more than one object: duplicate ids, the event-date rule, capacity, and duplicate registrations. |

The services receive their repositories and a `java.time.Clock` through their
constructors. The tests use a fixed clock, so date-based rules give the same result on
any day.

### Requirement coverage

| # | Functional requirement | Method |
| --- | --- | --- |
| 1 | Create events | `EventService.createEvent` |
| 2 | Retrieve event information | `EventService.getEvent`, `getAllEvents` |
| 3 | Modify an event before its date | `EventService.updateEvent` |
| 4 | Close an event | `EventService.closeEvent` |
| 5 | Cancel an event | `EventService.cancelEvent` |
| 6 | Create attendees | `AttendeeService.createAttendee` |
| 7 | Retrieve attendee information | `AttendeeService.getAttendee`, `getAllAttendees` |
| 8 | Register an attendee for an event | `RegistrationService.register` |
| 9 | Cancel a registration | `RegistrationService.cancelRegistration` |
| 10 | Attendees registered for an event | `RegistrationService.getAttendeesForEvent` |
| 11 | Events an attendee is registered for | `RegistrationService.getEventsForAttendee` |

### Exceptions

| Exception | Thrown when |
| --- | --- |
| `DuplicateEventException` / `DuplicateAttendeeException` | An id is already in use |
| `EventNotFoundException` / `AttendeeNotFoundException` / `RegistrationNotFoundException` | An id does not exist |
| `EventNotOpenException` | Registering for a CLOSED or CANCELED event |
| `DuplicateRegistrationException` | The attendee already has an active registration for the event |
| `EventFullException` | The event's capacity has been reached |
| `EventModificationException` | Updating an event on or after its date, or lowering capacity below the number of active registrations |
| `InvalidStatusTransitionException` | Closing an event that is not OPEN, canceling an already canceled event, or canceling an already canceled registration |

Invalid input data, such as blank names, a capacity below 1, or a malformed email,
throws the standard `IllegalArgumentException`.

### Interpretation of requirements

These points are not fully specified by the requirements. They are implemented as
described here and covered by tests:

- **Who registers.** "Registered" means the registration is ACTIVE. Canceled
  registrations do not count toward capacity or appear in query results, and an attendee
  may register again after canceling.
- **Event date rule.** An event can be modified only while the current time is *before*
  its scheduled date and time.
- **Capacity on update.** Lowering capacity below the current number of active
  registrations is rejected, so the capacity is never exceeded.
- **Status changes.** Only an OPEN event can be closed. OPEN and CLOSED events can be
  canceled. A closed or canceled event cannot be reopened.
- **Canceling an event** leaves its registrations as they are and blocks new ones.
- **"Authorized users."** The Java application has no login. The cloud design handles
  authorization with an Amazon Cognito administrator group (see `CloudArchitecture.pdf`, section 5).
- **Registration ids** are generated by the system (`REG-1`, `REG-2`, …). Event and attendee ids are supplied by the caller.
