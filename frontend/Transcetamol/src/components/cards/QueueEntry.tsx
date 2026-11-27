import type {
  DashboardQueueEntry,
  QueueEntryStatus,
  QueueSessionStatus,
} from "../../pages/patient/PatientDashboardTypes";
import DoctorAvatar from "./DoctorAvatar";

const entryLabels: Record<QueueEntryStatus, string> = {
  SCHEDULED: "Scheduled",
  WAITING: "Waiting",
  CALLED: "You’ve been called",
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

function formatDateTime(value: string) {
  const [date, time] = value.split("T");
  const [year, month, day] = date.split("-");
  return `${day}/${month}/${year} · ${time.slice(0, 5)}`;
}

export default function QueueEntry({ entry }: { entry: DashboardQueueEntry }) {
  const { doctor, queueStatus, sessionStatus, estimatedFrom, estimatedTo } =
    entry;
  const showEstimate =
    sessionStatus === "OPEN" &&
    (queueStatus === "WAITING" || queueStatus === "SCHEDULED");
  let estimatedWindow = "Estimate unavailable";
  if (showEstimate && estimatedFrom && estimatedTo) {
    const sameDay = estimatedFrom.slice(0, 10) === estimatedTo.slice(0, 10);
    const end = sameDay
      ? estimatedTo.slice(11, 16)
      : formatDateTime(estimatedTo);
    estimatedWindow = `${formatDateTime(estimatedFrom)} – ${end}`;
  }
  return (
    <article className="text-ink flex flex-wrap items-center gap-x-5 gap-y-2 rounded-xl bg-white/90 px-4 py-5">
      <div className="flex min-w-0 flex-wrap items-center gap-2 sm:gap-3">
        <DoctorAvatar doctor={doctor} />
        <div className="min-w-0 flex-1">
          <p className="text-base font-bold">
            {doctor
              ? `Dr. ${doctor.firstName} ${doctor.lastName}`
              : "Doctor details unavailable"}
          </p>
          {doctor?.specialtyName && (
            <p className="text-ink text-sm">{doctor.specialtyName}</p>
          )}
        </div>
        <span
          className={`rounded-full px-3 py-1 text-xs font-semibold ${queueStatus === "CALLED" ? "bg-teal-900 text-white" : "bg-indigo-50 text-indigo-800"}`}
        >
          {entryLabels[queueStatus]}
        </span>
        {sessionStatus !== "OPEN" && (
          <p className="rounded-full bg-amber-100 px-3 py-1 text-xs font-semibold text-amber-900">
            {sessionLabels[sessionStatus]}
          </p>
        )}
      </div>
      {showEstimate && (
        <dl className="flex flex-wrap gap-x-5 gap-y-1 sm:border-l sm:border-teal-900/15 sm:pl-5">
          <div>
            <dt className="text-ink text-xs">Turns before yours</dt>
            <dd className="mt-1 text-base font-bold">
              {entry.serviceTurnsBefore ?? "Unavailable"}
            </dd>
          </div>
          <div>
            <dt className="text-ink text-xs">Estimated time</dt>
            <dd className="mt-1 text-base font-bold">{estimatedWindow}</dd>
          </div>
        </dl>
      )}
      <p className="text-xs text-slate-600 sm:ml-auto">
        Last updated{" "}
        <time dateTime={entry.lastUpdatedAt}>
          {formatDateTime(entry.lastUpdatedAt)}
        </time>
      </p>
    </article>
  );
}
