# Request checklist

Base URL: `http://localhost:8080`

Replace `{profileId}`, `{listingId}`, and `{ownerId}` with IDs returned by earlier requests.

## Tutor profiles

### 1. Create profile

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

Expected: `201 Created`, generated `id`, lowercase subject tags.

### 2. List profiles, paginated

```http
GET /api/profiles?page=0&size=10
```

Expected: `200 OK`, page object with `content`, `page`, `size`, `totalElements`, `totalPages`, `first`, and `last`.

### 3. Get one profile

```http
GET /api/profiles/{profileId}
```

Expected: `200 OK`, the saved profile.

### 4. Search profiles by tag

```http
GET /api/profiles/search?tag=java&page=0&size=10
```

Expected: `200 OK`, paginated profiles with the complete tag `java`, matched case-insensitively.

### 5. Search with no matches

```http
GET /api/profiles/search?tag=python&page=0&size=10
```

Expected: `200 OK`, empty `content`, `totalElements` 0, `totalPages` 0, `first` and `last` both `true`.

### 6. Out-of-range page

```http
GET /api/profiles?page=9&size=2
```

Expected: `200 OK`, empty `content`, correct totals.

### 7. Replace profile

```http
PUT /api/profiles/{profileId}
Content-Type: application/json
```

```json
{
  "name": "Asha Rao",
  "email": "asha@example.test",
  "bio": "Updated bio",
  "subjectTags": ["java", "spring"]
}
```

Expected: `200 OK`, full profile replaced.

### 8. Patch profile

```http
PATCH /api/profiles/{profileId}
Content-Type: application/json
```

```json
{
  "bio": "Patched bio"
}
```

Expected: `200 OK`, only `bio` changes. `PATCH` with `{}` is a valid no-op, and `"subjectTags": []` clears tags.

### 9. Patch explicit null is rejected

```http
PATCH /api/profiles/{profileId}
Content-Type: application/json
```

```json
{
  "name": null
}
```

Expected: `400 Bad Request`, error body with `status`, `message`, `path`, and `errors.name`. Stored profile is unchanged.

### 10. Invalid profile

```http
POST /api/profiles
Content-Type: application/json
```

```json
{
  "name": "",
  "email": "not-an-email",
  "bio": "hi",
  "subjectTags": ["java"]
}
```

Expected: `400 Bad Request`, `errors` contains `name`, `email`, and `bio`.

### 11. Duplicate email

Create another profile with email `ASHA@example.test`.

Expected: `409 Conflict`, error body with `status` 409.

### 12. Missing profile and invalid parameters

```http
GET /api/profiles/999999
GET /api/profiles/0
GET /api/profiles?page=-1
GET /api/profiles?size=101
GET /api/profiles/search
```

Expected: `404` for the missing profile; `400` for invalid ID, paging, and missing `tag`.

## Tutoring listings

### 13. Create listing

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

Use a real profile ID as `ownerId`. Expected: `201 Created`, lowercase topic tags.

### 14. List, search, and list by owner, paginated

```http
GET /api/listings?page=0&size=10
GET /api/listings/search?tag=java&page=0&size=10
GET /api/listings/by-owner/{ownerId}?page=0&size=10
```

Expected: `200 OK`, page object for each route. Unknown owner ID returns `404`, not an empty page.

### 15. Get, replace, and patch listing

```http
GET /api/listings/{listingId}
PUT /api/listings/{listingId}
PATCH /api/listings/{listingId}
```

PUT requires `title`, `description`, `topicTags`, and `ownerId`. PATCH changes only supplied fields; `{}` is a no-op and `"topicTags": []` clears tags.

### 16. Patch explicit null is rejected

```http
PATCH /api/listings/{listingId}
Content-Type: application/json
```

```json
{
  "title": null,
  "ownerId": null
}
```

Expected: `400 Bad Request`, `errors` contains `title` and `ownerId`. Stored listing is unchanged.

### 17. Invalid listing and unknown owner

```http
POST /api/listings
Content-Type: application/json
```

```json
{
  "title": "",
  "description": "hi",
  "topicTags": ["java"],
  "ownerId": 0
}
```

Expected: `400 Bad Request` with field errors. A valid-shaped request with a nonexistent `ownerId` returns `404`.

### 18. Malformed and framework errors

```http
POST /api/profiles
Content-Type: application/json

{ not json
```

Expected: `400 Bad Request`, message `Malformed request body`.

```http
DELETE /api/profiles
```

Expected: `405 Method Not Allowed` in the same error shape. Posting `text/plain` to `/api/profiles` returns `415 Unsupported Media Type`.