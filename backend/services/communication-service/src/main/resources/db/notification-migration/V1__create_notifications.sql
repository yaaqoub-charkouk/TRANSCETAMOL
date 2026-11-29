CREATE TABLE notifications (
    notification_id UUID PRIMARY KEY,
    recipient_id UUID NOT NULL,
    producer_id VARCHAR(128) NOT NULL,
    event_id UUID NOT NULL,
    type VARCHAR(100) NOT NULL,
    title VARCHAR(255) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    read_at TIMESTAMP WITH TIME ZONE,
    target_type VARCHAR(32),
    target_id UUID,
    CONSTRAINT uq_notifications_producer_event_recipient UNIQUE (producer_id, event_id, recipient_id),
    CONSTRAINT ck_notifications_target CHECK (
        (target_type IS NULL AND target_id IS NULL) OR
        (target_type IS NOT NULL AND target_id IS NOT NULL AND target_type IN (
            'APPOINTMENT', 'APPOINTMENT_REQUEST', 'QUEUE_ENTRY',
            'PRESCRIPTION', 'MEDICAL_REPORT', 'VACCINATION'
        ))
    ),
    CONSTRAINT ck_notifications_text CHECK (
        LENGTH(TRIM(producer_id)) > 0 AND LENGTH(TRIM(type)) > 0 AND LENGTH(TRIM(title)) > 0
    )
);

CREATE INDEX idx_notifications_recipient_created_id
    ON notifications (recipient_id, created_at DESC, notification_id DESC);
CREATE INDEX idx_notifications_recipient_read
    ON notifications (recipient_id, read_at);
