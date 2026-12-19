import { ChevronDown, Clock3, Hourglass } from "lucide-react";
import type {
  DashboardAppointmentRequest,
  DashboardSlot,
  PendingRequestData,
} from "../../pages/patient/PatientDashboardTypes";
import {
  formatDashboardDate,
  formatTime,
  formatTimeRange,
} from "../../utils/formatDisplay";

type PendingRequestsCardProps = {
  data: PendingRequestData;
};

const statusLabels: Record<DashboardAppointmentRequest["status"], string> = {
  PENDING_APPROVAL: "Awaiting approval",
  ALTERNATIVE_PROPOSED: "Alternative proposed",
  APPROVED: "Approved",
  REJECTED: "Rejected",
  EXPIRED: "Expired",
  CANCELLED: "Cancelled",
};

function RequestSlot({ slot }: { slot: DashboardSlot }) {
  return (
    <p className="text-ink/70 text-sm">
      {formatDashboardDate(slot.startsAt)} ·{" "}
      {formatTimeRange(slot.startsAt, slot.endsAt)} ·{" "}
      {slot.mode === "ONLINE" ? "Online" : "In person"}
    </p>
  );
}

export default function PendingRequestsCard({
  data,
}: PendingRequestsCardProps) {
  const { pendingRequestCount, pendingRequests } = data;
  return (
    <section className="mt-auto space-y-3">
      <h4 className="text-status-pending-text text-sm font-semibold">
        Pending requests ({pendingRequestCount})
      </h4>
      {pendingRequests.map((request) => {
        const {
          requestId,
          doctor,
          status,
          type,
          requestedSlot,
          alternativeSlot,
          expiresAt,
        } = request;
        return (
          <details
            key={requestId}
            className="group rounded-2xl border border-amber-200/60 bg-amber-50/70 p-4"
          >
            <summary className="flex cursor-pointer list-none items-center justify-between gap-3">
              <div className="flex min-w-0 items-center gap-3">
                <div className="text-status-pending-text shrink-0">
                  <Clock3 size={19} />
                </div>
                <div className="min-w-0 space-y-1">
                  <p className="text-ink text-sm font-semibold wrap-anywhere">
                    {doctor
                      ? `Dr. ${doctor.firstName} ${doctor.lastName}`
                      : "Doctor details unavailable"}
                  </p>
                  {doctor?.specialtyName && (
                    <p className="text-ink/60 text-xs">
                      {doctor.specialtyName}
                    </p>
                  )}
                  <p className="text-ink/70 text-xs">
                    {formatDashboardDate(requestedSlot.startsAt)} ·{" "}
                    {formatTime(requestedSlot.startsAt)}
                  </p>
                  <span className="bg-status-pending-bg text-status-pending-text inline-flex items-center gap-1 rounded-full px-2.5 py-1 text-xs font-medium">
                    <Hourglass size={13} />
                    {statusLabels[status]}
                  </span>
                </div>
              </div>
              <ChevronDown
                size={24}
                strokeWidth={2.5}
                className="text-status-pending-text shrink-0 transition-transform group-open:rotate-180"
              />
            </summary>
            <div className="mt-4 space-y-3 border-t border-amber-200/60 pt-4">
              <div className="space-y-1">
                <p className="text-ink text-sm font-semibold">
                  {type === "RESCHEDULE" ? "Reschedule request" : "New booking"}
                </p>
                <RequestSlot slot={requestedSlot} />
              </div>
              {status === "ALTERNATIVE_PROPOSED" && (
                <div className="space-y-1 rounded-xl bg-white/80 p-3">
                  <p className="text-status-pending-text text-sm font-semibold">
                    Proposed alternative
                  </p>
                  {alternativeSlot ? (
                    <RequestSlot slot={alternativeSlot} />
                  ) : (
                    <p className="text-ink/60 text-sm">
                      Alternative time details unavailable.
                    </p>
                  )}
                </div>
              )}
              {type === "RESCHEDULE" &&
                (status === "PENDING_APPROVAL" ||
                  status === "ALTERNATIVE_PROPOSED") && (
                  <p className="text-ink/60 text-xs">
                    Your original appointment remains confirmed until the
                    reschedule is approved.
                  </p>
                )}
              <p className="text-status-pending-text flex flex-wrap items-center gap-1 text-xs">
                <Clock3 size={14} />
                Request expires{" "}
                <time dateTime={expiresAt}>
                  {formatDashboardDate(expiresAt)} at {formatTime(expiresAt)}
                </time>
              </p>
            </div>
          </details>
        );
      })}
    </section>
  );
}
