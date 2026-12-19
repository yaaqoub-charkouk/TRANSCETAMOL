import type {
  DashboardQueueEntry,
  QueueEntryStatus,
  QueueSessionStatus,
} from "../../pages/patient/PatientDashboardTypes";
import {
  formatDashboardDate,
  formatTime,
  formatTimeRange,
} from "../../utils/formatDisplay";

const entryLabels: Record<QueueEntryStatus, string> = {
  SCHEDULED: "Scheduled",
  WAITING: "Waiting",
  CALLED: "You've been called",
  START_PENDING: "Awaiting consultation start",
  IN_CONSULTATION: "In consultation",
  COMPLETED: "Completed",
  DEFERRED: "Deferred",
  CANCELLED: "Cancelled",
  NO_SHOW: "Marked as no-show",
  REMOVED: "Removed from queue",
};

const sessionLabels: Record<QueueSessionStatus, string> = {
  OPEN: "Queue open",
  PAUSED: "Queue paused",
  CLOSED: "Queue closed",
  CANCELLED: "Queue cancelled",
};

export default function QueueEntry({ entry }: { entry: DashboardQueueEntry }) {
  const {
    doctor,
    queueStatus,
    sessionStatus,
    estimatedFrom,
    estimatedTo,
    serviceTurnsBefore,
    lastUpdatedAt,
  } = entry;
  const showEstimate =
    sessionStatus === "OPEN" &&
    (queueStatus === "WAITING" || queueStatus === "SCHEDULED");
  const estimatedWindow =
    estimatedFrom && estimatedTo
      ? `${formatDashboardDate(estimatedFrom)}, ${formatTimeRange(estimatedFrom, estimatedTo)}`
      : "Unavailable";
  const turnsLabel =
    serviceTurnsBefore === null
      ? "Turns unavailable"
      : serviceTurnsBefore === 0
        ? "You're next"
        : `${serviceTurnsBefore} ${serviceTurnsBefore === 1 ? "turn" : "turns"} ahead`;
  return (
    <article className="flex min-w-0 flex-1 flex-col gap-4 lg:flex-row lg:items-center lg:gap-6">
      <div className="min-w-0 space-y-1">
        <div className="flex flex-wrap items-center gap-2">
          <h3 className="font-heading text-ink font-bold">Your visit</h3>
          <span
            className={`rounded-full px-2.5 py-1 text-xs font-semibold ${sessionStatus === "OPEN" ? "bg-green-100 text-green-800" : "bg-amber-100 text-amber-800"}`}
          >
            {sessionLabels[sessionStatus]}
          </span>
        </div>
        <p className="text-ink/70 text-sm wrap-anywhere">
          {doctor
            ? `Dr. ${doctor.firstName} ${doctor.lastName}`
            : "Doctor details unavailable"}
          {doctor?.specialtyName && ` · ${doctor.specialtyName}`}
        </p>
      </div>
      <div className="border-primary/20 space-y-1 border-t pt-4 lg:border-t-0 lg:border-l lg:pt-0 lg:pl-6">
        <p className="font-heading text-ink text-2xl font-bold">
          {showEstimate ? turnsLabel : entryLabels[queueStatus]}
        </p>
        <div className="text-ink/65 flex flex-wrap gap-x-2 gap-y-1 text-xs">
          {showEstimate && (
            <>
              <span>{entryLabels[queueStatus]}</span>
              <span>·</span>
              <span>Estimated time {estimatedWindow}</span>
            </>
          )}
          <span>
            Updated{" "}
            <time dateTime={lastUpdatedAt}>
              {formatDashboardDate(lastUpdatedAt)}, {formatTime(lastUpdatedAt)}
            </time>
          </span>
        </div>
      </div>
    </article>
  );
}
