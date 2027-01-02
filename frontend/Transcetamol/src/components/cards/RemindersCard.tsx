import { ArrowRight } from "lucide-react";
import { Link } from "react-router";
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
      <DashboardCard className="border-border h-full border">
        <h3 className="font-heading text-ink text-lg font-bold">
          Care reminders
        </h3>
        <p className="text-ink/60 mt-4 text-sm">
          We couldn&apos;t load your reminders. Please try again later.
        </p>
      </DashboardCard>
    );
  }
  const { totalCount, overdueCount, items } = section.data;
  return (
    <DashboardCard className="border-border flex h-full min-w-0 flex-col gap-4 border">
      <header className="flex flex-wrap items-start justify-between gap-2">
        <div className="space-y-1">
          <h3 className="font-heading text-ink text-lg font-bold">
            Care reminders
          </h3>
          <p className="text-ink/60 text-sm">Vaccinations ({totalCount})</p>
        </div>
        {overdueCount > 0 && (
          <span className="rounded-full bg-rose-50 px-3 py-1 text-xs font-medium text-rose-700">
            {overdueCount} overdue
          </span>
        )}
      </header>
      {items.length === 0 ? (
        <p className="text-ink/60 text-sm">No vaccination reminders to show.</p>
      ) : (
        <ul className="divide-border divide-y">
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
      )}
      <Link
        to="/patient/folder?tab=vaccinations"
        className="text-primary mt-auto inline-flex items-center gap-2 text-sm font-semibold hover:underline"
      >
        View all vaccinations
        <ArrowRight size={14} />
      </Link>
    </DashboardCard>
  );
}
