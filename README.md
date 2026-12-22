# Peer Tutoring Exchange - Lab 02

Spring Boot REST API with two persisted modules: **TutorProfile** and **TutoringOffer** (listing).
Base package `edu.sst.peertutoringexchange`, entry point `PeerTutoringExchangeApplication`.
Stack: Java 17, Spring Boot, Spring Data JPA, PostgreSQL.

## Setup
1. Create the database (once):
   ```sql
   CREATE DATABASE peertutoring OWNER devconnect_c;
   ```
   Defaults: URL `jdbc:postgresql://localhost:5432/peertutoring`, user `devconnect_c`.
   Override with env vars `DB_URL` and `DB_USERNAME`.
2. Set the password as an environment variable (it is NOT stored in the repo):
   ```powershell
   $env:DB_PASSWORD = "your_password"
   ```
3. Run (same terminal):
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
   Tables are created automatically (`ddl-auto=update`). The app listens on http://localhost:8080.

## Endpoints

### Profiles - `/api/profiles` (`TutorProfileController`)
| HTTP | Path | Method | Success | Errors |
|---|---|---|---|---|
| POST | `/api/profiles` | create | 201 | 400, 409 duplicate email |
| GET | `/api/profiles` | findAll | 200 (`[]` if none) | |
| GET | `/api/profiles/{id}` | findById | 200 | 404 |
| PUT | `/api/profiles/{id}` | replace | 200 | 400, 404, 409 |
| PATCH | `/api/profiles/{id}` | patch | 200 | 400, 404, 409 |
| GET | `/api/profiles/search?tag=java` | searchByTag | 200 (`[]` if none) | 400 missing tag |

### Listings - `/api/listings` (`TutoringOfferController`)
| HTTP | Path | Method | Success | Errors |
|---|---|---|---|---|
| POST | `/api/listings` | create | 201 | 400, 404 unknown owner |
| GET | `/api/listings` | findAll | 200 (`[]` if none) | |
| GET | `/api/listings/{id}` | findById | 200 | 404 |
| PUT | `/api/listings/{id}` | replace | 200 | 400, 404 |
| PATCH | `/api/listings/{id}` | patch | 200 | 400, 404 |
| GET | `/api/listings/search?tag=collections` | searchByTag | 200 (`[]` if none) | 400 missing tag |
| GET | `/api/listings/by-owner/{ownerId}` | findByOwnerId | 200 (`[]` if owner has none) | 404 unknown owner |

## Examples
```http
POST /api/profiles
{ "name": "Asha Rao", "email": "asha@example.test", "bio": "Teaches Java to beginners", "tags": ["java"] }
-> 201 { "id": 1, "name": "Asha Rao", "email": "asha@example.test", "bio": "Teaches Java to beginners", "tags": ["java"] }

POST /api/listings
{ "title": "Java collections practice", "description": "Beginner exercises on lists and maps", "tags": ["collections"], "ownerId": 1 }
-> 201 { "id": 1, "title": "Java collections practice", "description": "Beginner exercises on lists and maps", "tags": ["collections"], "ownerId": 1 }

GET /api/profiles/search?tag=JAVA   -> 200 [ Asha ]
GET /api/listings/by-owner/1        -> 200 [ the listing ]
```

## Data model
- `TutorProfile`: `id` (generated), `name`, `email` (unique), `bio`, `tags` (element collection, table `tutor_profile_tags`).
- `TutoringOffer`: `id` (generated), `title`, `description` (topic + learner level), `tags` (table `tutoring_offer_tags`),
  `owner` (`@ManyToOne` to `TutorProfile`, column `owner_id`, required).

## DTO decisions
- DTOs are Java records in `dto`: `<Entity>CreateRequest`, `ReplaceRequest`, `PatchRequest`, `Response`.
- Entities never leave the service layer; the service maps DTO <-> entity.
- The response exposes only business fields; the listing response exposes `ownerId` instead of a nested profile
  (no recursion).
- **POST**: required `name`, `email`, `bio` (profile); `title`, `description`, `ownerId` (listing). `tags` optional.
- **PUT**: full editable state. Required fields as in POST; missing `tags` clears the tags. For listings `ownerId` is
  optional: if sent the owner must exist, if omitted the current owner is kept.
- **PATCH**: every field optional. Omitted fields and explicit `null` are both treated as "no change" (a field cannot be
  cleared with PATCH). If `tags` is sent (even `[]`) the tag list is replaced. A blank string is rejected with 400.
- Generated IDs are never accepted from the client and are preserved on updates.
- Tags are trimmed, blanks removed and case-insensitive duplicates dropped; the first spelling is kept.

## Rules
- Contact email is unique, compared case-insensitively (`findByEmailIgnoreCase`). A profile may keep its own email on
  PUT/PATCH.
- Tag search matches a complete tag, ignoring case, and returns each record once (`DISTINCT`, JPQL with bound parameter).
- `findByOwnerId` checks the profile exists first (404), then returns its listings (`findByOwner_Id`).
- Errors: 400 invalid input (Bean Validation, malformed JSON, bad id, missing `tag`), 404 missing record or owner,
  409 duplicate email. 404/409 use small `@ResponseStatus` exceptions (no global handler, per the brief).

## Verification (requests are in `requests.http`)
- [✓] Create, list, retrieve, replace, patch and search for both modules
- [✓] GET responses contain only DTO fields
- [✓] Data survives an application restart
- [✓] PUT replaces the full editable state
- [✓] PATCH of one field keeps the other fields; explicit `null` leaves the field unchanged
- [✓] Mixed-case tag search works; a search with no match returns `[]`
- [✓] Invalid input -> 400; missing record -> 404; duplicate email -> 409
- [✓] Listings for an existing owner -> 200; for an unknown owner -> 404

## Request checklist
All requests with expected status codes: [`requests.http`](requests.http) (VS Code REST Client; also pasteable into Postman).

## Out of scope for this lab
Authentication, pagination and a global error handler. Slots, booking requests, confirmations and history come in
later labs.