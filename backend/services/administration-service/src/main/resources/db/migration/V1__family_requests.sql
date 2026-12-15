CREATE TABLE family_requests (
 id UUID PRIMARY KEY, parent_id UUID NOT NULL, parent_first_name VARCHAR(255), parent_last_name VARCHAR(255),
 type VARCHAR(32) NOT NULL, status VARCHAR(32) NOT NULL, first_name VARCHAR(100), last_name VARCHAR(100),
 date_of_birth DATE, relationship VARCHAR(32), proof_file_id UUID, child_id UUID, reason VARCHAR(2000),
 submitted_at TIMESTAMP WITH TIME ZONE NOT NULL, admin_id UUID, decided_at TIMESTAMP WITH TIME ZONE,
 confirm_last_responsible BOOLEAN NOT NULL DEFAULT FALSE, decision VARCHAR(32), rejection_reason VARCHAR(2000)
);
CREATE INDEX idx_family_parent ON family_requests(parent_id);
CREATE INDEX idx_family_status ON family_requests(status);
