# User Service: caller identity from JWT

Send `Authorization: Bearer <access_token>` for the `/me` routes below. Spring Security validates the token; `@AuthenticationPrincipal` converts its `sub` claim to the User Service UUID. Caller IDs must not be supplied in request bodies, query parameters or `X-User-Id` headers.

## Routes changed

Replace the owner ID segment in existing frontend/Postman URLs with `me`:

| Method | New path |
| --- | --- |
| GET, PUT | `/api/user/patients/me` |
| GET | `/api/user/patients/me/doctors` |
| GET | `/api/user/patients/me/responsibles` |
| GET, PUT | `/api/user/doctors/me` |
| GET | `/api/user/doctors/me/patients` |
| POST, DELETE | `/api/user/doctors/me/patients/{patientId}` |
| GET, POST | `/api/user/doctors/me/secretaries` |
| DELETE | `/api/user/doctors/me/secretaries/{secretaryId}` |
| GET, POST | `/api/user/responsibles/me/patients` |
| DELETE | `/api/user/responsibles/me/patients/{patientId}` |
| GET | `/api/user/secretaries/me/doctors` |

Existing request bodies and target-ID query parameters remain the same. For example, assigning a secretary still supplies `secretaryId`; assigning a patient to a responsible still supplies `patientId` and `relationship`. Old owner-ID routes have been removed, not retained as aliases.

The existing `/me/complete-profile`, `/users/me`, profile-picture and phone verification routes already use the JWT caller ID.

## Target IDs and internal calls

`GET /api/user/doctors/{id}/public` views another doctor's public profile, so its target ID remains. Doctor search/list, specialty IDs, user lookup/search and internal service routes retain their existing behavior. This change does not introduce role authorization or change the agreed internal-service trust boundary. In particular, it does not make all User Service endpoints authenticated.

Medical-folder synchronization still passes the saved user's ID to Medical Service from its background worker; that worker does not have a logged-in user's JWT.
