# Domain Model

> **Status:** Draft / Under Review
>
> This document defines the current domain model of the university clubs and events platform.
> The model may change during requirements analysis before implementation.
>
> Event and application business rules are documented separately in:
> `docs/business-rules/event-and-application-business-rules.md`

## 1. Entity Overview

The current domain model consists of the following entities:

* `User`
* `University`
* `Faculty`
* `Department`
* `Club`
* `ClubApplication`
* `ClubMember`
* `Event`
* `Application`
* `Attendance`
* `Follow`

---

## Domain Diagram

![Domain Model](./domain-diagram.png)

## 2. Domain Relationships

```mermaid
erDiagram
    UNIVERSITY ||--o{ FACULTY : contains
    FACULTY ||--o{ DEPARTMENT : contains
    DEPARTMENT ||--o{ USER : has

    UNIVERSITY ||--o{ CLUB : owns

    USER ||--o{ CLUB_MEMBER : joins
    CLUB ||--o{ CLUB_MEMBER : has

    USER ||--o{ FOLLOW : follows
    CLUB ||--o{ FOLLOW : followed_by

    USER ||--o{ CLUB : represents

    UNIVERSITY ||--o{ CLUB_APPLICATION : receives
    USER ||--o{ CLUB_APPLICATION : submits
    CLUB_APPLICATION |o--o| CLUB : opens

    CLUB ||--o{ EVENT : organizes
    USER ||--o{ EVENT : creates

    USER ||--o{ APPLICATION : submits
    EVENT ||--o{ APPLICATION : receives

    APPLICATION ||--o| ATTENDANCE : records

    UNIVERSITY {
        bigint id PK
        string name
        datetime createdAt
    }

    FACULTY {
        bigint id PK
        string name
        bigint university_id FK
        datetime createdAt
    }

    DEPARTMENT {
        bigint id PK
        string name
        bigint faculty_id FK
        datetime createdAt
    }

    USER {
        bigint id PK
        string name
        string surname
        string studentNumber
        string email
        string passwordHash
        enum systemRole
        bigint department_id FK
        datetime createdAt
    }

    CLUB {
        bigint id PK
        string name
        string description
        enum status
        bigint university_id FK
        bigint representative_id FK
        datetime createdAt
    }

    CLUB_APPLICATION {
        bigint id PK
        string name
        string description
        enum status
        bigint university_id FK
        bigint applicant_id FK
        bigint representative_id FK
        bigint club_id FK "nullable, unique"
        datetime createdAt
        datetime reviewedAt
    }

    CLUB_MEMBER {
        bigint id PK
        bigint user_id FK
        bigint club_id FK
        enum role
        datetime joinedAt
        datetime leftAt
    }

    EVENT {
        bigint id PK
        string name
        string description
        string image
        enum eventType
        datetime startAt
        datetime endAt
        string location
        string onlineLink
        datetime applicationStartAt
        datetime applicationEndAt
        enum applicationType
        integer capacity
        enum status
        bigint club_id FK
        bigint createdBy FK
        datetime createdAt
    }

    APPLICATION {
        bigint id PK
        bigint user_id FK
        bigint event_id FK
        enum status
        datetime appliedAt
    }

    FOLLOW {
        bigint id PK
        bigint user_id FK
        bigint club_id FK
        datetime createdAt
    }

    ATTENDANCE {
        bigint id PK
        bigint application_id FK
        enum status
        datetime createdAt
    }
```

---

## 3. Entities

### 3.1 User

Represents all users of the system, including system administrators.

```text
User
├── id
├── name
├── surname
├── studentNumber
├── email
├── passwordHash
├── systemRole
├── department
└── createdAt
```

`systemRole`:

* `USER`
* `ADMIN`

The user's university and faculty are derived through:

```text
User → Department → Faculty → University
```

`studentNumber` is expected to be unique within a university rather than globally.

Potential database constraint:

```text
UNIQUE (university_id, student_number)
```

The exact database implementation will be finalized during schema design.

---

### 3.2 University

Represents a university registered in the system.

```text
University
├── id
├── name
└── createdAt
```

Relationships:

```text
University 1 ─── N Faculty
University 1 ─── N Club
```

---

### 3.3 Faculty

Represents a faculty belonging to a university.

```text
Faculty
├── id
├── name
├── university
└── createdAt
```

Relationship:

```text
University 1 ─── N Faculty
```

---

### 3.4 Department

Represents a department belonging to a faculty.

```text
Department
├── id
├── name
├── faculty
└── createdAt
```

Relationship:

```text
Faculty 1 ─── N Department
```

---

### 3.5 Club

Represents a university club.

```text
Club
├── id
├── name
├── description
├── status
├── university
├── representative
└── createdAt
```

A club belongs to a university.

A club is never created directly. It is opened from an approved `ClubApplication` (see §3.5a). A global `ADMIN` approves the application; the club and its first president are created in the same transaction.

`status`:

* `APPROVED`
* `SUSPENDED`

Only `APPROVED` clubs are active on the platform. On approval, the applicant (the representative) receives the `PRESIDENT` role through a new `ClubMember` record.

When a club is `SUSPENDED`, its events are hidden from everyone except admins and the club's managers, and they stop accepting new applications. Existing records are kept (see Business rules §19).

The representative is stored as `representative` for audit purposes.

Relationship:

```text
University 1 ─── N Club
ClubApplication 0..1 ─── 1 Club
```

---

### 3.5a ClubApplication

Represents a user's request to open a club. It is kept separate from `Club` so that pending and rejected requests never appear as clubs.

```text
ClubApplication
├── id
├── university
├── applicant
├── representative
├── name
├── description
├── status
├── club            (nullable, set on approval)
├── createdAt
└── reviewedAt
```

`status`:

* `PENDING`: waiting for an admin decision. `club` is empty.
* `APPROVED`: a `Club` was opened and linked through `club`. The representative is its `PRESIDENT`.
* `REJECTED`: no club was opened. `club` stays empty.

`APPROVED` and `REJECTED` are final; a decided application cannot be decided again.

The representative defaults to the applicant. A representative must belong to the same university.

Detail: [features/club-applications.md](features/club-applications.md).

---

### 3.6 ClubMember

Represents a user's membership and role within a club.

```text
ClubMember
├── id
├── user
├── club
├── role
├── joinedAt
└── leftAt
```

`role`:

* `PRESIDENT`
* `VICE_PRESIDENT`
* `MANAGER`

A user may belong to multiple clubs and may have different roles in different clubs.

`joinedAt` represents the beginning of a membership/role period.

`leftAt` represents the end of that membership/role period.

```text
leftAt = NULL  → active membership/role period
leftAt != NULL → historical membership/role period
```

A `ClubMember` record therefore represents a **specific membership/role period**, rather than the complete lifetime relationship between a user and a club.

Historical membership and role periods are preserved rather than deleted.

### Kulüpten ayrılma

When a user leaves a club, the active `ClubMember` record is closed by setting:

```text
leftAt = currentTime
```

The historical record is retained.

### Yeniden katılma

If the user later rejoins the same club, the historical `ClubMember` record is not reused or overwritten.

A new `ClubMember` record is created.

```text
ClubMember #1
role = MANAGER
joinedAt = 2026-01-01
leftAt   = 2026-05-01

ClubMember #2
role = MANAGER
joinedAt = 2026-09-01
leftAt   = NULL
```

### Rol değişikliği

If a user's role within a club changes, the current `ClubMember` record is closed and a new record is created with the new role.

For example:

```text
ClubMember #1
role = MANAGER
joinedAt = 2026-01-01
leftAt   = 2026-06-01

ClubMember #2
role = PRESIDENT
joinedAt = 2026-06-01
leftAt   = NULL
```

This preserves role history.

Changing a role does not create a new `User` account.

### Aktif üyelik kuralı

A user may have multiple historical `ClubMember` records for the same club.

However, a user cannot have more than one active membership/role record for the same club.

```text
Same user + same club
        ↓
0..N historical records
        +
0..1 active record
```

Business/database rule:

> A user can have multiple historical membership records for the same club.

> A user cannot have more than one active membership record for the same club.

The database should enforce the second rule with a **partial unique constraint/index** on:

```text
(user_id, club_id)
WHERE leftAt IS NULL
```

This allows rejoining and role history while preventing multiple simultaneous active `ClubMember` records.

---

### 3.7 Event

Represents an event organized by a club.

```text
Event
├── id
├── name
├── description
├── image
├── eventType
├── startAt
├── endAt
├── location
├── onlineLink
├── applicationStartAt
├── applicationEndAt
├── applicationType
├── capacity
├── status
├── club
├── createdBy
└── createdAt
```

`eventType`:

* `PHYSICAL`
* `ONLINE`

`applicationType`:

* `PUBLIC`
* `APPROVAL_REQUIRED`

`status`:

* `PUBLISHED`
* `COMPLETED`
* `CANCELLED`

`capacity = NULL` means unlimited capacity.

`createdBy` stores the user who created the event for audit/history purposes.

An event belongs to a club.

Relationships:

```text
Club 1 ─── N Event
User 1 ─── N Event (createdBy)
```

Detailed event and application rules are defined in:

`docs/business-rules/event-and-application-business-rules.md`

---

### 3.8 Application

Represents a user's application to an event.

```text
Application
├── id
├── user
├── event
├── status
└── appliedAt
```

`status`:

* `PENDING`
* `ACCEPTED`
* `REJECTED`
* `WAITLISTED`
* `WITHDRAWN`

Relationships:

```text
User 1 ─── N Application
Event 1 ─── N Application
```

`appliedAt` is used for waitlist ordering.

`NOT_ATTENDED` is intentionally not an application status. Attendance is represented separately by `Attendance`.

A user may have only one active application for an event.

---

### 3.9 Attendance

Represents the participation result of an accepted application.

```text
Attendance
├── id
├── application
├── status
└── createdAt
```

Relationship:

```text
Application 1 ─── 0..1 Attendance
```

`status`:

* `NULL` — participation has not yet been determined
* `ATTENDED` — user attended
* `NOT_ATTENDED` — user did not attend

The expected participation flow is:

```text
Application.status = ACCEPTED
            │
            ▼
Event starts
            │
            ▼
Attendance created
status = NULL
            │
       ┌────┴────┐
       ▼         ▼
    QR scan    Time expires
       │         │
       ▼         ▼
   ATTENDED  NOT_ATTENDED
```

Attendance references `Application` rather than storing `user` and `event` separately.

Therefore:

```text
Attendance → Application → User
                         → Event
```

`application_id` should be unique so that each application can have at most one attendance record.

The exact duration after `endAt` during which attendance can still be recorded will be defined later.

### Manual correction

Authorized club managers (`PRESIDENT`, `VICE_PRESIDENT`, `MANAGER`) may correct attendance:

```text
NULL → ATTENDED           (QR was not scanned but the student attended)
ATTENDED ↔ NOT_ATTENDED
```

`NULL → NOT_ATTENDED` is performed by the system when the event ends.

---

### 3.10 Follow

Represents a student following a club.

```text
Follow
├── id
├── user
├── club
└── createdAt
```

Following a club does not mean official membership. No approval from the club is required.

A user may follow a club only once (`UNIQUE (user_id, club_id)`).

---

### 3.11 AuditLog

Append-only record of significant actions. It is kept even after the entity it refers to is deleted.

```text
AuditLog
├── id
├── actorId        (nullable)
├── action         (e.g. EVENT_DELETED)
├── entityType     (e.g. Event)
├── entityId
├── payload        (JSON snapshot of the entity at the time of the action)
└── createdAt
```

---

## 4. Important Domain Decisions

### User and university identity

Student numbers are expected to be unique within a university.

```text
University + studentNumber → UNIQUE
```

### Club membership history

Memberships are not deleted when a user leaves a club.

```text
leftAt = NULL  → active
leftAt != NULL → historical
```

### Club application and club

A club is not created by a user directly. A `ClubApplication` is created first, and a `Club` is opened only when a global `ADMIN` approves it.

```text
ClubApplication (PENDING) → APPROVED  + Club (APPROVED) + PRESIDENT ClubMember
ClubApplication (PENDING) → REJECTED  (no Club)
```

Pending and rejected applications are never stored in the `Club` table. `Club.status` is only `APPROVED` or `SUSPENDED`.

### Event creator

`Event.createdBy` is kept for audit/history purposes.

### Application and attendance

Application status and attendance status represent different concepts.

```text
Application.status
→ application process

Attendance.status
→ actual participation
```

Therefore `NOT_ATTENDED` is not an `Application.status`.

### Attendance and event relationship

`Attendance` does not directly reference `Event`.

```text
Attendance → Application → Event
```

A direct `eventId` may be considered in the future if reporting/query performance or a separate reporting model makes it necessary.

### ClubMember lifecycle

`ClubMember` represents a membership/role period. Historical records are retained.

```text
leftAt = NULL  → active membership/role period
leftAt != NULL → historical membership/role period
```

Rejoining a club creates a new `ClubMember` record.

Changing a user's role within a club closes the current record and creates a new record with the new role.

At most one active `ClubMember` record may exist for the same user and club.

The database should enforce this with a partial unique constraint/index on:

```text
(user_id, club_id)
WHERE leftAt IS NULL
```

This allows multiple historical records while ensuring that only one active membership/role record exists for a given user and club.


### Event completion

An event becomes `COMPLETED` automatically once `endAt` has passed. A scheduler runs every minute; there is no manual complete endpoint.

### Online link visibility

`onlineLink` is returned only to accepted students and to the club's managers. Everyone else receives `null`.

### Deleted events

A physically deleted event is snapshotted into `AuditLog` before the row is removed.

### Notifications

Notifications are outside the MVP and are planned for a later version.

---

## 5. Related Documentation

* Business rules:
  `docs/business-rules/event-and-application-business-rules.md`
* Use cases:
  `docs/use-cases/`
* Domain model:
  `docs/domain-model.md`

This document should be updated whenever a domain-level decision changes.
