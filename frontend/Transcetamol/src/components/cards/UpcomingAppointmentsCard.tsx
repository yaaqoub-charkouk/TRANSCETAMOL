import {
  ArrowLeft,
  ArrowRight,
  CalendarDaysIcon,
  Clock3Icon,
  MapPin,
} from "lucide-react";
import type {
  DashboardSection,
  UpcomingAppointmentsData,
} from "../../pages/patient/PatientDashboardTypes";
import DashboardCard from "./DashboardCard";
import DoctorAvatar from "./DoctorAvatar";
import { useState } from "react";
import Button from "../ui/Button";

type UpcomingAppointmentsCardProps = {
  section: DashboardSection<UpcomingAppointmentsData>;
};

export default function UpcomingAppointmentsCard({
  section,
}: UpcomingAppointmentsCardProps) {
  const [activeIndex, setActiveIndex] = useState(0);

  if (section.status === "UNAVAILABLE") {
    return (
      <DashboardCard className="border-border/60 border">
        <h3 className="font-heading text-lg">Upcoming Appointments</h3>
        <p className="mt-3 text-sm text-gray-500">
          An Error occurred while loading your upcoming appointments. Please try
          again later.
        </p>
      </DashboardCard>
    );
  }
  const { upcomingCount, upcomingAppointments } = section.data;
  const lastIndex = Math.max(0, upcomingAppointments.length - 1);
  const showedIndex = Math.min(lastIndex, activeIndex);

  return (
    <DashboardCard className="border-border/60 border">
      <div className="flex items-center justify-between gap-3">
        <h3 className="font-heading text-lg">Upcoming Appointments</h3>
        <span className="bg-primary/10 text-primary rounded-full px-3 py-1 text-xs font-medium">
          {upcomingCount} upcoming
        </span>
      </div>
      {upcomingAppointments.length === 0 ? (
        <p className="mt-3 text-sm text-gray-500">
          You have no upcoming appointments
        </p>
      ) : (
        <>
          <ul className="mt-4 space-y-4">
            {upcomingAppointments
              .slice(showedIndex, showedIndex + 1)
              .map((appointment) => {
                const [date, startTime] = appointment.scheduledStart.split("T");
                const [, endTime] = appointment.scheduledEnd.split("T");
                const [year, month, day] = date.split("-");

                return (
                  <li
                    key={appointment.appointmentId}
                    className="border-primary/15 bg-primary/4 grid gap-5 rounded-2xl border p-5 sm:p-6 lg:grid-cols-2 lg:gap-8"
                  >
                    <div className="border-primary/10 flex items-center gap-4 border-b pb-5 xl:border-e xl:border-b-0 xl:pe-6 xl:pb-0">
                      <DoctorAvatar doctor={appointment.doctor} />
                      <div className="min-w-0">
                        <p className="font-heading text-ink text-lg font-semibold">
                          {appointment.doctor
                            ? `Dr. ${appointment.doctor.firstName} ${appointment.doctor.lastName} `
                            : "Doctor Details Unavailable"}
                        </p>
                        {appointment.doctor?.specialtyName && (
                          <p className="text-sm text-gray-500">
                            {appointment.doctor.specialtyName}
                          </p>
                        )}
                      </div>
                    </div>

                    <div className="min-w-0">
                      <div className="grid gap-4 sm:grid-cols-2">
                        <div className="flex items-start gap-3">
                          <CalendarDaysIcon
                            className="text-primary mt-1 h-4 w-4 shrink-0"
                            aria-hidden="true"
                          />
                          <div>
                            <p className="text-ink/55 text-xs">Date</p>
                            <p className="text-ink mt-1 text-sm font-medium">
                              {day}/{month}/{year}
                            </p>
                          </div>
                        </div>
                        <div className="flex items-start gap-3">
                          <Clock3Icon
                            className="text-primary mt-1 h-4 w-4 shrink-0"
                            aria-hidden="true"
                          />
                          <div>
                            <p className="text-ink/55 text-xs">Time</p>
                            <p className="text-ink mt-1 text-sm font-medium tabular-nums">
                              {startTime.slice(0, 5)}–{endTime.slice(0, 5)}
                            </p>
                          </div>
                        </div>
                      </div>
                      <div className="mt-5 flex flex-wrap items-center gap-3">
                        <span className="text-primary ring-primary/15 rounded-full bg-white px-3 py-1.5 text-xs font-medium ring-1">
                          {appointment.mode === "ONLINE"
                            ? "Online consultation"
                            : "In-person appointment"}
                        </span>
                        {appointment.mode === "IN_PERSON" && (
                          <p className="text-ink/65 flex min-w-0 items-start gap-2 text-sm">
                            <MapPin
                              className="text-primary mt-0.5 h-4 w-4 shrink-0"
                              aria-hidden="true"
                            />
                            <span className="wrap-anywhere">
                              {appointment.officeAddress ??
                                "Address unavailable"}
                            </span>
                          </p>
                        )}
                      </div>
                      <div className="border-primary/10 mt-5 flex justify-end border-t pt-4">
                        <button
                          type="button"
                          className="bg-primary hover:bg-primary/90 inline-flex min-h-11 items-center gap-2 rounded-full px-5 py-2 text-sm font-semibold text-white transition-colors"
                        >
                          See details
                          <ArrowRight
                            className="h-4 w-4 rtl:rotate-180"
                            aria-hidden="true"
                          />
                        </button>
                      </div>
                    </div>
                  </li>
                );
              })}
          </ul>
          {upcomingAppointments.length > 1 && (
            <div className="mt-5 flex items-center justify-end gap-4">
              <Button
                variant="secondary"
                className="border-border hover:border-primary hover:bg-primary/5 h-11 w-11 border p-0"
                type="button"
                size="sm"
                disabled={showedIndex === 0}
                onClick={() => setActiveIndex(showedIndex - 1)}
                aria-label="Previous Appointment"
              >
                <ArrowLeft className="text-primary h-4 w-4 shrink-0" />
              </Button>
              <span
                className="text-ink/60 min-w-12 text-center text-xs font-medium"
                aria-live="polite"
              >
                {showedIndex + 1} of {upcomingAppointments.length}
              </span>
              <Button
                variant="secondary"
                className="border-border hover:border-primary hover:bg-primary/5 h-11 w-11 border p-0"
                type="button"
                size="sm"
                disabled={showedIndex === lastIndex}
                onClick={() => setActiveIndex(showedIndex + 1)}
                aria-label="Next Appointment"
              >
                <ArrowRight className="text-primary h-4 w-4 shrink-0" />
              </Button>
            </div>
          )}
        </>
      )}
    </DashboardCard>
  );
}
