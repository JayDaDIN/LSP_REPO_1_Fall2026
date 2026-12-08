# Question 3, Part C: Justification of Proposed Design

The proposed design in `design.md` addresses each deficiency identified in `evaluation.md`, while keeping the
original behavior: the same rates, discounts, confirmation text, file format, notification message, and order of
steps.

**1. Many responsibilities become focused classes (deficiency 1).** The six jobs in `processReservation()` each have
one owner:

| Job | Owner in the new design |
| --- | --- |
| Pricing | `ReservationPricingPolicy` |
| Display | `ReservationConfirmationView` |
| Storage | `FileReservationRepository` |
| Notification | `EmailConfirmationNotifier` |
| Timestamp | the `Clock` used by `ReservationService` |

`ReservationService` only coordinates the steps. Each class now has one reason to change. For example, changing the
receipt layout touches only `ReservationConfirmationView`, and moving to a database touches only the repository.
Pricing can also be reused on its own, for example to show a price quote before booking.

**2. Public fields are replaced by encapsulated objects (deficiency 2).** `Requester`, `Facility`, and `Reservation`
keep their data private, receive it through constructors, and validate it there. `Reservation` rejects a
non-positive number of hours. An object can no longer exist half-configured, and outside code can no longer change
its state directly.

**3. The missing domain abstractions are added (deficiency 3).** The design now has real `Requester`, `Facility`,
and `Reservation` classes instead of six loose fields in a "Processor." A `Reservation` keeps its own total and
processing time, so the outcome of processing is an object the rest of the application can use. It is no longer a
local variable that disappears after printing.

**4. Type codes are replaced by type objects that carry their own rules (deficiency 4).** `FacilityType` knows its
hourly rate, and `RequesterType` knows its discount multiplier. `ReservationPricingPolicy` multiplies the values the
objects report instead of branching on strings. This removes the `if / else if` chains and follows Riel's heuristic
against explicit case analysis on type. Adding a facility like "LAB" or a requester category like "ALUMNI" means
adding one enumeration constant with its rate or multiplier. The pricing code and the service do not change, so the
design is closed for modification and open for extension. Enumerations also make invalid codes such as `"Student"`
impossible at compile time instead of silently giving no discount.

**5. Dependencies point to abstractions (deficiency 5).** `ReservationService` depends on the
`ReservationRepository` and `ConfirmationNotifier` interfaces and receives them, along with a `Clock`, through its
constructor. This follows the Dependency Inversion Principle. The hard-coded `FileWriter` and `"reservations.txt"`
are isolated in `FileReservationRepository`, which can be replaced by a database-backed repository without touching
the service. Tests can supply an in-memory repository, a recording notifier, and a fixed clock. The workflow can
then be tested without real files, console output, or a changing current time.

**6. Notification and presentation are first-class concepts (deficiency 6).** `ConfirmationNotifier` makes
notification a distinct concept with its own interface, so adding an SMS or real email channel means adding one
implementing class. Display is separated into `ReservationConfirmationView`, so a future web or mobile interface can
show the same `Reservation` without changing pricing, storage, or notification.

**Overall.** The original class had low cohesion, high coupling, exposed data, and no extension points. The proposed
design has small cohesive classes, encapsulated state, polymorphic type objects instead of string conditionals, and
interfaces at the points the university expects to grow: pricing, storage, notification, and presentation. Each
future change is limited to one class, which is exactly what the planned expansion requires.
