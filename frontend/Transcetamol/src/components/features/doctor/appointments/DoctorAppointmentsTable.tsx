import clsx from "clsx";
import { CalendarClock, CircleX, Eye } from "lucide-react";
import type { DoctorAppointmentItem } from "../../../../types/appointment";
import {
  formatAppointmentDate,
  formatAppointmentTimeRange,
} from "../../../../utils/appointmentTime";
import { formatFullName } from "../../../../utils/formatDisplay";
import ConsultationModeLabel from "../../../cards/ConsultationModeLabel";
import DashboardCard from "../../../cards/DashboardCard";
import Button from "../../../ui/Button";
import { AppointmentStatusBadge } from "../../appointments/AppointmentStatusBadge";
import PersonAvatar from "../../appointments/PersonAvatar";

export interface DoctorAppointmentsTableProps {
  appointments: DoctorAppointmentItem[];
  timeZone: string;
  nowMs: number;
  showConfirmedActions: boolean;
  isBusy?: boolean;
  onViewDetails: (appointment: DoctorAppointmentItem) => void;
  onReschedule?: (appointment: DoctorAppointmentItem) => void;
  onCancel?: (appointment: DoctorAppointmentItem) => void;
}

export default function DoctorAppointmentsTable({
  appointments,
  timeZone,
  nowMs,
  showConfirmedActions,
  isBusy = false,
  onViewDetails,
  onReschedule,
  onCancel,
}: DoctorAppointmentsTableProps) {
  return (
    <div className="space-y-4">
      <DashboardCard
        className={clsx(
          "border-border hidden overflow-x-auto border p-0 lg:block",
          isBusy && "opacity-70",
        )}
      >
        <table className="w-full border-collapse text-left">
          <thead>
            <tr className="border-border bg-canvas/60 text-ink/60 border-b text-xs font-semibold">
              <th className="rounded-tl-3xl px-6 py-3.5">Patient</th>
              <th className="px-4 py-3.5">Date</th>
              <th className="px-4 py-3.5">Time</th>
              <th className="px-4 py-3.5">Mode</th>
              <th className="px-4 py-3.5">Status</th>
              <th className="rounded-tr-3xl px-6 py-3.5 text-right">Actions</th>
            </tr>
          </thead>
          <tbody className="divide-border divide-y">
            {appointments.map((appointment) => {
              const name = formatFullName(
                appointment.patientFirstName,
                appointment.patientLastName,
                "Unnamed patient",
              );
              const dateLabel = formatAppointmentDate(
                appointment.startsAt,
                timeZone,
              );
              const timeLabel = formatAppointmentTimeRange(
                appointment.startsAt,
                appointment.endsAt,
                timeZone,
              );
              const isConfirmed =
                showConfirmedActions && appointment.status === "CONFIRMED";
              const hasStarted =
                new Date(appointment.startsAt).getTime() <= nowMs;

              return (
                <tr
                  key={appointment.id}
                  className="hover:bg-canvas/40 transition-colors"
                >
                  <td className="px-6 py-4">
                    <div className="flex items-center gap-3">
                      <PersonAvatar
                        profilePictureId={appointment.patientProfilePictureId}
                        firstName={appointment.patientFirstName}
                        lastName={appointment.patientLastName}
                        alt={name}
                        className="h-9 w-9 text-xs"
                      />
                      <span className="font-heading text-ink truncate text-sm font-bold">
                        {name}
                      </span>
                    </div>
                  </td>

                  <td className="text-ink/80 px-4 py-4 text-sm whitespace-nowrap">
                    {dateLabel}
                  </td>

                  <td className="text-ink/80 px-4 py-4 text-sm whitespace-nowrap">
                    {timeLabel}
                  </td>

                  <td className="text-ink/75 px-4 py-4 text-sm whitespace-nowrap">
                    <ConsultationModeLabel mode={appointment.mode} />
                  </td>

                  <td className="px-4 py-4 whitespace-nowrap">
                    <AppointmentStatusBadge status={appointment.status} />
                  </td>

                  <td className="px-6 py-4">
                    <div className="flex items-center justify-end gap-1.5">
                      <Button
                        type="button"
                        variant="ghost"
                        size="xs"
                        title="View details"
                        aria-label={`View details for ${name}`}
                        onClick={() => onViewDetails(appointment)}
                        className="text-primary hover:bg-primary/10 h-8 w-8 p-0"
                      >
                        <Eye size={16} aria-hidden="true" />
                      </Button>

                      {isConfirmed && onReschedule && (
                        <Button
                          type="button"
                          variant="ghost"
                          size="xs"
                          disabled={hasStarted}
                          title={
                            hasStarted
                              ? "Cannot reschedule an appointment that has already started"
                              : "Reschedule"
                          }
                          aria-label={`Reschedule appointment for ${name}`}
                          onClick={() => onReschedule(appointment)}
                          className="text-primary hover:bg-primary/10 h-8 w-8 p-0"
                        >
                          <CalendarClock size={16} aria-hidden="true" />
                        </Button>
                      )}

                      {isConfirmed && onCancel && (
                        <Button
                          type="button"
                          variant="dangerSoft"
                          size="xs"
                          title="Cancel appointment"
                          aria-label={`Cancel appointment for ${name}`}
                          onClick={() => onCancel(appointment)}
                          className="h-8 w-8 p-0"
                        >
                          <CircleX size={16} aria-hidden="true" />
                        </Button>
                      )}
                    </div>
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </DashboardCard>

      <div className={clsx("space-y-3 lg:hidden", isBusy && "opacity-70")}>
        {appointments.map((appointment) => {
          const name = formatFullName(
            appointment.patientFirstName,
            appointment.patientLastName,
            "Unnamed patient",
          );
          const dateLabel = formatAppointmentDate(
            appointment.startsAt,
            timeZone,
          );
          const timeLabel = formatAppointmentTimeRange(
            appointment.startsAt,
            appointment.endsAt,
            timeZone,
          );
          const isConfirmed =
            showConfirmedActions && appointment.status === "CONFIRMED";
          const hasStarted = new Date(appointment.startsAt).getTime() <= nowMs;

          return (
            <DashboardCard
              key={appointment.id}
              className="border-border space-y-3.5 border p-4"
            >
              <div className="flex items-start justify-between gap-3">
                <div className="flex min-w-0 items-center gap-3">
                  <PersonAvatar
                    profilePictureId={appointment.patientProfilePictureId}
                    firstName={appointment.patientFirstName}
                    lastName={appointment.patientLastName}
                    alt={name}
                    className="h-10 w-10 text-sm"
                  />
                  <div className="min-w-0">
                    <h2 className="font-heading text-ink truncate text-sm font-bold">
                      {name}
                    </h2>
                    <p className="text-ink/60 text-xs">
                      {dateLabel}, {timeLabel}
                    </p>
                  </div>
                </div>
                <AppointmentStatusBadge
                  status={appointment.status}
                  className="shrink-0"
                />
              </div>

              <div className="text-ink/75 text-xs">
                <ConsultationModeLabel mode={appointment.mode} />
              </div>

              <div className="flex flex-wrap items-center gap-2 pt-1">
                <Button
                  type="button"
                  variant="outline"
                  size="sm"
                  onClick={() => onViewDetails(appointment)}
                  className="gap-1.5"
                >
                  <Eye size={14} aria-hidden="true" />
                  Details
                </Button>

                {isConfirmed && onReschedule && (
                  <Button
                    type="button"
                    variant="outline"
                    size="sm"
                    disabled={hasStarted}
                    onClick={() => onReschedule(appointment)}
                    className="gap-1.5"
                  >
                    <CalendarClock size={14} aria-hidden="true" />
                    Reschedule
                  </Button>
                )}

                {isConfirmed && onCancel && (
                  <Button
                    type="button"
                    variant="dangerSoft"
                    size="sm"
                    onClick={() => onCancel(appointment)}
                    className="gap-1.5"
                  >
                    <CircleX size={14} aria-hidden="true" />
                    Cancel
                  </Button>
                )}
              </div>
            </DashboardCard>
          );
        })}
      </div>
    </div>
  );
}
