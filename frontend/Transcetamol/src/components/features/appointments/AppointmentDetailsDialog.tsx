import { CalendarDays, Clock, Globe } from "lucide-react";
import type { ReactNode } from "react";
import { useProfilePicture } from "../../../hooks/useProfilePicture";
import type {
  AppointmentMode,
  AppointmentStatus,
} from "../../../types/appointment";
import {
  formatAppointmentDate,
  formatAppointmentTimeRange,
} from "../../../utils/appointmentTime";
import ConsultationModeLabel from "../../cards/ConsultationModeLabel";
import Avatar from "../../ui/Avatar";
import Button from "../../ui/Button";
import Dialog from "../../ui/Dialog";
import { AppointmentStatusBadge } from "./AppointmentStatusBadge";

export interface AppointmentDetailsDialogProps {
  open: boolean;
  onClose: () => void;
  personLabel: string;
  personFirstName: string | null;
  personLastName: string | null;
  personProfilePictureId: string | null;
  personSubtitle?: string | null;
  startsAt: string;
  endsAt: string;
  mode: AppointmentMode;
  status: AppointmentStatus;
  timeZone: string;
  actions?: ReactNode;
}

export default function AppointmentDetailsDialog({
  open,
  onClose,
  personLabel,
  personFirstName,
  personLastName,
  personProfilePictureId,
  personSubtitle,
  startsAt,
  endsAt,
  mode,
  status,
  timeZone,
  actions,
}: AppointmentDetailsDialogProps) {
  const avatarQuery = useProfilePicture(open ? personProfilePictureId : null);
  const fullName =
    [personFirstName, personLastName].filter(Boolean).join(" ").trim() ||
    `Unnamed ${personLabel.toLowerCase()}`;

  return (
    <Dialog open={open} onClose={onClose} title="Appointment details" size="lg">
      <div className="space-y-5">
        <div className="border-border bg-canvas/60 flex items-center justify-between gap-3 rounded-2xl border p-4">
          <div className="flex min-w-0 items-center gap-3">
            <Avatar
              src={avatarQuery.data}
              firstName={personFirstName ?? ""}
              lastName={personLastName ?? ""}
              alt={fullName}
              className="h-11 w-11 text-sm"
            />
            <div className="min-w-0">
              <p className="text-ink/50 text-xs font-medium">{personLabel}</p>
              <p className="font-heading text-ink truncate text-base font-bold">
                {fullName}
              </p>
              {personSubtitle && (
                <p className="text-ink/60 truncate text-xs">{personSubtitle}</p>
              )}
            </div>
          </div>
          <AppointmentStatusBadge status={status} className="shrink-0" />
        </div>

        <dl className="grid grid-cols-1 gap-3 sm:grid-cols-2">
          <div className="border-border rounded-2xl border p-3.5">
            <dt className="text-ink/50 flex items-center gap-1.5 text-xs font-medium">
              <CalendarDays size={14} aria-hidden="true" />
              Date
            </dt>
            <dd className="text-ink mt-1 text-sm font-semibold">
              {formatAppointmentDate(startsAt, timeZone)}
            </dd>
          </div>

          <div className="border-border rounded-2xl border p-3.5">
            <dt className="text-ink/50 flex items-center gap-1.5 text-xs font-medium">
              <Clock size={14} aria-hidden="true" />
              Time
            </dt>
            <dd className="text-ink mt-1 text-sm font-semibold">
              {formatAppointmentTimeRange(startsAt, endsAt, timeZone)}
            </dd>
          </div>

          <div className="border-border rounded-2xl border p-3.5">
            <dt className="text-ink/50 text-xs font-medium">Mode</dt>
            <dd className="text-ink mt-1 text-sm font-semibold">
              <ConsultationModeLabel mode={mode} />
            </dd>
          </div>

          <div className="border-border rounded-2xl border p-3.5">
            <dt className="text-ink/50 flex items-center gap-1.5 text-xs font-medium">
              <Globe size={14} aria-hidden="true" />
              Time zone
            </dt>
            <dd className="text-ink mt-1 truncate text-sm font-semibold">
              {timeZone}
            </dd>
          </div>
        </dl>

        <div className="border-border flex flex-wrap items-center justify-end gap-2.5 border-t pt-4">
          {actions}
          <Button type="button" variant="outline" size="sm" onClick={onClose}>
            Close
          </Button>
        </div>
      </div>
    </Dialog>
  );
}
