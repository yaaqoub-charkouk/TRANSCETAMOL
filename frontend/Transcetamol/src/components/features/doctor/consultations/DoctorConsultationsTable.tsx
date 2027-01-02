import clsx from "clsx";
import { Eye, PlayCircle } from "lucide-react";
import type { DoctorConsultationItem } from "../../../../types/consultation";
import {
  formatDashboardDate,
  formatFullName,
  formatTime,
  formatTimeRange,
} from "../../../../utils/formatDisplay";
import ConsultationModeLabel from "../../../cards/ConsultationModeLabel";
import DashboardCard from "../../../cards/DashboardCard";
import Button from "../../../ui/Button";
import PersonAvatar from "../../appointments/PersonAvatar";

export interface DoctorConsultationsTableProps {
  consultations: DoctorConsultationItem[];
  isBusy?: boolean;
  onOpenConsultation: (consultation: DoctorConsultationItem) => void;
}

function formatConsultationTime(item: DoctorConsultationItem): string {
  if (item.status === "OPEN" || !item.closedAt) {
    return formatTime(item.startedAt);
  }
  return formatTimeRange(item.startedAt, item.closedAt);
}

function ConsultationStatusBadge({
  status,
}: {
  status: DoctorConsultationItem["status"];
}) {
  const isOngoing = status === "OPEN";
  return (
    <span
      className={clsx(
        "inline-flex items-center rounded-full px-3 py-1 text-xs font-semibold",
        isOngoing
          ? "bg-amber-50 text-amber-700"
          : "bg-status-active-bg text-status-active-text",
      )}
    >
      {isOngoing ? "Ongoing" : "Completed"}
    </span>
  );
}

export default function DoctorConsultationsTable({
  consultations,
  isBusy = false,
  onOpenConsultation,
}: DoctorConsultationsTableProps) {
  return (
    <section aria-label="Consultations list" className="space-y-4">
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
            {consultations.map((consultation) => {
              const name = formatFullName(
                consultation.patient.firstName,
                consultation.patient.lastName,
                "Unnamed patient",
              );
              const dateLabel = formatDashboardDate(consultation.startedAt);
              const timeLabel = formatConsultationTime(consultation);
              const isOngoing = consultation.status === "OPEN";

              return (
                <tr
                  key={consultation.id}
                  className="hover:bg-canvas/40 transition-colors"
                >
                  <td className="px-6 py-4">
                    <span className="flex items-center gap-3">
                      <PersonAvatar
                        profilePictureId={consultation.patient.profilePictureId}
                        firstName={consultation.patient.firstName}
                        lastName={consultation.patient.lastName}
                        alt={name}
                        className="h-9 w-9 text-xs"
                      />
                      <span className="font-heading text-ink truncate text-sm font-bold">
                        {name}
                      </span>
                    </span>
                  </td>

                  <td className="text-ink/80 px-4 py-4 text-sm whitespace-nowrap">
                    <time dateTime={consultation.startedAt}>{dateLabel}</time>
                  </td>

                  <td className="text-ink/80 px-4 py-4 text-sm whitespace-nowrap">
                    {timeLabel}
                  </td>

                  <td className="text-ink/75 px-4 py-4 text-sm whitespace-nowrap">
                    <ConsultationModeLabel mode={consultation.mode} />
                  </td>

                  <td className="px-4 py-4 whitespace-nowrap">
                    <ConsultationStatusBadge status={consultation.status} />
                  </td>

                  <td className="px-6 py-4 text-right whitespace-nowrap">
                    <Button
                      type="button"
                      variant="ghost"
                      size="xs"
                      onClick={() => onOpenConsultation(consultation)}
                      className="text-primary hover:bg-primary/10 gap-1.5 font-semibold"
                    >
                      {isOngoing ? (
                        <>
                          <PlayCircle size={15} aria-hidden="true" />
                          Resume
                        </>
                      ) : (
                        <>
                          <Eye size={15} aria-hidden="true" />
                          View details
                        </>
                      )}
                    </Button>
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </DashboardCard>

      <ul className={clsx("space-y-3 lg:hidden", isBusy && "opacity-70")}>
        {consultations.map((consultation) => {
          const name = formatFullName(
            consultation.patient.firstName,
            consultation.patient.lastName,
            "Unnamed patient",
          );
          const dateLabel = formatDashboardDate(consultation.startedAt);
          const timeLabel = formatConsultationTime(consultation);
          const isOngoing = consultation.status === "OPEN";

          return (
            <li key={consultation.id}>
              <DashboardCard className="border-border space-y-4 border p-4">
                <header className="flex items-start justify-between gap-3">
                  <span className="flex min-w-0 items-center gap-3">
                    <PersonAvatar
                      profilePictureId={consultation.patient.profilePictureId}
                      firstName={consultation.patient.firstName}
                      lastName={consultation.patient.lastName}
                      alt={name}
                      className="h-10 w-10 text-xs"
                    />
                    <span className="min-w-0">
                      <span className="font-heading text-ink block truncate text-sm font-bold">
                        {name}
                      </span>
                      <time
                        dateTime={consultation.startedAt}
                        className="text-ink/60 block text-xs"
                      >
                        {dateLabel}
                      </time>
                    </span>
                  </span>
                  <ConsultationStatusBadge status={consultation.status} />
                </header>

                <dl className="grid grid-cols-2 gap-3 text-xs">
                  <span>
                    <dt className="text-ink/50 font-medium">Time</dt>
                    <dd className="text-ink mt-0.5 font-semibold">
                      {timeLabel}
                    </dd>
                  </span>
                  <span>
                    <dt className="text-ink/50 font-medium">Mode</dt>
                    <dd className="text-ink/80 mt-0.5 font-medium">
                      <ConsultationModeLabel mode={consultation.mode} />
                    </dd>
                  </span>
                </dl>

                <footer className="border-border flex justify-end border-t pt-3">
                  <Button
                    type="button"
                    variant="outline"
                    size="xs"
                    onClick={() => onOpenConsultation(consultation)}
                    className="text-primary border-primary/30 hover:bg-primary/5 gap-1.5 bg-white"
                  >
                    {isOngoing ? (
                      <>
                        <PlayCircle size={14} aria-hidden="true" />
                        Resume
                      </>
                    ) : (
                      <>
                        <Eye size={14} aria-hidden="true" />
                        View details
                      </>
                    )}
                  </Button>
                </footer>
              </DashboardCard>
            </li>
          );
        })}
      </ul>
    </section>
  );
}
