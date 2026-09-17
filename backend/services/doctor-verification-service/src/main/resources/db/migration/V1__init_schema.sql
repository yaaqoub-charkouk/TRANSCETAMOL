-- ============================================================
-- TRANSCETAMOL — Doctor Verification Service
-- V1: initial schema
-- IDs are UUIDs, timestamps are TIMESTAMPTZ (Java Instant).
-- No foreign keys to other service databases (database-per-service).
-- ============================================================

CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- ------------------------------------------------------------
-- verification_cases : one logical attempt per doctor
-- ------------------------------------------------------------
CREATE TABLE verification_cases (
    id                      UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    doctor_user_id          UUID        NOT NULL,
    status                  VARCHAR(32) NOT NULL DEFAULT 'OPEN',
    current_revision_number INTEGER     NOT NULL DEFAULT 1,
    opened_at               TIMESTAMPTZ NOT NULL,
    closed_at               TIMESTAMPTZ NULL,
    version                 BIGINT      NOT NULL DEFAULT 0
);

CREATE INDEX idx_verification_cases_doctor ON verification_cases (doctor_user_id);
CREATE UNIQUE INDEX uq_verification_cases_open_per_doctor
    ON verification_cases (doctor_user_id)
    WHERE status = 'OPEN';

-- ------------------------------------------------------------
-- verification_applications : immutable revisions of a case
-- ------------------------------------------------------------
CREATE TABLE verification_applications (
    id                      UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    case_id                 UUID         NOT NULL,
    revision_number         INTEGER      NOT NULL,
    status                  VARCHAR(32)  NOT NULL DEFAULT 'DRAFT',
    doctor_profile_id       UUID         NOT NULL,
    professional_category   VARCHAR(32)  NOT NULL,
    specialty_id            UUID         NULL,
    licence_number          VARCHAR(100) NOT NULL,
    license_issuing_authority VARCHAR(255) NOT NULL,
    license_issuing_country VARCHAR(2)   NOT NULL,
    license_issued_on       DATE         NOT NULL,
    license_expires_on      DATE         NULL,
    applicant_note          VARCHAR(2000) NULL,
    assigned_reviewer_user_id UUID       NULL,
    submitted_at            TIMESTAMPTZ  NULL,
    reviewed_at             TIMESTAMPTZ  NULL,
    decided_at              TIMESTAMPTZ  NULL,
    version                 BIGINT       NOT NULL DEFAULT 0
);

ALTER TABLE verification_applications
    ADD CONSTRAINT uq_verification_applications_case_revision
    UNIQUE (case_id, revision_number);

CREATE INDEX idx_verification_applications_case ON verification_applications (case_id);
CREATE INDEX idx_verification_applications_status ON verification_applications (status);

-- ------------------------------------------------------------
-- verification_documents : immutable evidence references + snapshots
-- ------------------------------------------------------------
CREATE TABLE verification_documents (
    id                  UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    application_id      UUID         NOT NULL,
    file_id             UUID         NOT NULL,
    document_type       VARCHAR(32)  NOT NULL,
    document_number     VARCHAR(255) NULL,
    issuing_authority   VARCHAR(255) NULL,
    issuing_country     VARCHAR(2)   NULL,
    issued_on           DATE         NULL,
    expires_on          DATE         NULL,
    file_name           VARCHAR(255) NOT NULL,
    mime_type           VARCHAR(255) NOT NULL,
    file_size           BIGINT       NOT NULL,
    checksum            VARCHAR(64)  NOT NULL,
    review_status       VARCHAR(32)  NOT NULL DEFAULT 'PENDING',
    review_comment      VARCHAR(2000) NULL,
    reviewed_by_user_id UUID         NULL,
    reviewed_at         TIMESTAMPTZ  NULL,
    created_at          TIMESTAMPTZ  NOT NULL
);

ALTER TABLE verification_documents
    ADD CONSTRAINT uq_verification_documents_application_file
    UNIQUE (application_id, file_id);

CREATE INDEX idx_verification_documents_application ON verification_documents (application_id);

-- ------------------------------------------------------------
-- verification_reviews : terminal revision decision (one per application)
-- ------------------------------------------------------------
CREATE TABLE verification_reviews (
    id                  UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    application_id      UUID        NOT NULL,
    decision            VARCHAR(32) NOT NULL,
    reason              TEXT        NULL,
    reviewed_by_user_id UUID        NOT NULL,
    reviewed_at         TIMESTAMPTZ NOT NULL
);

ALTER TABLE verification_reviews
    ADD CONSTRAINT uq_verification_reviews_application UNIQUE (application_id);

-- ------------------------------------------------------------
-- doctor_verifications : current authoritative professional status
-- ------------------------------------------------------------
CREATE TABLE doctor_verifications (
    id                        UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    doctor_user_id            UUID         NOT NULL,
    status                    VARCHAR(32)  NOT NULL DEFAULT 'NOT_SUBMITTED',
    approved_application_id   UUID         NULL,
    normalized_license_number VARCHAR(255) NULL,
    doctor_access_desired     BOOLEAN      NOT NULL DEFAULT FALSE,
    access_sync_status        VARCHAR(32)  NOT NULL DEFAULT 'NOT_REQUIRED',
    reason                    VARCHAR(2000) NULL,
    current_status_since      TIMESTAMPTZ  NOT NULL,
    created_at                TIMESTAMPTZ  NOT NULL,
    updated_at                TIMESTAMPTZ  NOT NULL,
    version                   BIGINT       NOT NULL DEFAULT 0
);

ALTER TABLE doctor_verifications
    ADD CONSTRAINT uq_doctor_verifications_doctor UNIQUE (doctor_user_id);

CREATE INDEX idx_doctor_verifications_status ON doctor_verifications (status);

CREATE UNIQUE INDEX uq_doctor_verifications_license
    ON doctor_verifications (normalized_license_number)
    WHERE normalized_license_number IS NOT NULL
      AND status IN ('PENDING', 'VERIFIED', 'SUSPENDED', 'REVOKED');

-- ------------------------------------------------------------
-- verification_status_history : append-only professional status log
-- ------------------------------------------------------------
CREATE TABLE verification_status_history (
    id                       UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    doctor_verification_id   UUID         NOT NULL,
    previous_status          VARCHAR(32)  NULL,
    new_status               VARCHAR(32)  NOT NULL,
    actor_type               VARCHAR(32)  NOT NULL,
    actor_user_id            UUID         NULL,
    reason                   VARCHAR(2000) NULL,
    source_application_id    UUID         NULL,
    created_at               TIMESTAMPTZ  NOT NULL
);

CREATE INDEX idx_status_history_doctor ON verification_status_history (doctor_verification_id, created_at);

-- ------------------------------------------------------------
-- verification_audit_events : append-only workflow audit
-- ------------------------------------------------------------
CREATE TABLE verification_audit_events (
    id               UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    case_id          UUID         NULL,
    application_id   UUID         NULL,
    action           VARCHAR(64)  NOT NULL,
    actor_type       VARCHAR(32)  NOT NULL,
    actor_user_id    UUID         NULL,
    reason           VARCHAR(2000) NULL,
    metadata         TEXT         NULL,
    correlation_id   UUID         NULL,
    created_at       TIMESTAMPTZ  NOT NULL
);

CREATE INDEX idx_audit_events_case ON verification_audit_events (case_id, created_at);
CREATE INDEX idx_audit_events_application ON verification_audit_events (application_id, created_at);

-- ------------------------------------------------------------
-- outbox_events : reliable integration (outbox pattern)
-- ------------------------------------------------------------
CREATE TABLE outbox_events (
    id            UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    aggregate_id  UUID         NOT NULL,
    aggregate_type VARCHAR(64) NOT NULL,
    event_type    VARCHAR(64)  NOT NULL,
    payload       TEXT         NOT NULL,
    status        VARCHAR(32)  NOT NULL DEFAULT 'PENDING',
    attempts      INTEGER      NOT NULL DEFAULT 0,
    next_retry_at TIMESTAMPTZ  NULL,
    created_at    TIMESTAMPTZ  NOT NULL,
    published_at  TIMESTAMPTZ  NULL
);

CREATE INDEX idx_outbox_due ON outbox_events (status, next_retry_at, created_at);
CREATE INDEX idx_outbox_aggregate ON outbox_events (aggregate_id, event_type, created_at);