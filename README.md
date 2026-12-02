# Transcetamol module tracker

**Current focus:** Profile & Settings → friendship and presence → chat. Together these support the first two modules (4 points).

Update the progress column as work lands. Tick a module once the team can demonstrate all its requirements.

| Done | Module | Points | Progress / next check |
| --- | --- | ---: | --- |
| ☐ | Standard user management and authentication | 2 | **In progress** · [Module checklist](#standard-user-management-checklist) |
| ☐ | User interaction | 2 | Chat backend and public doctor profile API exist. Connect the screens and demonstrate chat and adding, listing and removing friends. |
| ☐ | Advanced permissions | 2 | Patient and doctor views exist. Secure role changes and demonstrate admin user management and denied actions. |
| ☐ | Frontend and backend frameworks | 2 | React + Spring Boot. Verify a real browser-to-API flow. |
| ☐ | Real-time features | 2 | Chat WebSocket backend exists. Check live delivery and reconnection with two sessions. |
| ☐ | LLM system interface | 2 | Ask AI handoff ready. Verify a streamed answer and its sources in the UI. |
| ☐ | Medical folder (custom module) | 2 | Folder and consultation views exist. Verify authorized access and document the custom-module justification. |
| ☐ | Advanced analytics dashboard | 2 | Awaiting module review. |
| ☐ | File upload and management | 1 | File Service exists. Review upload, retrieval and management against the subject. |
| ☐ | Notifications | 1 | Awaiting module review. |
| ☐ | Multiple languages | 1 | Check a full workflow in Arabic, French and English. |
| ☐ | Right-to-left support | 1 | Check the Arabic layout and reading order. |
| ☐ | GDPR compliance | 1 | Awaiting module review. |
| ☐ | Data export and import | 1 | Awaiting module review. |

**Points marked done:** 0 · **Required:** 14 · **Planned:** 22

## Standard User Management checklist

**Implemented** (confirmed in code; live demo pending)

- [x] Patient and doctor profile pages load basic account details. The personal information form uses the supported `GET` and `PUT /api/user/users/me` endpoints.
- [x] The avatar component displays initials or a user icon when there is no picture. The picker supports preview and file upload.

**Adnane · Frontend**

- [ ] Load and save role details via `/api/user/patients/me` or `/api/user/doctors/me`. After the empty successful PUT, refetch and reset the form. Show Retry if loading fails.
- [ ] Link the uploaded avatar with `PUT /api/user/users/me/profile-picture?profilePictureId={id}`. Refresh the profile after success.
- [ ] Allow city-only and avatar-only edits independently of phone verification. Show save success only after the request succeeds.
- [ ] Connect the friends list, request actions and online/offline indicators to Tahalla’s APIs.

**Tahalla · Backend**

- [ ] Implement patient requests, doctor acceptance or decline, cancellation/removal, and lists for pending requests and accepted friends. Preserve clinical permissions when friendship changes.
- [ ] Expose online/offline status to accepted friends using authenticated WebSocket sessions. A user stays online while at least one valid session is connected.

**Completion demo · Adnane and Tahalla**

- [ ] With mock authentication disabled, sign in as a patient and a doctor. Check the default avatar, edit profile details, upload a picture and reload to verify persistence.
- [ ] Request and accept friendship across the two accounts. Verify the friends list and observe online → offline after the friend's last session disconnects.
