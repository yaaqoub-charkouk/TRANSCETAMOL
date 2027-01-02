import clsx from "clsx";
import type {
  AppointmentRequestStatus,
  AppointmentRequestType,
  AppointmentStatus,
} from "../../../types/appointment";

const statusStyles: Record<
  AppointmentStatus,
  { label: string; className: string }
> = {
  CONFIRMED: {
    label: "Confirmed",
    className: "bg-status-active-bg text-status-active-text",
  },
  FULFILLED: {
    label: "Completed",
    className: "bg-emerald-50 text-emerald-700",
  },
  CANCELLED: {
    label: "Cancelled",
    className: "bg-status-severe-bg text-status-severe-text",
  },
  NO_SHOW: {
    label: "No show",
    className: "bg-status-pending-bg text-status-pending-text",
  },
  RESCHEDULED: {
    label: "Rescheduled",
    className: "bg-stone-100 text-ink/70",
  },
};

const requestStatusStyles: Record<
  AppointmentRequestStatus,
  { label: string; className: string }
> = {
  PENDING_APPROVAL: {
    label: "Pending approval",
    className: "bg-status-pending-bg text-status-pending-text",
  },
  ALTERNATIVE_PROPOSED: {
    label: "Alternative proposed",
    className: "bg-sky-50 text-sky-700",
  },
  APPROVED: {
    label: "Approved",
    className: "bg-status-active-bg text-status-active-text",
  },
  REJECTED: {
    label: "Rejected",
    className: "bg-status-severe-bg text-status-severe-text",
  },
  EXPIRED: {
    label: "Expired",
    className: "bg-stone-100 text-ink/60",
  },
  CANCELLED: {
    label: "Cancelled",
    className: "bg-stone-100 text-ink/60",
  },
};

const requestTypeStyles: Record<
  AppointmentRequestType,
  { label: string; className: string }
> = {
  CREATE: {
    label: "New booking",
    className: "bg-primary/10 text-primary",
  },
  RESCHEDULE: {
    label: "Reschedule",
    className: "bg-amber-50 text-amber-800",
  },
};

export function AppointmentStatusBadge({
  status,
  className,
}: {
  status: AppointmentStatus;
  className?: string;
}) {
  const config = statusStyles[status];
  return (
    <span
      className={clsx(
        "inline-flex items-center rounded-full px-3 py-1 text-xs font-semibold",
        config.className,
        className,
      )}
    >
      {config.label}
    </span>
  );
}

export function AppointmentRequestStatusBadge({
  status,
  className,
}: {
  status: AppointmentRequestStatus;
  className?: string;
}) {
  const config = requestStatusStyles[status];
  return (
    <span
      className={clsx(
        "inline-flex items-center rounded-full px-3 py-1 text-xs font-semibold",
        config.className,
        className,
      )}
    >
      {config.label}
    </span>
  );
}

export function AppointmentRequestTypeBadge({
  type,
  className,
}: {
  type: AppointmentRequestType;
  className?: string;
}) {
  const config = requestTypeStyles[type];
  return (
    <span
      className={clsx(
        "inline-flex items-center rounded-full px-2.5 py-0.5 text-xs font-semibold",
        config.className,
        className,
      )}
    >
      {config.label}
    </span>
  );
}
