-- ============================================================
-- TRANSCETAMOL -- Doctor Verification Service
-- V2: internal referential integrity + optimistic locking for documents
-- Adds foreign keys between tables owned by this service (no cross-DB FKs).
-- ============================================================

-- Optimistic locking column for concurrent document reviews.
ALTER TABLE verification_documents
    ADD COLUMN version BIGINT NOT NULL DEFAULT 0;

-- Internal foreign keys (cascading deletes intentionally avoided).
ALTER TABLE verification_applications
    ADD CONSTRAINT fk_verification_applications_case
    FOREIGN KEY (case_id) REFERENCES verification_cases (id);

ALTER TABLE verification_documents
    ADD CONSTRAINT fk_verification_documents_application
    FOREIGN KEY (application_id) REFERENCES verification_applications (id);

ALTER TABLE verification_reviews
    ADD CONSTRAINT fk_verification_reviews_application
    FOREIGN KEY (application_id) REFERENCES verification_applications (id);

ALTER TABLE verification_status_history
    ADD CONSTRAINT fk_status_history_doctor_verification
    FOREIGN KEY (doctor_verification_id) REFERENCES doctor_verifications (id);

ALTER TABLE verification_audit_events
    ADD CONSTRAINT fk_audit_events_case
    FOREIGN KEY (case_id) REFERENCES verification_cases (id);

ALTER TABLE verification_audit_events
    ADD CONSTRAINT fk_audit_events_application
    FOREIGN KEY (application_id) REFERENCES verification_applications (id);