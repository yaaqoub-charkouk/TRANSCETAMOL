package com.transcetamol.doctorverificationservice.service;

import com.transcetamol.doctorverificationservice.client.UserServiceClient;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.UUID;

@Service
public class AdminActivityService {
    private final JdbcTemplate jdbc;
    private final UserServiceClient users;

    public AdminActivityService(JdbcTemplate jdbc, UserServiceClient users) {
        this.jdbc = jdbc;
        this.users = users;
    }

    public record Activity(UUID id, Instant at, String reviewer, String subject, String action,
                           String reason, UUID applicationId, UUID doctorUserId, String fileName, UUID reviewerId) {}
    public record ActivityPage(List<Activity> content, boolean last) {}
    private record Entry(UUID id, Instant at, UUID reviewerId, UUID doctorId, UUID applicationId,
                         String action, String reason, String fileName) {}

    // Each decision is also audited. Read it from its original record only once.
    private static final String HISTORY = """
            SELECT * FROM (
                SELECT r.id, r.reviewed_at AS occurred, r.reviewed_by_user_id AS reviewer_id,
                       c.doctor_user_id, r.application_id, r.decision AS action, r.reason, NULL AS file_name
                FROM verification_reviews r
                JOIN verification_applications a ON a.id = r.application_id
                JOIN verification_cases c ON c.id = a.case_id
                UNION ALL
                SELECT h.id, h.created_at, h.actor_user_id, v.doctor_user_id, NULL,
                       CASE WHEN h.new_status = 'VERIFIED' THEN 'REINSTATED' ELSE h.new_status END,
                       h.reason, NULL
                FROM verification_status_history h
                JOIN doctor_verifications v ON v.id = h.doctor_verification_id
                WHERE h.actor_type = 'ADMIN' AND (h.new_status IN ('SUSPENDED', 'REVOKED')
                       OR (h.previous_status = 'SUSPENDED' AND h.new_status = 'VERIFIED'))
                UNION ALL
                SELECT e.id, e.created_at, e.actor_user_id, c.doctor_user_id, e.application_id,
                       CASE WHEN e.action = 'DOCUMENT_REVIEWED'
                            THEN 'DOCUMENT_' || COALESCE(substring(e.metadata from 'verdict=([A-Z]+)'), 'REVIEWED')
                            ELSE e.action END, e.reason, d.file_name
                FROM verification_audit_events e
                JOIN verification_applications a ON a.id = e.application_id
                JOIN verification_cases c ON c.id = a.case_id
                LEFT JOIN verification_documents d ON d.application_id = e.application_id
                     AND d.id::text = substring(e.metadata from 'documentId=([a-f0-9-]+)')
                WHERE e.actor_type = 'ADMIN' AND e.action IN
                    ('REVIEW_STARTED', 'REVIEW_RELEASED', 'REVIEW_FORCE_RELEASED', 'DOCUMENT_REVIEWED')
            ) history ORDER BY occurred DESC, id DESC LIMIT 21 OFFSET ?
            """;

    public ActivityPage activity(int page) {
        var rows = jdbc.query(HISTORY, (rs, index) -> new Entry(
                rs.getObject("id", UUID.class), rs.getTimestamp("occurred").toInstant(),
                rs.getObject("reviewer_id", UUID.class), rs.getObject("doctor_user_id", UUID.class),
                rs.getObject("application_id", UUID.class), rs.getString("action"),
                rs.getString("reason"), rs.getString("file_name")), Math.max(0, page) * 20L);
        var ids = new HashSet<UUID>();
        rows.forEach(row -> {
            ids.add(row.doctorId());
            if (row.reviewerId() != null) ids.add(row.reviewerId());
        });
        var names = users.names(ids);
        var items = rows.stream().limit(20).map(row -> new Activity(row.id(), row.at(),
                names.get(row.reviewerId()), names.get(row.doctorId()), row.action(), row.reason(),
                row.applicationId(), row.doctorId(), row.fileName(), row.reviewerId())).toList();
        return new ActivityPage(items, rows.size() <= 20);
    }
}
