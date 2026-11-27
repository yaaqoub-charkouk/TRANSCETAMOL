import type {
  DashboardAppointmentsData,
  DashboardSection,
} from "../../pages/patient/PatientDashboardTypes";
import DashboardCard from "./DashboardCard";
import PendingRequestsCard from "./PendingRequestsCard";
import UpcomingAppointmentsCard from "./UpcomingAppointmentsCard";

type AppointmentsCardProps = {
  section: DashboardSection<DashboardAppointmentsData>;
};

export default function AppointmentsCard({ section }: AppointmentsCardProps) {
  if (section.status === "UNAVAILABLE") {
    return (
      <DashboardCard className="border-border/60 border">
        <h3 className="font-heading text-lg">Appointments</h3>
        <p className="mt-3 text-sm text-gray-500">
          We couldn&apos;t load your appointments. Please try again later.
        </p>
      </DashboardCard>
    );
  }
  const {
    upcomingCount,
    upcomingAppointments,
    pendingRequestCount,
    pendingRequests,
  } = section.data;

  const hasUpcoming = upcomingAppointments.length > 0;
  const hasPending = pendingRequests.length > 0;

  return (
    <DashboardCard className="border-border/60 border">
      <h3 className="font-heading mb-6 text-xl">Appointments</h3>
      {!hasPending && !hasUpcoming ? (
        <p className="mt-3 text-sm text-gray-500">
          You have no upcoming appointments or pending requests.
        </p>
      ) : (
        <>
          <div
            className={`grid grid-cols-1 items-start gap-8 ${hasPending && hasUpcoming ? "xl:grid-cols-2" : ""}`}
          >
            {hasUpcoming && (
              <UpcomingAppointmentsCard
                data={{ upcomingCount, upcomingAppointments }}
              />
            )}
            {hasPending && (
              <PendingRequestsCard
                data={{ pendingRequestCount, pendingRequests }}
              />
            )}
          </div>

          {!hasUpcoming && (
            <p className="mt-4 text-sm text-gray-500">
              No upcoming appointments.
            </p>
          )}

          {!hasPending && (
            <p className="mt-4 text-sm text-gray-500">No pending requests.</p>
          )}
        </>
      )}
    </DashboardCard>
  );
}
