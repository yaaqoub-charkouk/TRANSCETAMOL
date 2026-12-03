-- Create only the relationship table on fresh installations; Hibernate manages legacy entities.
CREATE TABLE IF NOT EXISTS doctor_patients (
    doctor_id UUID NOT NULL,
    patient_id UUID NOT NULL,
    primary_doctor BOOLEAN NOT NULL DEFAULT FALSE,
    status VARCHAR(255),
    assigned_at TIMESTAMP,
    ended_at TIMESTAMP,
    PRIMARY KEY (doctor_id, patient_id)
);
ALTER TABLE doctor_patients ADD COLUMN IF NOT EXISTS friendship_status VARCHAR(32) NOT NULL DEFAULT 'NONE';
ALTER TABLE doctor_patients ALTER COLUMN status DROP NOT NULL;
ALTER TABLE doctor_patients ALTER COLUMN assigned_at DROP NOT NULL;
CREATE INDEX IF NOT EXISTS idx_dp_doctor_friendship ON doctor_patients (doctor_id, friendship_status);
CREATE INDEX IF NOT EXISTS idx_dp_patient_friendship ON doctor_patients (patient_id, friendship_status);
