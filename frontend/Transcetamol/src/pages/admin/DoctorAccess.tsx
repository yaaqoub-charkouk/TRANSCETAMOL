import AdminAvatar from "./AdminAvatar";
import { Link } from "react-router";
import DashboardCard from "../../components/cards/DashboardCard";
import { ApiError } from "../../services/api";
import { formatDate, formatLabel } from "../../utils/formatDisplay";
import { Badge, Decision, Fields, ReviewState } from "./ReviewControls";
import { useReview, verificationPath } from "./adminReviewApi";
import type { DoctorStatus } from "./ReviewTypes";

export default function DoctorAccess({ doctorId }: { doctorId: string }) {
  const path = `${verificationPath}/doctors/${doctorId}`;
  const query = useReview<DoctorStatus>(path);
  const doctor = query.data;
  if (query.error instanceof ApiError && query.error.status === 404) {
    return (
      <DashboardCard className="text-sm text-gray-500">
        No verification record for this doctor yet.
      </DashboardCard>
    );
  }
  if (!doctor || query.isError)
    return (
      <DashboardCard>
        <ReviewState query={query} />
      </DashboardCard>
    );

  return (
    <DashboardCard className="space-y-5">
      <header className="flex flex-wrap items-center justify-between gap-2">
        <h2 className="font-heading text-ink flex items-center gap-3 text-lg font-bold">
          <AdminAvatar userId={doctorId} name={doctor.doctorName} />
          Doctor access{doctor.doctorName ? ` - ${doctor.doctorName}` : ""}
        </h2>
        <Badge status={doctor.status} />
      </header>
      <Fields
        fields={{
          "Status since": formatDate(doctor.currentStatusSince),
          "Doctor features": doctor.canUseDoctorFeatures
            ? "Available"
            : "Unavailable",
          "Requested access": doctor.doctorAccessDesired
            ? "Enabled"
            : "Disabled",
          "Access update":
            doctor.accessSyncStatus === "SYNCED"
              ? "Applied"
              : doctor.accessSyncStatus === "NOT_REQUIRED"
                ? "No update needed"
                : doctor.accessSyncStatus === "FAILED"
                  ? "Failed"
                  : "Waiting for confirmation",
          Reason: doctor.reason,
        }}
      />
      {doctor.accessSyncStatus === "FAILED" && (
        <p role="alert" className="text-status-severe-text text-sm">
          The account may still have its previous permissions.
        </p>
      )}
      {doctor.approvedApplicationId && (
        <Link
          className="text-status-active-text text-sm font-semibold underline"
          to={`/admin/verification/${doctor.approvedApplicationId}`}
        >
          View approved application
        </Link>
      )}
      <footer className="flex flex-wrap gap-2">
        {doctor.status === "VERIFIED" && (
          <Decision
            label="Suspend doctor"
            path={`${path}/suspend`}
            field="reason"
            minimum={10}
            danger
          >
            Temporarily disable access. You can restore it later.
          </Decision>
        )}
        {doctor.status === "SUSPENDED" && (
          <Decision
            label="Reinstate doctor"
            path={`${path}/reinstate`}
            field="reason"
            minimum={10}
          >
            Restore this doctor&apos;s verification and request access again.
          </Decision>
        )}
        {["VERIFIED", "SUSPENDED"].includes(doctor.status) && (
          <Decision
            label="Revoke verification"
            path={`${path}/revoke`}
            field="reason"
            minimum={10}
            confirm="REVOKE"
            danger
          >
            Remove verification and access permanently. This doctor cannot
            submit a new application.
          </Decision>
        )}
      </footer>
      {doctor.history.length > 0 && (
        <details className="border-border border-t pt-4">
          <summary className="cursor-pointer text-sm font-semibold">
            Status history ({doctor.history.length})
          </summary>
          <ul className="divide-y divide-stone-200">
            {doctor.history.map((entry) => (
              <li
                key={entry.createdAt + entry.newStatus}
                className="space-y-1 py-3 text-sm"
              >
                <p className="font-semibold">
                  {entry.previousStatus &&
                    `${formatLabel(entry.previousStatus)} -> `}
                  {formatLabel(entry.newStatus)}
                </p>
                <p className="text-xs wrap-break-word text-gray-500">
                  <time dateTime={entry.createdAt}>
                    {formatDate(entry.createdAt)}
                  </time>{" "}
                  {entry.reviewerName && (
                    <span className="mt-2 flex items-center gap-2">
                      <AdminAvatar
                        userId={entry.actorUserId}
                        name={entry.reviewerName}
                        className="h-7 w-7 text-xs"
                      />
                      {entry.reviewerName}
                    </span>
                  )}
                </p>
                <p className="wrap-break-word">{entry.reason}</p>
              </li>
            ))}
          </ul>
        </details>
      )}
    </DashboardCard>
  );
}
