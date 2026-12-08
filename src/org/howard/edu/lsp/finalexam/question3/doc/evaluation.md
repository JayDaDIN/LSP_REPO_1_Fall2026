# Question 3, Part A: Object-Oriented Design Evaluation

`ReservationProcessor` works, but it is a procedural program written inside a class. It has the following design
deficiencies.

## 1. One class with many unrelated responsibilities (low cohesion, a "god class")

`processReservation()` does at least six separate jobs in one method:

1. looks up an hourly rate from `facilityType`
2. applies a discount from `requesterType`
3. formats and prints a confirmation with `System.out.println`
4. persists the reservation by appending to `reservations.txt` with a `FileWriter`
5. "sends" a confirmation to `requesterEmail`
6. timestamps the processing with `LocalDateTime.now()`

This violates the Single Responsibility Principle and Riel's heuristic that a class should capture one key
abstraction. The class has many unrelated reasons to change: a new rate table, a new student discount, a different
receipt format, moving from a text file to a database, or sending real email would each require editing this one
method. Every such edit risks breaking the other five behaviors, and no behavior can be reused on its own. For
example, the pricing cannot be used to quote a price without also printing, writing a file, and sending a
notification.

## 2. No data hiding: all state is in public fields

`requesterName`, `requesterEmail`, `facilityName`, `facilityType`, `requesterType`, and `hours` are all `public`.
This breaks encapsulation and Riel's heuristic that all data should be hidden within its class. Any code can set
`hours` to a negative number or `facilityType` to an arbitrary string, and the class cannot protect its own
invariants. There is also no constructor, so a `ReservationProcessor` can exist in an incomplete state. It depends on
callers remembering to set six fields before calling `processReservation()`. Callers are coupled to the class's
internal representation instead of a controlled public interface.

## 3. Missing domain abstractions

The design has no `Requester`, `Facility`, or `Reservation` objects. Instead, details of a person (`requesterName`,
`requesterEmail`, `requesterType`) and details of a room (`facilityName`, `facilityType`) are mixed together as
loose fields of a class named after an action ("Processor"). Riel warns against classes that are really a function
in disguise and in favor of modeling the real entities of the domain. Because there is no `Reservation` object, the
result of processing (the computed `total` and the time) is never kept as an object. It exists only as a local
variable that is printed and written to a file. Nothing else in the application can ask a reservation for its cost
or requester.

## 4. Type codes and explicit case analysis instead of polymorphism

Facility pricing and requester discounts are chosen with `if / else if` chains on string type codes (`"CLASSROOM"`,
`"CONFERENCE_ROOM"`, `"AUDITORIUM"`, `"STUDENT"`, `"FACULTY"`). This violates the Open/Closed Principle and Riel's
heuristic to avoid explicit case analysis on an object's type. Adding a facility type (for example a "LAB") or a
requester category (for example "ALUMNI") means modifying `processReservation()` itself. The rate is also not
attached to the facility it describes, and the discount is not attached to the requester category it belongs to.
The knowledge is in the wrong place. String codes are also unchecked: a typo like `"Student"` silently gets no
discount.

## 5. Tight coupling to concrete infrastructure (no abstractions to depend on)

The class directly creates and uses concrete low-level details:

- a `FileWriter` with the hard-coded file name `"reservations.txt"`
- `System.out` for both the receipt and the "email"
- the system clock through `LocalDateTime.now()`

High-level business policy (pricing a reservation) depends directly on low-level details, which contradicts the
Dependency Inversion Principle. There is no interface such as a repository or notifier, so the storage mechanism or
notification channel cannot be replaced without rewriting the class. For the same reason, the business logic cannot
be unit tested without writing a real file, capturing console output, and depending on the current time.

## 6. Notification and presentation are mixed with business logic

"Sending" a confirmation is just another `println` among the receipt lines, so notification is not a distinct
concept in the design. Presentation (how the confirmation looks) is mixed with the calculation that produces it. As
the university expands the system, for example to email confirmations or show reservations in a web page, there is
no separate presentation or notification object to extend.

## Summary

`ReservationProcessor` concentrates pricing, discounting, presentation, persistence, notification, and timing in
one method of one class, with exposed data and string type codes. As a result it has low cohesion, high coupling,
weak encapsulation, and no extension points. These are exactly the qualities that make the planned expansion
expensive and risky.
