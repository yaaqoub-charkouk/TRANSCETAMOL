-- Older publishers recorded terminal failures only on the outbox event.
WITH latest_access_event AS (
    SELECT DISTINCT ON (aggregate_id) aggregate_id, status, next_retry_at
    FROM outbox_events
    WHERE event_type = 'DOCTOR_ACCESS_CHANGE_REQUESTED'
    ORDER BY aggregate_id, created_at DESC, id DESC
)
UPDATE doctor_verifications d
SET access_sync_status = 'FAILED', version = d.version + 1
FROM latest_access_event e
WHERE d.doctor_user_id = e.aggregate_id
  AND d.access_sync_status = 'PENDING'
  AND e.status = 'FAILED'
  AND e.next_retry_at IS NULL;
