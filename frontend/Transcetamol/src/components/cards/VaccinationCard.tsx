import { SyringeIcon } from "lucide-react";
import type { DashboardReminderState } from "../../pages/patient/PatientDashboardTypes";

import type {
  VaccinationOverviewResponse,
  VaccinationResponse,
} from "../../types/medical";
import { formatDate, formatLabel } from "../../utils/formatDisplay";

type VaccinationCardProps =
  | {
      vaccineName: string;
      dueDate: string;
      state: DashboardReminderState;
    }
  | { view: "overview"; vaccination: VaccinationOverviewResponse }
  | { view: "history"; vaccination: VaccinationResponse };

const historyStyles = {
  SCHEDULED: "bg-amber-50 text-amber-800",
  GIVEN: "bg-teal-50 text-teal-700",
  COMPLETED: "bg-teal-50 text-teal-700",
  OVERDUE: "bg-rose-50 text-rose-700",
} satisfies Record<VaccinationResponse["status"], string>;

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

export default function VaccinationCard(props: VaccinationCardProps) {
  const history =
    "view" in props && props.view === "history" ? props.vaccination : undefined;
  const vaccineName =
    "view" in props ? props.vaccination.vaccineName : props.vaccineName;
  const nextDueDate = "view" in props ? props.vaccination.nextDueDate : null;
  const badge =
    "state" in props
      ? remindersStyle[props.state]
      : history && {
          label: formatLabel(history.status),
          className: historyStyles[history.status],
        };
  return (
    <section className="flex flex-wrap items-start gap-3 border-b-2 border-stone-200 py-2">
      <div
        className={`rounded-lg p-2 ${badge?.className ?? "bg-secondary text-primary"}`}
      >
        <SyringeIcon className="h-4 w-4 shrink-0" aria-hidden="true" />
      </div>
      <article className="min-w-0 flex-1">
        <p className="text-sm font-semibold">{vaccineName}</p>
        <div className="mt-1 space-y-1 text-xs text-gray-500">
          {"state" in props && (
            <p>
              Due :{" "}
              <time dateTime={props.dueDate}>
                {formatRemindersDate(props.dueDate)}
              </time>
            </p>
          )}
          {history?.doseNumber != null && <p>Dose {history.doseNumber}</p>}
          {history?.administrationDate && (
            <p>
              Given{" "}
              <time dateTime={history.administrationDate}>
                {formatDate(history.administrationDate)}
              </time>
            </p>
          )}
          {nextDueDate && (
            <p>
              Next due{" "}
              <time dateTime={nextDueDate}>{formatDate(nextDueDate)}</time>
            </p>
          )}
          {history?.notes && (
            <p className="wrap-break-word whitespace-pre-line">
              {history.notes}
            </p>
          )}
        </div>
      </article>
      {badge && (
        <span
          className={`rounded-full px-2.5 py-1 text-xs font-medium ${badge.className}`}
        >
          {badge.label}
        </span>
      )}
    </section>
  );
}
