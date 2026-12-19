import { MapPin, Video } from "lucide-react";
import type {
  DashboardAppointment,
  UpcomingAppointmentsData,
} from "../../pages/patient/PatientDashboardTypes";
import {
  formatDashboardDate,
  formatLabel,
  formatTimeRange,
} from "../../utils/formatDisplay";
import DoctorAvatar from "./DoctorAvatar";

type UpcomingAppointmentsCardProps = { data: UpcomingAppointmentsData };
const statusStyles = {
  CONFIRMED: "bg-green-100 text-green-800",
  FULFILLED: "bg-primary/10 text-primary",
  CANCELLED: "bg-rose-50 text-rose-700",
  NO_SHOW: "bg-gray-100 text-gray-600",
  RESCHEDULED: "bg-amber-50 text-amber-800",
} satisfies Record<DashboardAppointment["status"], string>;

export default function UpcomingAppointmentsCard({
  data,
}: UpcomingAppointmentsCardProps) {
  const { upcomingCount, upcomingAppointments } = data;
  return (
    <section className="min-w-0">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <h3 className="font-heading text-ink text-lg font-bold">
          Upcoming appointments ({upcomingCount})
        </h3>
      </div>
      {upcomingAppointments.length === 0 ? (
        <p className="text-ink/60 mt-4 text-sm">
          You have no upcoming appointments.
        </p>
      ) : (
        <ul className="divide-border mt-2 divide-y">
          {upcomingAppointments.map((appointment) => {
            const {
              appointmentId,
              doctor,
              scheduledStart,
              scheduledEnd,
              mode,
              officeAddress,
              status,
            } = appointment;
            const date = formatDashboardDate(scheduledStart);
            const [day, month, year] = date.split(" ");
            return (
              <li
                key={appointmentId}
                className="flex flex-col gap-3 py-4 sm:flex-row sm:items-center sm:justify-between"
              >
                <div className="flex min-w-0 items-center gap-3">
                  <time
                    dateTime={scheduledStart}
                    className="border-border flex w-14 shrink-0 flex-col items-center rounded-xl border py-2"
                  >
                    <span className="text-ink text-lg leading-none font-bold">
                      {day}
                    </span>
                    <span className="text-ink/60 mt-1 text-xs font-medium uppercase">
                      {month}
                    </span>
                    <span className="text-ink/50 text-xs">{year}</span>
                  </time>
                  <div className="shrink-0">
                    <DoctorAvatar doctor={doctor} />
                  </div>
                  <div className="min-w-0 space-y-1">
                    <p className="text-ink text-sm font-semibold wrap-anywhere">
                      {doctor
                        ? `Dr. ${doctor.firstName} ${doctor.lastName}`
                        : "Doctor details unavailable"}
                    </p>
                    <div className="text-ink/60 flex flex-wrap items-center gap-1.5 text-xs">
                      {doctor?.specialtyName && (
                        <span>{doctor.specialtyName} ·</span>
                      )}
                      {mode === "ONLINE" ? (
                        <>
                          <Video size={14} />
                          <span>Online</span>
                        </>
                      ) : (
                        <>
                          <MapPin size={14} />
                          <span>In person</span>
                        </>
                      )}
                    </div>
                    {mode === "IN_PERSON" && (
                      <p className="text-ink/60 text-xs wrap-anywhere">
                        {officeAddress ?? "Address unavailable"}
                      </p>
                    )}
                  </div>
                </div>
                <div className="flex shrink-0 flex-wrap items-center justify-between gap-2 sm:flex-col sm:items-end">
                  <p className="text-ink text-sm font-semibold tabular-nums">
                    {formatTimeRange(scheduledStart, scheduledEnd)}
                  </p>
                  <span
                    className={`rounded-full px-2.5 py-1 text-xs font-medium ${statusStyles[status]}`}
                  >
                    {formatLabel(status)}
                  </span>
                </div>
              </li>
            );
          })}
        </ul>
      )}
      {upcomingCount > upcomingAppointments.length && (
        <p className="text-ink/60 mt-2 text-xs">
          Showing {upcomingAppointments.length} of {upcomingCount} appointments
        </p>
      )}
    </section>
  );
}
