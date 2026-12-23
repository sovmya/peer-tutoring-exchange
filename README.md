# Peer Tutoring Exchange - Lab 03

Extends Lab 02 (TutorProfile + TutoringOffer modules, all routes and method names unchanged) with Bean Validation,
database pagination, custom exceptions and centralized error handling.
Base package `edu.sst.peertutoringexchange`, entry point `PeerTutoringExchangeApplication`.
Stack: Java 17, Spring Boot, Spring Data JPA, PostgreSQL.

## Setup
1. Create the database (once): `CREATE DATABASE peertutoring OWNER devconnect_c;`
   (defaults: `jdbc:postgresql://localhost:5432/peertutoring`, user `devconnect_c`; override with env vars
   `DB_URL`, `DB_USERNAME`).
2. Set the password as an environment variable (never committed): `$env:DB_PASSWORD = "your_password"`
3. Run: `.\mvnw.cmd spring-boot:run` (http://localhost:8080). Tables are created by `ddl-auto=update`.

## Endpoints
| HTTP | Path | Java method | Validated input |
|---|---|---|---|
| POST | /api/profiles | create | body |
| GET | /api/profiles | findAll | page, size |
| GET | /api/profiles/{id} | findById | id > 0 |
| PUT | /api/profiles/{id} | replace | id > 0, body |
| PATCH | /api/profiles/{id} | patch | id > 0, body |
| GET | /api/profiles/search?tag= | searchByTag | tag, page, size |
| POST | /api/listings | create | body |
| GET | /api/listings | findAll | page, size |
| GET | /api/listings/{id} | findById | id > 0 |
| PUT | /api/listings/{id} | replace | id > 0, body |
| PATCH | /api/listings/{id} | patch | id > 0, body |
| GET | /api/listings/search?tag= | searchByTag | tag, page, size |
| GET | /api/listings/by-owner/{ownerId} | findByOwnerId | ownerId > 0, page, size |

Status codes: 201 create; 200 reads/updates; 400 invalid input; 404 missing record/owner; 409 duplicate email;
405/415 framework errors keep their status; 500 unexpected (safe message).

## Validation rules (Jakarta Bean Validation on DTOs, `@Valid` on bodies, `@Validated` + constraints on parameters)
| Data | Rule |
|---|---|
| profile `name`, listing `title` | required, nonblank, 2-100 characters after trimming |
| `email` | required, valid format, at most 254 characters |
| profile `bio`, listing `description` | required, nonblank, 5-1000 characters after trimming |
| `tags` | array required (may be `[]`), 0-10 items, each nonblank and 1-40 characters after trimming |
| listing `ownerId` | required on create and replace, positive integer |
| path ids, `ownerId` path variable | positive integer |
| `tag` (search) | required, nonblank, 1-40 characters after trimming |
| `page` | integer >= 0 (default 0) |
| `size` | integer 1-100 (default 10) |

"Trimmed" lengths use the custom constraint `@TrimmedSize`.
Create and Replace DTOs are records with the same rules. Validation runs before the service, so a 400 never changes data.

**PATCH:** supplied values follow the same rules; omitted fields stay unchanged; `"tags": []` clears the tags; an
empty object `{}` is a valid no-op; an **explicit `null`** for any field is rejected with 400 (omit the field instead).
The PATCH DTOs are classes whose setters record which fields arrived as `null`, because a record cannot tell
"omitted" from "null". The service rejects those with `InvalidRequestException` before touching any data.

## Pagination
All collection routes take `page` and `size` and return:
```json
{
  "content": [ { "...": "existing response DTOs" } ],
  "page": 0,
  "size": 2,
  "totalElements": 4,
  "totalPages": 2,
  "first": true,
  "last": false
}
```
- Done in the database: `findAll(Pageable)`, `findDistinctByTag(tag, Pageable)` (JPQL with `DISTINCT` and an explicit
  count query), `findByOwner_Id(ownerId, Pageable)`. Filtering happens before pagination; sorting is always by `id`
  ascending.
- No matches: `content: []`, `totalElements: 0`, `totalPages: 0`, `first: true`, `last: true`.
- Out-of-range page: 200 with empty `content`, correct totals, `last: true`.
- `by-owner` on an unknown owner is a 404, not an empty page.

## Errors
Every error has the same JSON shape (`GlobalExceptionHandler`, `@RestControllerAdvice`):
```json
{ "status": 400, "message": "Validation failed", "path": "/api/profiles", "errors": { "name": "Name is required" } }
```
`errors` is `{}` for non-field errors.

| Exception | HTTP |
|---|---|
| TutorProfileNotFoundException (profile or owner id) | 404 |
| TutoringOfferNotFoundException | 404 |
| DuplicateTutorProfileEmailException | 409 |
| InvalidRequestException | 400 |
| MethodArgumentNotValidException (body validation) | 400 |
| ConstraintViolationException (path/query validation) | 400 |
| unreadable body, wrong parameter type, missing parameter | 400 |
| HttpRequestMethodNotSupportedException | 405 |
| HttpMediaTypeNotSupportedException | 415 |
| anything else (`catchAll`) | 500, message "Internal server error", cause logged server-side |

Duplicate email: checked case-insensitively (`findByEmailIgnoreCase`) and enforced by a database UNIQUE constraint; a
constraint violation (e.g. two simultaneous requests) is translated to `DuplicateTutorProfileEmailException` (409).
All writes run in one transaction, so a failed request leaves stored data unchanged.

## Verification (requests in `requests.http`, VS Code REST Client; can be pasted into Postman)
- [ ] Valid Lab 02 requests still work (section A, C)
- [ ] Invalid POST / PUT / PATCH -> 400, data unchanged (section D)
- [ ] Invalid ids and paging parameters -> 400 (section E)
- [ ] All five paginated routes, including empty and out-of-range results (section B)
- [ ] Mixed-case tag search with `java` (B6-B8, B13)
- [ ] Missing resources -> 404; unknown owner -> 404 (section F, B18)
- [ ] Duplicate email -> 409 and data unchanged (section G)
- [ ] Malformed JSON, wrong types, missing parameters -> 400; 405 and 415 keep their status (D19, D7, E, H)
- [ ] `catchAll` returns the safe 500 for a simulated unexpected exception (I1)
- [ ] Data survives a restart

## Out of scope
Authentication, slots, booking requests and session history (later labs).