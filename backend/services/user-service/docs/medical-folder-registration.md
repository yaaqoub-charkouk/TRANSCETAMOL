# Medical folder creation after registration

## Blood type after patient profile completion

`UserService.completePatientProfile` saves the patient's blood type locally and queues synchronization in the same transaction. The existing worker creates the medical folder first if needed, then calls:

```http
PUT /internal/medical-folders/{userId}/blood-group
Content-Type: application/json

{"bloodType":"OPOSITIVE"}
```

The Medical Service DTO uses the same enum names as User Service. Null blood types are not sent. Completing the profile again queues the current blood type again; repeated PUT requests must safely set the same value.

Synchronization runs on the next worker poll (normally within 15 seconds, subject to backlog). Profile completion succeeds independently of Medical Service availability. Failed requests remain pending with backoff, and an already-created folder is reused on retry. `completed_at` now indicates that both folder creation and any queued blood-type update have succeeded. The nullable `blood_type` column is added by the existing Hibernate `ddl-auto: update` configuration.

The Medical Service owner must deploy the PUT endpoint and permit this internal call through its security configuration, as agreed for folder creation. User Service sends no JWT. The frontend continues to call the existing patient profile completion endpoint and does not need a second request. This change covers profile completion, not subsequent calls to the separate patient profile update endpoint.

Every newly created user receives a medical-folder task, regardless of role. The user UUID is passed as Medical Service's `patientId`. This does not grant the user a PATIENT role or change access permissions.

1. Registration calls User Service's existing `POST /internal/users`.
2. `UserService.createUserProfile` saves the user, role profile and `medical_folder_provisioning` row in one transaction. Rollback removes all three.
3. `MedicalFolderProvisioner` checks committed pending tasks every 15 seconds, up to ten per poll.
4. `MedicalFolderClient` directly calls `POST /internal/medical-folders/{userId}`.
5. A response with matching patient ID and a folder ID completes the task. Errors retain the task and retry with a delay growing from 15 seconds to five minutes.

Registration does not wait for Medical Service. The folder may appear shortly afterward. Tasks survive restart. The existing Medical endpoint returns the existing folder for repeated calls; a lost response is therefore recoverable. Completed tasks are retained for inspection. Existing users are not automatically backfilled.

## Configuration

User Service needs no client ID, secret, or JWT for this call. Compose supplies the Medical Service URL. When running on the Mac, the default is `http://localhost:8086`; override `USER_MEDICAL_SERVICE_URL` if needed.

**Medical Service prerequisite:** the local checkout currently uses `.anyRequest().authenticated()`. Its owner must allow unauthenticated `POST /internal/medical-folders/{patientId}` before this integration works without JWT. A controller method without an authentication parameter does not bypass Spring Security. Medical Service was not modified here. Until that endpoint is allowed, requests receive 401 and saved tasks remain pending for retry.

The Medical Service owner can place this exact method/path rule before `anyRequest().authenticated()`:

```java
.requestMatchers(org.springframework.http.HttpMethod.POST, "/internal/medical-folders/*").permitAll()
```

Keep this creation endpoint on the trusted internal network; callers are not authenticated. `USER_MEDICAL_FOLDER_PROVISIONING_ENABLED=false` pauses processing while retaining pending tasks.

Rebuild User Service after configuration:

```bash
docker compose up -d --build user-service
```

Register a new account through the frontend. Its User Service UUID should appear in Medical Service's `medical_folder.patient_id` (use the actual mapped table name in your database) and the task's `completed_at` should be set. For diagnostics, inspect `medical_folder_provisioning` in User Service's database: `user_id`, `attempts`, `next_attempt_at`, `completed_at`, `medical_folder_id`. Logs contain the user ID and exception class, never the token or secret.

If Medical Service is stopped, registration still succeeds. Restart Medical Service and wait for the pending task's retry time. There should be one folder for that user. Setting provisioning-enabled to false pauses the worker; new registrations still save tasks so they can be processed when it is enabled again.
