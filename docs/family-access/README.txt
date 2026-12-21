FAMILY ACCESS — IMPLEMENTATION AND TEAM HANDOFF

Scope
Implemented Administration, User and File Service changes from family_access.pdf.
Appointment, Medical and Gateway code was deliberately left unchanged, as requested.
The complete product flow needs the teammate integrations below before release.
No commits or pushes were made.

SIMPLE FLOW
1. The parent logs in with their existing PATIENT account.
2. Upload a FAMILY_PROOF document to File Service. Keep its returned id.
3. Submit ADD_CHILD to Administration. It checks that the proof is active and belongs
   to the caller, then saves a PENDING request with the parent's User Service ID.
4. An ADMIN reads the request and proof, then requests matching child candidates.
   Candidates use the saved first name, last name and birth date; the admin cannot
   use this endpoint as an arbitrary patient search. Matching is exact, ignoring
   name case and surrounding whitespace. Ambiguous cases stay PENDING until reviewed.
5. The ADMIN chooses CREATE, LINK, or rejects with a reason.
6. Administration saves APPROVING in a committed transaction BEFORE calling User.
7. User applies the decision and records requestId -> childId in one transaction.
   CREATE makes a patient without a login/email and queues the existing medical-folder
   provisioning job. LINK reuses the existing child and folder. Normal registration
   still requires email. The provisioning worker retries unavailable Medical Service.
8. Administration changes APPROVING to APPROVED only after User confirms the child ID.
   On a timeout, retry the SAME request and decision. This does not create another child.
9. Parent lists linked children using GET /api/user/responsibles/me/patients.
10. Removal goes through REMOVE_LINK and admin approval. It deletes only the link,
    never the child, medical folder, or other parents' links.

CARE FLOW
- Appointment Service sends a versioned grant per appointment ID to User Service.
- A BOOKED appointment activates clinical care; PENDING/cancelled/expired/missed
  appointments must send grantsAccess=false.
- One cancellation does not remove access from another booked appointment.
- Duplicate and older versions are ignored. Use increasing versions per appointment.
- Medical Service marks a consultation established AFTER checking ACTIVE care.
- Established care survives appointment cancellation. Existing ACTIVE care is preserved
  as established by the migration. Friendship status is never changed by these updates.
- The old manual removal method also refuses to end care while a booking grant or
  established consultation exists, so it cannot bypass this rule.
- A grant's doctorId/patientId are immutable. To change that pair, revoke the old
  appointment and use a new appointment ID. Do not reuse an ID for another patient.

CODE MAP
Administration Service:
  family/FamilyController: routes and JWT-derived parent/admin identities.
  family/FamilyRequestService: submit, inspect, proof/candidates, coordinate approval.
  family/FamilyDecisionStore: short database transactions for decision state changes.
  family/FamilyRequest + Repository: submitted data, status, reviewer and decision time.
  client/FamilyBackendClient: authenticated User/File calls with bounded timeouts.
  config/SecurityConfig: PATIENT parent routes, ADMIN reviewer routes; CORS stays at Gateway.
User Service:
  controller/InternalFamilyController + service/FamilyApprovalService: approved links,
    candidates and durable duplicate-approval protection.
  service/ResponsiblePatientService: reuses the existing parent-child table and listing.
  service/UserService.createDependentPatient: child profile and folder provisioning task.
  controller/InternalCareController + service/AppointmentCareService: appointment grants
    and established consultations; the patient's row lock serializes care updates.
  models/FamilyApproval: a stored result so retries return the same child.
  models/AppointmentCareGrant: last version and access flag for each appointment.
  models/EstablishedConsultation: prevents reusing a consultation ID for another pair.
  security/FamilyServiceCaller: restricts each internal operation to its service account.
File Service:
  FileCategory.FAMILY_PROOF and InternalFileController.content: owner/category/status
    checks before streaming proof with its stored MIME type.
  FileReadAccessService: excludes FAMILY_PROOF from normal doctor-patient file access.
  Internal metadata used by Doctor Verification also refuses FAMILY_PROOF.

REQUEST CONTRACTS
POST /api/administration/family/me/requests (PATIENT JWT)
  ADD_CHILD: {"type":"ADD_CHILD","firstName":"Lina","lastName":"Amrani",
    "dateOfBirth":"2018-04-12","relationship":"MOTHER","proofFileId":"UUID"}
  REMOVE_LINK: {"type":"REMOVE_LINK","childId":"UUID","reason":"Transfer"}
  Returns 201 {"requestId":"UUID","status":"PENDING"}.
GET /api/administration/family/me/requests: only the caller's requests.
GET /api/administration/family/admin/requests?status=PENDING (ADMIN JWT).
GET /api/administration/family/admin/requests/{id}: request, currentLink and
  lastResponsibleReviewRequired. Request contains reviewer ID, decision time,
  rejection reason and approved childId when available.
GET /api/administration/family/admin/requests/{id}/proof: streamed attachment.
GET /api/administration/family/admin/requests/{id}/candidates: array of
  {childId,firstName,lastName,dateOfBirth}.
POST /api/administration/family/admin/requests/{id}/approve:
  {"action":"CREATE"} OR {"action":"LINK","childId":"UUID"} OR {"action":"REVOKE"}.
POST /api/administration/family/admin/requests/{id}/reject: {"reason":"Readable explanation"}.

Explicit last-responsible review (small extension to the PDF):
  {"action":"REVOKE","confirmLastResponsible":true}
The default is false. User Service checks this again while locking the child, so two
concurrent removals cannot silently remove the last parent. If another parent disappeared
while a decision was being applied, review the new details and retry REVOKE with true.
For a transfer, approve the incoming parent first.

Internal User routes (service-account JWT required):
GET /internal/patients/family-candidates?firstName=Lina&lastName=Amrani&dateOfBirth=2018-04-12
  Administration only.
PUT /internal/family/approvals/{requestId}
  Administration only; {action,parentId,childId,firstName,lastName,dateOfBirth,relationship,
  confirmLastResponsible}, keeping only fields appropriate for the action. Returns {childId}.
GET /internal/family/parents/{parentId}/children/{childId}/approved
  Administration, Appointment or Medical service; returns true/false.
GET /internal/family/parents/{parentId}/children/{childId}/review
  Administration only; {approved,anotherResponsibleRemains} for the admin review screen.
PUT /internal/care/appointments/{appointmentId} (Appointment service)
  {"doctorId":"UUID","patientId":"UUID","grantsAccess":true,"version":1} -> 204.
PUT /internal/care/consultations/{consultationId}/established (Medical service)
  {"doctorId":"UUID","patientId":"UUID"} -> 204.
GET /internal/files/{id}/content?ownerId={parentId} (Administration service)
  Active FAMILY_PROOF only. Does not accept an ordinary admin/user token.

The old POST/DELETE /api/user/responsibles/me/patients routes are denied.
An existing responsible role is still supported internally, but family approval requires
an existing patient parent. The child never needs a separate JWT or login.

CONFIGURATION
Ask the Keycloak owner to supply a confidential service-account client:
  administration_service (client authentication and service accounts enabled).
Appointment and Medical need their own service-account clients for their new calls.
Default accepted client IDs are administration_service, appointment_service, medical_service.
These must be backend-only clients, not frontend login clients. The checks require the
signed azp plus preferred_username=service-account-<clientId>. These are Keycloak tokens;
ordinary patient/doctor tokens cannot approve links or create care grants.

Add locally (never commit the secret):
  FAMILY_ADMIN_CLIENT_ID=administration_service
  FAMILY_ADMIN_CLIENT_SECRET=<from Keycloak owner>
  FAMILY_APPOINTMENT_CLIENT_ID=appointment_service
  FAMILY_MEDICAL_CLIENT_ID=medical_service
  FAMILY_ADMIN_PORT=18086
Optional FAMILY_DB_USER / FAMILY_DB_PASSWORD configure the new Administration database.
The Compose default database password is for local development; replace it for deployment.
Compose supplies internal User/File/Keycloak URLs. When running Administration on the Mac,
set FAMILY_USER_URL, FAMILY_FILE_URL, FAMILY_TOKEN_URL, USER_JWT_ISSUER and
USER_JWT_JWK_SET_URI as needed. Use SERVER_PORT=18086 to avoid Communication's Mac port.
Do not put a patient token into FAMILY_ADMIN_CLIENT_SECRET.

From the repository root, with Docker Desktop running:
  docker compose --profile family up --build -d administration-service user-service file-service
Start Keycloak and Medical Service using the team's usual setup as well.
Administration API on the Mac: http://localhost:18086
Inside Docker: http://administration-service:8085
The family profile is opt-in and does not change the existing Communication port.

DATABASE CHANGES
User: existing Flyway chain gains V2__family_and_care.sql. It preserves active care,
allows null email for dependents, and creates approval/grant/consultation tables.
File: dedicated Flyway history upgrades files_category_check to accept FAMILY_PROOF.
Administration: V1 creates family_requests; Hibernate validates this schema.
Do not edit or delete old migrations/history on an existing database.

TEAMMATE HANDOFF — THEIR CODE WAS NOT CHANGED
Appointment Service:
- In AppointmentService.bookAppointment, derive caller from JWT. If booking for a child,
  call /internal/family/parents/{callerId}/children/{childId}/approved using Appointment's
  service token. Require true; store childId as patientId, never the parent's ID.
- In confirmAppointment, publish grantsAccess=true after BOOKED is committed.
- In cancel/reject/expiry/missed/reschedule-to-PENDING paths, publish false.
- Persist a monotonically increasing version and retry failed deliveries durably with
  the same appointment ID/version. A retried old event must not override newer state.
- Permission failures/dependency outages must not grant child access.
Medical Service:
- Keep the existing ACTIVE check in ConsultationAuthorizationService.
- Replace the old assignPatientToDoctor call in ConsultationService with the established
  consultation PUT, using the committed consultation ID and Medical's service token.
  Retry the event if User Service is unavailable.
- Add parent-facing child READ endpoints. Derive parentId from JWT; call the approved
  check for the requested child. Require true before calling existing folder query methods.
- Do not turn /folders/me into a client-supplied identity or grant parent writes to
  consultations, prescriptions, reports, treatments, allergies or vaccinations.
- Apply the same child authorization to document/attachment reads, and recheck access
  after a link is revoked. The User approval endpoint alone does not implement Medical's
  HTTP read routes. Those routes are still outstanding in your teammate's service.
Gateway:
- Route /api/administration/** to http://administration-service:8085.
- Preserve Authorization, allow the required frontend origin through existing CORS.
- Never expose /internal/family/**, /internal/care/** or internal proof routes publicly.

TESTING
Import Family-access.postman_collection.json. Fill collection variables with fresh tokens:
parentToken, adminToken (human ADMIN), administrationToken, appointmentToken, medicalToken
(service-account access tokens), and doctorId (doctor's User Service UUID).
Use fictional test data. In request 02 select a real local PDF/image file to upload.
The collection saves proofFileId, requestId, childId and removalRequestId automatically.
Run manually in order: inspect proof/candidates before approving. Do not run real family
approvals blindly through Collection Runner. Refresh expired tokens.
The care examples show cancellation, stale-update rejection and consultation permanence.
The last two requests intentionally remove the test link, while retaining the child/folder.
For LINK or REJECT, create a separate pending request and use the examples above.

Verification limits:
Automated tests cover real local database transactions and HTTP security in test fixtures.
Live Keycloak, SMS and teammate service calls are not implied by passing these tests.
Two pre-existing User Service SMS cooldown/quota tests are known failures; SMS behavior
was left unchanged according to your earlier instruction.

FINAL LOCAL CHECKS (2026-12-12)
- Administration: 5 tests, all passing.
- File Service: 90 tests, all passing, including the category migration and proof privacy.
- User Service: 197 tests, 195 passing; only the two existing SMS cooldown/quota tests fail.
  All new family approval, concurrency, service-authentication and care tests pass.
- docker compose --profile family config -q: passed.
- git diff --check: passed.
- No live cross-container run was completed; Docker was unavailable during implementation.
