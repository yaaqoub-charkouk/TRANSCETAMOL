import { AlertCircle, CalendarDays } from "lucide-react";
import { useState } from "react";
import { useDoctorAppointments } from "../../../../hooks/useDoctorAppointments";
import type {
  AppointmentHistoryStatus,
  DoctorAppointmentItem,
} from "../../../../types/appointment";
import DashboardCard from "../../../cards/DashboardCard";
import Button from "../../../ui/Button";
import Pending from "../../../ui/Pending";
import AppointmentDetailsDialog from "../../appointments/AppointmentDetailsDialog";
import AppointmentPagination from "../../appointments/AppointmentPagination";
import DoctorAppointmentsTable from "./DoctorAppointmentsTable";

type HistoryStatusFilter = "ALL" | AppointmentHistoryStatus;

const PAGE_SIZE = 10;

const ALL_HISTORY_STATUSES: AppointmentHistoryStatus[] = [
  "FULFILLED",
  "CANCELLED",
  "NO_SHOW",
  "RESCHEDULED",
];

const HISTORY_STATUS_OPTIONS: Array<{
  value: HistoryStatusFilter;
  label: string;
}> = [
  { value: "ALL", label: "All" },
  { value: "FULFILLED", label: "Completed" },
  { value: "CANCELLED", label: "Cancelled" },
  { value: "NO_SHOW", label: "No show" },
  { value: "RESCHEDULED", label: "Rescheduled" },
];

export interface DoctorHistoryTabProps {
  search: string;
  page: number;
  timeZone: string;
  nowMs: number;
  onPageChange: (nextPage: number) => void;
}

export default function DoctorHistoryTab({
  search,
  page,
  timeZone,
  nowMs,
  onPageChange,
}: DoctorHistoryTabProps) {
  const [statusFilter, setStatusFilter] = useState<HistoryStatusFilter>("ALL");
  const [detailsTarget, setDetailsTarget] =
    useState<DoctorAppointmentItem | null>(null);

  const historyQuery = useDoctorAppointments({
    status: statusFilter === "ALL" ? ALL_HISTORY_STATUSES : [statusFilter],
    search,
    page,
    size: PAGE_SIZE,
    sort: "startsAt,desc",
  });

  return (
    <section
      id="appointments-panel-history"
      role="tabpanel"
      aria-labelledby="appointments-tab-history"
      className="space-y-4"
    >
      <menu
        aria-label="Filter history by status"
        className="flex flex-wrap items-center gap-2"
      >
        {HISTORY_STATUS_OPTIONS.map((option) => (
          <li key={option.value}>
            <Button
              type="button"
              variant={statusFilter === option.value ? "primary" : "outline"}
              size="sm"
              aria-pressed={statusFilter === option.value}
              onClick={() => {
                setStatusFilter(option.value);
                onPageChange(0);
              }}
              className={statusFilter === option.value ? undefined : "bg-white"}
            >
              {option.label}
            </Button>
          </li>
        ))}
      </menu>

      {historyQuery.isPending ? (
        <DashboardCard className="border-border border">
          <Pending
            rows={5}
            label="Loading appointment history"
            className="p-0"
          />
        </DashboardCard>
      ) : historyQuery.isError ? (
        <DashboardCard className="border-border flex flex-col items-center justify-center gap-3 border py-12 text-center">
          <span
            aria-hidden="true"
            className="bg-status-severe-bg text-status-severe-text inline-flex h-11 w-11 items-center justify-center rounded-2xl"
          >
            <AlertCircle size={20} />
          </span>
          <p role="alert" className="font-heading text-ink text-sm font-bold">
            Couldn&apos;t load appointment history.
          </p>
          <Button
            type="button"
            size="sm"
            disabled={historyQuery.isFetching}
            onClick={() => void historyQuery.refetch()}
          >
            {historyQuery.isFetching ? "Loading..." : "Retry"}
          </Button>
        </DashboardCard>
      ) : historyQuery.data.appointments.length === 0 ? (
        <DashboardCard className="border-border flex flex-col items-center justify-center gap-3 border py-16 text-center">
          <span
            aria-hidden="true"
            className="bg-primary/10 text-primary inline-flex h-12 w-12 items-center justify-center rounded-2xl"
          >
            <CalendarDays size={22} />
          </span>
          <h2 className="font-heading text-ink text-base font-bold">
            No appointment history found
          </h2>
          <p className="text-ink/60 max-w-sm text-sm">
            {search
              ? "Try adjusting your patient search or status filter."
              : "Completed, cancelled, missed, and rescheduled appointments will appear here."}
          </p>
        </DashboardCard>
      ) : (
        <>
          <DoctorAppointmentsTable
            appointments={historyQuery.data.appointments}
            timeZone={timeZone}
            nowMs={nowMs}
            showConfirmedActions={false}
            isBusy={historyQuery.isFetching}
            onViewDetails={setDetailsTarget}
          />

          <AppointmentPagination
            page={historyQuery.data.page}
            size={historyQuery.data.size}
            totalElements={historyQuery.data.totalElements}
            totalPages={historyQuery.data.totalPages}
            itemLabel={{ singular: "appointment", plural: "appointments" }}
            disabled={historyQuery.isFetching}
            onPageChange={onPageChange}
          />
        </>
      )}

      {detailsTarget && (
        <AppointmentDetailsDialog
          open
          onClose={() => setDetailsTarget(null)}
          personLabel="Patient"
          personFirstName={detailsTarget.patientFirstName}
          personLastName={detailsTarget.patientLastName}
          personProfilePictureId={detailsTarget.patientProfilePictureId}
          startsAt={detailsTarget.startsAt}
          endsAt={detailsTarget.endsAt}
          mode={detailsTarget.mode}
          status={detailsTarget.status}
          timeZone={timeZone}
        />
      )}
    </section>
  );
}
