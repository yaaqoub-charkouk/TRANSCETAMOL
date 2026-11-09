import { SyringeIcon } from "lucide-react";
import type { DashboardReminderState } from "../../pages/patient/PatientDashboardTypes";

type VaccinationCardProps = {
  vaccineName: string;
  dueDate: string;
  state: DashboardReminderState;
};

const remindersStyle = {
  OVERDUE: {
    label: "Overdue",
    className: "bg-rose-50 text-rose-700",
  },
  DUE_TODAY: {
    label: "Due today",
    className: "bg-amber-50 text-amber-800",
  },
  UPCOMING: {
    label: "Upcoming",
    className: "bg-teal-50 text-teal-700",
  },
} satisfies Record<
  DashboardReminderState,
  { label: string; className: string }
>;

function formatRemindersDate(date: string): string {
  const [year, month, day] = date.split("-");
  return `${day}/${month}/${year}`;
}

export default function VaccinationCard({
  vaccineName,
  dueDate,
  state,
}: VaccinationCardProps) {
  const style = remindersStyle[state];
  return (
    <section className="flex flex-wrap items-start gap-3 border-b-2 border-stone-200 py-2">
      <div className={`rounded-lg p-2 ${style.className}`}>
        <SyringeIcon className="h-4 w-4 shrink-0" aria-hidden="true" />
      </div>
      <article className="min-w-0 flex-1">
        <p className="text-sm font-semibold">{vaccineName}</p>
        <p className="mt-1 text-xs text-gray-500">
          Due : <time dateTime={dueDate}>{formatRemindersDate(dueDate)}</time>
        </p>
      </article>
      <span
        className={`rounded-full px-2.5 py-1 text-xs font-medium ${style.className}`}
      >
        {style.label}
      </span>
    </section>
  );
}
