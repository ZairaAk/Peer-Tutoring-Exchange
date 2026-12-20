# Peer Tutoring Exchange — Request Checklist

Base URL: `http://localhost:8080`

Replace `{profileId}` and `{listingId}` with the IDs returned by the create requests.

## Tutor profiles

### 1. Create tutor profile

`POST /api/profiles`

```json
{
  "name": "Asha Rao",
  "email": "asha@example.test",
  "bio": "I teach Java to beginners",
  "subjectTags": ["Java", "programming"]
}
```

Expected: `201 Created`, response contains generated `id`, name, email, bio, and lowercase subject tags.

### 2. List tutor profiles

`GET /api/profiles`

Expected: `200 OK`, array containing Asha Rao.

### 3. Get tutor profile by ID

`GET /api/profiles/{profileId}`

Expected: `200 OK`, Asha Rao profile DTO.

### 4. Search profiles by mixed-case tag

`GET /api/profiles/search?tag=JAVA`

Expected: `200 OK`, Asha Rao returned once.

### 5. Search profiles with no match

`GET /api/profiles/search?tag=python`

Expected: `200 OK`, empty array `[]`.

### 6. Replace tutor profile

`PUT /api/profiles/{profileId}`

```json
{
  "name": "Asha Rao",
  "email": "asha@example.test",
  "bio": "Updated bio",
  "subjectTags": ["java", "spring"]
}
```

Expected: `200 OK`, bio and tags fully replaced.

### 7. Patch tutor profile with explicit null

`PATCH /api/profiles/{profileId}`

```json
{
  "name": null,
  "bio": "Patched bio"
}
```

Expected: `200 OK`, name remains `Asha Rao`, bio becomes `Patched bio`.

### 8. Duplicate email

`POST /api/profiles`

```json
{
  "name": "Another Asha",
  "email": "ASHA@example.test",
  "bio": "Duplicate email",
  "subjectTags": ["java"]
}
```

Expected: `409 Conflict`.

### 9. Invalid profile

`POST /api/profiles`

```json
{
  "name": "",
  "email": "not-an-email",
  "bio": "Invalid",
  "subjectTags": ["java"]
}
```

Expected: `400 Bad Request`.

### 10. Missing profile

`GET /api/profiles/999999`

Expected: `404 Not Found`.

## Tutoring offers / listings

### 11. Create listing

`POST /api/listings`

```json
{
  "title": "Java collections practice",
  "description": "Beginner exercises on lists and maps",
  "topicTags": ["Collections", "java"],
  "ownerId": 1
}
```

Replace `ownerId` with Asha Rao's profile ID.

Expected: `201 Created`, response contains generated `id`, title, description, lowercase topic tags, and `ownerId`.

### 12. List listings

`GET /api/listings`

Expected: `200 OK`, array containing the Java collections listing.

### 13. Get listing by ID

`GET /api/listings/{listingId}`

Expected: `200 OK`, listing DTO.

### 14. Search listings by mixed-case tag

`GET /api/listings/search?tag=COLLECTIONS`

Expected: `200 OK`, Java collections listing returned once.

### 15. Search listings with no match

`GET /api/listings/search?tag=python`

Expected: `200 OK`, empty array `[]`.

### 16. List listings by owner

`GET /api/listings/by-owner/{profileId}`

Expected: `200 OK`, array containing Asha Rao's listing.

### 17. Replace listing

`PUT /api/listings/{listingId}`

```json
{
  "title": "Java streams practice",
  "description": "Beginner exercises on streams",
  "topicTags": ["streams", "java"],
  "ownerId": 1
}
```

Replace `ownerId` with Asha Rao's profile ID.

Expected: `200 OK`, title, description, and tags fully replaced.

### 18. Patch listing with explicit null

`PATCH /api/listings/{listingId}`

```json
{
  "title": null,
  "description": "Patched description"
}
```

Expected: `200 OK`, title remains `Java streams practice`, description becomes `Patched description`.

### 19. Create listing for unknown owner

`POST /api/listings`

```json
{
  "title": "Java collections practice",
  "description": "Beginner exercises on lists and maps",
  "topicTags": ["collections"],
  "ownerId": 999999
}
```

Expected: `404 Not Found`.

### 20. Listings for unknown owner

`GET /api/listings/by-owner/999999`

Expected: `404 Not Found`.

### 21. Invalid listing

`POST /api/listings`

```json
{
  "title": "",
  "description": "Invalid title",
  "topicTags": ["java"],
  "ownerId": 1
}
```

Replace `ownerId` with Asha Rao's profile ID.

Expected: `400 Bad Request`.

### 22. Missing listing

`GET /api/listings/999999`

Expected: `404 Not Found`.

## Persistence check

1. Create Asha Rao's profile and listing.
2. Stop the application.
3. Start the application again.
4. Run `GET /api/profiles/{profileId}`.
5. Run `GET /api/listings/{listingId}`.

Expected: both records are still returned after restart, proving they are stored in PostgreSQL.