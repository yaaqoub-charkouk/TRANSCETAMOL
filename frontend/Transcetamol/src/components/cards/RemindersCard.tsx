import type {
  DashboardRemindersData,
  DashboardSection,
} from "../../pages/patient/PatientDashboardTypes";
import DashboardCard from "./DashboardCard";
import VaccinationCard from "./VaccinationCard";

type RemindersCardProps = {
  section: DashboardSection<DashboardRemindersData>;
};

export default function RemindersCard({ section }: RemindersCardProps) {
  if (section.status === "UNAVAILABLE") {
    return (
      <DashboardCard>
        <h3 className="font-heading text-lg">Reminders</h3>
        <p className="mt-3 text-sm text-gray-500">
          We couldn&apos;t load your reminders. Please try again later.
        </p>
      </DashboardCard>
    );
  }
  const { totalCount, overdueCount, items } = section.data;
  return (
    <DashboardCard className="border-border/60 border">
      <section className="min-w-0 space-y-4">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <h3 className="font-heading text-base">Reminders</h3>
          <span className="bg-primary/10 text-primary rounded-full px-3 py-1 text-xs font-medium">
            {totalCount} reminders
          </span>
        </div>
        <div className="flex flex-wrap items-center justify-between gap-3">
          <h3 className="font-heading text-base">Vaccinations</h3>
          {overdueCount > 0 && (
            <span className="rounded-full bg-rose-50 px-3 py-1 text-xs font-medium text-rose-700">
              {overdueCount} overdue
            </span>
          )}
        </div>
      </section>
      {items.length === 0 ? (
        <p className="mt-4 text-sm text-gray-500">
          No vaccination reminders to show.
        </p>
      ) : (
        <>
          <ul className="mt-4 space-y-4">
            {items.map((item) => (
              <li key={item.vaccinationId}>
                <VaccinationCard
                  vaccineName={item.vaccineName}
                  dueDate={item.dueDate}
                  state={item.state}
                />
              </li>
            ))}
          </ul>
          {totalCount > items.length && (
            <p className="mt-3 text-xs text-gray-500">
              Showing {items.length} of {totalCount} reminders
            </p>
          )}
        </>
      )}
    </DashboardCard>
  );
}
