# Peer Tutoring Exchange

Lab 3 Spring Boot project for a persisted directory of tutor profiles and tutoring offers/listings. It extends the Lab 2 application in the same repository, keeping the same routes and method names, and adds request validation, database pagination, custom exceptions, and centralised error handling.

It does not include authentication, bookable slots, or booking requests.

## Database setup

Create two PostgreSQL databases with owner `postgres`:

- `peer_tutoring` for running the app
- `peer_tutoring_test` for running tests

The app reads the PostgreSQL password from the `DB_PASSWORD` environment variable. Do not put the real password in project files.

In PowerShell, set it for the current terminal session:

```powershell
$env:DB_PASSWORD = "your-postgres-password"
```

Flyway creates the tables automatically when the app or tests start. Tutor profile email is unique in the database.

## Run tests

From the project root, in the terminal where `DB_PASSWORD` is set:

```powershell
.\mvnw.cmd clean test
```

## Run the app

From the project root, in the terminal where `DB_PASSWORD` is set:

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
| GET | `/api/profiles?page=0&size=10` | List tutor profiles, paginated |
| GET | `/api/profiles/{id}` | Get one tutor profile |
| PUT | `/api/profiles/{id}` | Replace a tutor profile |
| PATCH | `/api/profiles/{id}` | Partially update a tutor profile |
| GET | `/api/profiles/search?tag=java&page=0&size=10` | Search profiles by complete tag, case-insensitively, paginated |

### Tutoring listings

| Method | Endpoint | Purpose |
| --- | --- | --- |
| POST | `/api/listings` | Create a tutoring listing |
| GET | `/api/listings?page=0&size=10` | List tutoring listings, paginated |
| GET | `/api/listings/{id}` | Get one tutoring listing |
| PUT | `/api/listings/{id}` | Replace a tutoring listing |
| PATCH | `/api/listings/{id}` | Partially update a tutoring listing |
| GET | `/api/listings/search?tag=java&page=0&size=10` | Search listings by complete tag, case-insensitively, paginated |
| GET | `/api/listings/by-owner/{ownerId}?page=0&size=10` | List listings for one tutor profile, paginated |

## Pagination

Every collection endpoint accepts:

- `page`: zero-based page index, default `0`, minimum `0`
- `size`: page size, default `10`, range `1` to `100`

Results are filtered first, sorted by generated `id` ascending, and paginated in the database. Collection responses use this shape:

```json
{
  "content": [],
  "page": 0,
  "size": 10,
  "totalElements": 0,
  "totalPages": 0,
  "first": true,
  "last": true
}
```

An out-of-range page returns `200` with empty `content` and correct totals. Single-record and write responses are unchanged from Lab 2.

## Validation rules

Create and replace requests require all editable fields. Values are trimmed before length checks.

| Field | Rule |
| --- | --- |
| Profile `name`, listing `title` | Required, nonblank, 2 to 100 characters |
| Profile `email` | Required, valid email format, at most 254 characters |
| Profile `bio`, listing `description` | Required, nonblank, 5 to 1000 characters |
| `subjectTags`, `topicTags` | Array required, 0 to 10 tags, each nonblank and 1 to 40 characters |
| Listing `ownerId` | Required for create/replace, positive integer |
| Path IDs and `ownerId` in routes | Positive integer |
| Search `tag` | Required, nonblank, 1 to 40 characters |

The listing long-text field from Lab 2 is `description`, so the 5 to 1000 character rule is applied to `description` and the Lab 2 field names are kept.

PATCH validates supplied fields, preserves omitted fields, allows `[]` to clear tags, and treats `{}` as a valid no-op. An explicit `null` for a required field is rejected with `400`.

Emails and tags are trimmed and stored in lowercase. Tag search matches a complete tag case-insensitively and returns each matching record once.

## Error responses

All errors use the same JSON shape. `errors` maps field or parameter names to messages and is `{}` for non-field errors:

```json
{
  "status": 400,
  "message": "Validation failed",
  "path": "/api/profiles",
  "errors": {
    "email": "must be a well-formed email address"
  }
}
```

- Invalid input, malformed JSON, wrong parameter types, and missing required parameters return `400`.
- Missing profile, listing, or owner returns `404`.
- Duplicate contact email returns `409`.
- Unsupported method returns `405` and unsupported media type returns `415`.
- Unexpected errors return `500` with message `Internal server error`; the cause is logged server-side and not leaked.
- Failed requests leave stored data unchanged.
- Successful creation returns `201`. Successful reads and updates return `200`.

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
GET /api/profiles/search?tag=java&page=0&size=10
GET /api/listings/search?tag=collections&page=0&size=10
GET /api/listings/by-owner/1?page=0&size=10
```

More request examples, including invalid and error cases, are in `docs/request-checklist.md`.

## DTO decisions

- Controllers accept request DTOs and return response DTOs. JPA entities are not exposed directly.
- Each resource has separate create, replace, patch, response, and page response DTOs.
- Create and replace requests require the full editable state.
- Patch requests remember which fields were supplied, so omitted fields are preserved while explicit `null` values are rejected.
- Collection endpoints return page response DTOs with `content`, `page`, `size`, `totalElements`, `totalPages`, `first`, and `last`.

## Verification results

- Automated tests pass with `.\mvnw.cmd clean test`.
- Tests cover valid Lab 2 requests, invalid create/replace/patch requests, explicit-null PATCH rejection with data unchanged, invalid IDs and paging parameters, all five paginated routes, empty and out-of-range results, missing resources, duplicate email, malformed requests, framework `405`/`415` responses, and a simulated unexpected exception returning a safe `500` response.