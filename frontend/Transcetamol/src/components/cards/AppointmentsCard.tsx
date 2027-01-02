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
      <DashboardCard className="border-border h-full border">
        <h3 className="font-heading text-ink text-lg font-bold">
          Upcoming appointments
        </h3>
        <p className="text-ink/60 mt-4 text-sm">
          We couldn&apos;t load your appointments. Please try again later.
        </p>
      </DashboardCard>
    );
  }
  const { upcomingCount, upcomingAppointments, pendingRequests } = section.data;

  const rescheduleRequests = pendingRequests.filter(
    (request) => request.type === "RESCHEDULE",
  );

  return (
    <DashboardCard className="border-border flex h-full min-w-0 flex-col gap-4 border">
      <UpcomingAppointmentsCard
        data={{
          upcomingCount,
          upcomingAppointments: upcomingAppointments.slice(0, 2),
        }}
      />
      {rescheduleRequests.length > 0 && (
        <PendingRequestsCard
          data={{
            pendingRequestCount: rescheduleRequests.length,
            pendingRequests: rescheduleRequests.slice(0, 1),
          }}
        />
      )}
    </DashboardCard>
  );
}
