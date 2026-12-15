-- Existing care must not be revoked when the first appointment update arrives.
ALTER TABLE doctor_patients ADD COLUMN IF NOT EXISTS care_established BOOLEAN NOT NULL DEFAULT FALSE;
UPDATE doctor_patients SET care_established = TRUE WHERE status = 'ACTIVE';
-- Normal registration still requires email; approved dependents have no login/email.
ALTER TABLE IF EXISTS users ALTER COLUMN email DROP NOT NULL;
CREATE TABLE family_approvals (request_id UUID PRIMARY KEY, child_id UUID NOT NULL, fingerprint VARCHAR(64) NOT NULL);
CREATE TABLE appointment_care_grant (appointment_id UUID PRIMARY KEY, doctor_id UUID NOT NULL,
    patient_id UUID NOT NULL, grants_access BOOLEAN NOT NULL, event_version BIGINT NOT NULL);
CREATE INDEX idx_care_grant_pair ON appointment_care_grant (doctor_id, patient_id, grants_access);
CREATE TABLE established_consultation (consultation_id UUID PRIMARY KEY, doctor_id UUID NOT NULL, patient_id UUID NOT NULL);
