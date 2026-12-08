# Question 3, Part B: Proposed Design (CRC Cards)

The proposed design splits `ReservationProcessor` into domain objects (`Requester`, `Facility`, `Reservation`),
type objects that own their own pricing data (`FacilityType`, `RequesterType`), one pricing class, and separate
abstractions for storage, notification, and display. A coordinating `ReservationService` runs the workflow in the
same order as the original: calculate the total, print the confirmation, save the record, send the confirmation, and
report the processing time.

---

## Class: Requester

**Responsibilities:**
- Know the requester's name, email address, and requester type.
- Validate its own data, such as a non-blank name and email, when it is created.
- Keep its data private and expose it through getters.

**Collaborators:** `RequesterType`

---

## Class: RequesterType (enumeration: STUDENT, FACULTY, STAFF/GENERAL)

**Responsibilities:**
- Know the discount multiplier for its category: STUDENT pays 50% (0.50), FACULTY pays 75% (0.75), and every other
  category pays 100% (1.0), as in the original.
- Replace unchecked string codes with a fixed, type-safe set of values.

**Collaborators:** none

---

## Class: Facility

**Responsibilities:**
- Know the facility's name and facility type.
- Report its hourly rate by asking its `FacilityType`.

**Collaborators:** `FacilityType`

---

## Class: FacilityType (enumeration: CLASSROOM, CONFERENCE_ROOM, AUDITORIUM)

**Responsibilities:**
- Know the hourly rate for its kind of facility: CLASSROOM $50.00, CONFERENCE_ROOM $100.00, AUDITORIUM $250.00.
- Ensure only supported facility types can be used. An unsupported type cannot be created, which replaces the
  original "Unsupported facility type" exception.

**Collaborators:** none

---

## Class: Reservation

**Responsibilities:**
- Represent one requester's booking of one facility for a number of hours.
- Validate that the number of hours is positive.
- Know its requester, facility, hours, calculated total cost, and the date and time it was processed.
- Expose that information to the objects that display, store, or send it.

**Collaborators:** `Requester`, `Facility`

---

## Class: ReservationPricingPolicy

**Responsibilities:**
- Calculate the total cost of a reservation: the facility's hourly rate × hours × the requester type's discount
  multiplier.
- Keep all pricing rules in one replaceable place, so a future pricing scheme can be a different policy class.

**Collaborators:** `Facility`, `FacilityType`, `Requester`, `RequesterType`

---

## Class: ReservationRepository (interface)

**Responsibilities:**
- Define the operation for saving a reservation record without committing to a storage technology.

**Collaborators:** `Reservation`

---

## Class: FileReservationRepository (implements ReservationRepository)

**Responsibilities:**
- Append a reservation to `reservations.txt` in the original format: `name,facility,hours,total`.
- Handle file I/O and report storage failures to its caller.

**Collaborators:** `Reservation`, `ReservationRepository`

---

## Class: ConfirmationNotifier (interface)

**Responsibilities:**
- Define the operation for sending a reservation confirmation to the requester without committing to a delivery
  channel.

**Collaborators:** `Reservation`

---

## Class: EmailConfirmationNotifier (implements ConfirmationNotifier)

**Responsibilities:**
- Send (currently simulate) the confirmation to the requester's email address, producing
  `Sending confirmation to <email>`.

**Collaborators:** `Reservation`, `Requester`, `ConfirmationNotifier`

---

## Class: ReservationConfirmationView

**Responsibilities:**
- Display the confirmation: the heading "Reservation Confirmation", then requester, facility, hours, and total.
- Display the line "Reservation processed at <time>".
- Keep all output formatting in one place.

**Collaborators:** `Reservation`

---

## Class: ReservationService

**Responsibilities:**
- Coordinate processing of a reservation request without doing the detailed work itself:
  1. ask `ReservationPricingPolicy` for the total
  2. create the `Reservation` with the current time from its clock
  3. ask `ReservationConfirmationView` to show the confirmation
  4. ask `ReservationRepository` to save the reservation
  5. ask `ConfirmationNotifier` to send the confirmation
  6. ask the view to show the processing time
- Receive its collaborators through its constructor, so they can be replaced (for example, a database repository or
  a test double).

**Collaborators:** `Requester`, `Facility`, `Reservation`, `ReservationPricingPolicy`, `ReservationRepository`,
`ConfirmationNotifier`, `ReservationConfirmationView`, `java.time.Clock`
