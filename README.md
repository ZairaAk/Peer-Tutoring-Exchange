# Peer Tutoring Exchange

Lab 2 Spring Boot project for a persisted directory of tutor profiles and tutoring offers/listings.

This Lab 2 version includes tutor profiles, tutoring listings, tag search, listings by owner, validation, and PostgreSQL persistence. It does not include authentication, bookable slots, booking requests, pagination, or a global error handler.

## Prerequisites

- Java 21
- PostgreSQL
- pgAdmin, optional but useful for creating databases

## Database setup

Create two PostgreSQL databases with owner `postgres`:

- `peer_tutoring` for running the app
- `peer_tutoring_test` for running tests

The app reads the PostgreSQL password from the `DB_PASSWORD` environment variable. Do not put the real password in project files.

In PowerShell, set it for the current terminal session:

```powershell
$env:DB_PASSWORD="your-postgres-password"
```

Flyway creates the tables automatically when the app or tests start.

## Run tests

From the project root:

```powershell
.\mvnw.cmd clean test
```

## Run the app

From the project root:

```powershell
.\mvnw.cmd spring-boot:run
```

Base URL:

```text
http://localhost:8080
```

## Endpoints

### Tutor profiles

| Method | Endpoint | Purpose |
| --- | --- | --- |
| POST | `/api/profiles` | Create a tutor profile |
| GET | `/api/profiles` | List tutor profiles |
| GET | `/api/profiles/{id}` | Get one tutor profile |
| PUT | `/api/profiles/{id}` | Replace a tutor profile |
| PATCH | `/api/profiles/{id}` | Partially update a tutor profile |
| GET | `/api/profiles/search?tag=JAVA` | Search profiles by complete tag, case-insensitively |

### Tutoring listings

| Method | Endpoint | Purpose |
| --- | --- | --- |
| POST | `/api/listings` | Create a tutoring listing |
| GET | `/api/listings` | List tutoring listings |
| GET | `/api/listings/{id}` | Get one tutoring listing |
| PUT | `/api/listings/{id}` | Replace a tutoring listing |
| PATCH | `/api/listings/{id}` | Partially update a tutoring listing |
| GET | `/api/listings/search?tag=COLLECTIONS` | Search listings by complete tag, case-insensitively |
| GET | `/api/listings/by-owner/{ownerId}` | List listings for one tutor profile |

## Sample walkthrough

Create a tutor profile:

```http
POST /api/profiles
Content-Type: application/json
```

```json
{
  "name": "Asha Rao",
  "email": "asha@example.test",
  "bio": "I teach Java to beginners",
  "subjectTags": ["Java", "programming"]
}
```

Create a listing under that profile. Replace `ownerId` with the profile ID returned above:

```http
POST /api/listings
Content-Type: application/json
```

```json
{
  "title": "Java collections practice",
  "description": "Beginner exercises on lists and maps",
  "topicTags": ["Collections", "java"],
  "ownerId": 1
}
```

Then check:

```http
GET /api/profiles/search?tag=JAVA
GET /api/listings/search?tag=COLLECTIONS
GET /api/listings/by-owner/1
```

More request examples are in `docs/request-checklist.md`.

## DTO decisions

- Controllers accept request DTOs and return response DTOs. JPA entities are not exposed directly.
- Each resource has separate create, replace, patch, and response DTOs.
- Create and replace requests require the full editable state.
- PATCH changes only supplied non-null fields. A missing field or an explicit `null` leaves the existing value unchanged.
- Emails and tags are trimmed and stored in lowercase.
- Tag search matches a complete tag case-insensitively and returns each matching record once.
- Empty list and search results return `[]`.
- Invalid input returns `400`.
- Missing profile, listing, or owner returns `404`.
- Duplicate contact email returns `409`.
- Successful creation returns `201`. Successful reads and updates return `200`.

## Verification results

- Automated controller tests pass with `.\mvnw.cmd clean test`.
- Tests cover create, list, get, replace, patch with explicit `null`, mixed-case tag search, empty search results, invalid input, missing records, duplicate email, unknown owner, and listings by owner.
- Manual check: created Asha Rao profile and Java collections listing against the normal `peer_tutoring` database.
- Manual restart check: after restarting the app, `GET /api/profiles/1` and `GET /api/listings/1` still returned the saved records, confirming PostgreSQL persistence.