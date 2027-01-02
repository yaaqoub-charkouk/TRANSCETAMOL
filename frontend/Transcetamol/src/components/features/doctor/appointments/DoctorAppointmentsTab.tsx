import clsx from "clsx";
import { AlertCircle, CalendarDays, CheckCircle2 } from "lucide-react";
import { useState } from "react";
import { useAuth } from "../../../../context/AuthContext";
import {
  useCancelAppointment,
  useDoctorAppointments,
  useRescheduleAppointment,
} from "../../../../hooks/useDoctorAppointments";
import type { DoctorAppointmentItem } from "../../../../types/appointment";
import {
  formatAppointmentDate,
  formatAppointmentTimeRange,
  getTodayInTimeZone,
  getZonedDateRangeBounds,
} from "../../../../utils/appointmentTime";
import DashboardCard from "../../../cards/DashboardCard";
import Button from "../../../ui/Button";
import Pending from "../../../ui/Pending";
import DateRangePicker, {
  type IsoDateRange,
} from "../../../ui/form/DateRangePicker";
import AppointmentDetailsDialog from "../../appointments/AppointmentDetailsDialog";
import AppointmentPagination from "../../appointments/AppointmentPagination";
import CancelAppointmentDialog from "../../appointments/CancelAppointmentDialog";
import RescheduleAppointmentDialog from "../../appointments/RescheduleAppointmentDialog";
import DoctorAppointmentsTable from "./DoctorAppointmentsTable";
import { getAppointmentActionError, getPatientName } from "./appointmentErrors";

const PAGE_SIZE = 10;

type DateFilterState =
  | { kind: "today" }
  | { kind: "upcoming"; fromIso: string }
  | { kind: "custom"; range: IsoDateRange };

type ActiveModal =
  | { kind: "details"; appointment: DoctorAppointmentItem }
  | { kind: "cancel"; appointment: DoctorAppointmentItem }
  | { kind: "reschedule"; appointment: DoctorAppointmentItem }
  | null;

export interface DoctorAppointmentsTabProps {
  search: string;
  page: number;
  timeZone: string;
  nowMs: number;
  onPageChange: (nextPage: number) => void;
}

export default function DoctorAppointmentsTab({
  search,
  page,
  timeZone,
  nowMs,
  onPageChange,
}: DoctorAppointmentsTabProps) {
  const { user } = useAuth();
  const [dateFilter, setDateFilter] = useState<DateFilterState>(() => ({
    kind: "upcoming",
    fromIso: new Date().toISOString(),
  }));
  const [activeModal, setActiveModal] = useState<ActiveModal>(null);
  const [statusNotice, setStatusNotice] = useState<string | null>(null);
  const [dialogError, setDialogError] = useState<string | null>(null);

  const dateBounds = (() => {
    if (dateFilter.kind === "today") {
      const today = getTodayInTimeZone(timeZone, new Date(nowMs));
      return getZonedDateRangeBounds(today, today, timeZone);
    }
    if (dateFilter.kind === "custom") {
      return getZonedDateRangeBounds(
        dateFilter.range.from,
        dateFilter.range.to,
        timeZone,
      );
    }
    return { from: dateFilter.fromIso, to: undefined };
  })();

  const appointmentsQuery = useDoctorAppointments({
    status: "CONFIRMED",
    search,
    from: dateBounds.from,
    to: dateBounds.to,
    page,
    size: PAGE_SIZE,
    sort: "startsAt,asc",
  });

  const cancelMutation = useCancelAppointment();
  const rescheduleMutation = useRescheduleAppointment();

  const handleSelectToday = () => {
    setDateFilter({ kind: "today" });
    onPageChange(0);
  };

  const handleSelectUpcoming = () => {
    setDateFilter({ kind: "upcoming", fromIso: new Date().toISOString() });
    onPageChange(0);
  };

  const handleRangeChange = (range: IsoDateRange) => {
    if (range.from && range.to) {
      setDateFilter({ kind: "custom", range });
    } else {
      setDateFilter({ kind: "upcoming", fromIso: new Date().toISOString() });
    }
    onPageChange(0);
  };

  const openModal = (
    kind: "details" | "cancel" | "reschedule",
    appointment: DoctorAppointmentItem,
  ) => {
    setDialogError(null);
    setActiveModal({ kind, appointment });
  };

  const closeModal = () => {
    setActiveModal(null);
    setDialogError(null);
  };

  const handleConfirmCancel = () => {
    if (activeModal?.kind !== "cancel") return;
    const { appointment } = activeModal;
    setDialogError(null);

    cancelMutation.mutate(appointment.id, {
      onSuccess: () => {
        const name = getPatientName(
          appointment.patientFirstName,
          appointment.patientLastName,
        );
        closeModal();
        setStatusNotice(`Appointment with ${name} was cancelled.`);
      },
      onError: (error) => {
        setDialogError(getAppointmentActionError(error, "cancel"));
      },
    });
  };

  const handleSubmitReschedule = (newSlotId: string) => {
    if (activeModal?.kind !== "reschedule") return;
    const { appointment } = activeModal;
    setDialogError(null);

    rescheduleMutation.mutate(
      { appointmentId: appointment.id, newSlotId },
      {
        onSuccess: () => {
          const name = getPatientName(
            appointment.patientFirstName,
            appointment.patientLastName,
          );
          closeModal();
          setStatusNotice(
            `Reschedule request submitted for ${name}. The original appointment remains confirmed until approved.`,
          );
        },
        onError: (error) => {
          setDialogError(getAppointmentActionError(error, "reschedule"));
        },
      },
    );
  };

  const customRangeValue: IsoDateRange =
    dateFilter.kind === "custom" ? dateFilter.range : { from: "", to: "" };

  return (
    <section
      id="appointments-panel-appointments"
      role="tabpanel"
      aria-labelledby="appointments-tab-appointments"
      className="space-y-4"
    >
      <menu
        aria-label="Filter appointments by date"
        className="flex flex-wrap items-center gap-2.5"
      >
        <li>
          <Button
            type="button"
            variant={dateFilter.kind === "today" ? "primary" : "outline"}
            size="sm"
            aria-pressed={dateFilter.kind === "today"}
            onClick={handleSelectToday}
            className={dateFilter.kind === "today" ? undefined : "bg-white"}
          >
            Today
          </Button>
        </li>

        <li>
          <Button
            type="button"
            variant={dateFilter.kind === "upcoming" ? "primary" : "outline"}
            size="sm"
            aria-pressed={dateFilter.kind === "upcoming"}
            onClick={handleSelectUpcoming}
            className={dateFilter.kind === "upcoming" ? undefined : "bg-white"}
          >
            Upcoming
          </Button>
        </li>

        <li className="w-full sm:w-64">
          <DateRangePicker
            value={customRangeValue}
            onChange={handleRangeChange}
            placeholder="Date range"
            classname={clsx(
              "rounded-full py-1.5 text-sm font-semibold",
              dateFilter.kind === "custom"
                ? "border-primary bg-primary/10 text-primary"
                : "bg-white",
            )}
          />
        </li>
      </menu>

      {statusNotice && (
        <p
          role="status"
          className="bg-status-active-bg text-status-active-text flex items-center gap-2 rounded-2xl px-4 py-3 text-sm font-medium"
        >
          <CheckCircle2 size={16} aria-hidden="true" className="shrink-0" />
          <span>{statusNotice}</span>
        </p>
      )}

      {appointmentsQuery.isPending ? (
        <DashboardCard className="border-border border">
          <Pending rows={5} label="Loading appointments" className="p-0" />
        </DashboardCard>
      ) : appointmentsQuery.isError ? (
        <DashboardCard className="border-border flex flex-col items-center justify-center gap-3 border py-12 text-center">
          <span
            aria-hidden="true"
            className="bg-status-severe-bg text-status-severe-text inline-flex h-11 w-11 items-center justify-center rounded-2xl"
          >
            <AlertCircle size={20} />
          </span>
          <p role="alert" className="font-heading text-ink text-sm font-bold">
            Couldn&apos;t load appointments.
          </p>
          <Button
            type="button"
            size="sm"
            disabled={appointmentsQuery.isFetching}
            onClick={() => void appointmentsQuery.refetch()}
          >
            {appointmentsQuery.isFetching ? "Loading..." : "Retry"}
          </Button>
        </DashboardCard>
      ) : appointmentsQuery.data.appointments.length === 0 ? (
        <DashboardCard className="border-border flex flex-col items-center justify-center gap-3 border py-16 text-center">
          <span
            aria-hidden="true"
            className="bg-primary/10 text-primary inline-flex h-12 w-12 items-center justify-center rounded-2xl"
          >
            <CalendarDays size={22} />
          </span>
          <h2 className="font-heading text-ink text-base font-bold">
            No appointments found
          </h2>
          <p className="text-ink/60 max-w-sm text-sm">
            {search
              ? "Try adjusting your patient search or date filter."
              : "Confirmed appointments matching your selected date filter will appear here."}
          </p>
        </DashboardCard>
      ) : (
        <>
          <DoctorAppointmentsTable
            appointments={appointmentsQuery.data.appointments}
            timeZone={timeZone}
            nowMs={nowMs}
            showConfirmedActions
            isBusy={appointmentsQuery.isFetching}
            onViewDetails={(item) => openModal("details", item)}
            onReschedule={(item) => openModal("reschedule", item)}
            onCancel={(item) => openModal("cancel", item)}
          />

          <AppointmentPagination
            page={appointmentsQuery.data.page}
            size={appointmentsQuery.data.size}
            totalElements={appointmentsQuery.data.totalElements}
            totalPages={appointmentsQuery.data.totalPages}
            itemLabel={{ singular: "appointment", plural: "appointments" }}
            disabled={appointmentsQuery.isFetching}
            onPageChange={onPageChange}
          />
        </>
      )}

      {activeModal?.kind === "details" && (
        <AppointmentDetailsDialog
          open
          onClose={closeModal}
          personLabel="Patient"
          personFirstName={activeModal.appointment.patientFirstName}
          personLastName={activeModal.appointment.patientLastName}
          personProfilePictureId={
            activeModal.appointment.patientProfilePictureId
          }
          startsAt={activeModal.appointment.startsAt}
          endsAt={activeModal.appointment.endsAt}
          mode={activeModal.appointment.mode}
          status={activeModal.appointment.status}
          timeZone={timeZone}
          actions={
            activeModal.appointment.status === "CONFIRMED" ? (
              <>
                <Button
                  type="button"
                  variant="outline"
                  size="sm"
                  disabled={
                    new Date(activeModal.appointment.startsAt).getTime() <=
                    nowMs
                  }
                  onClick={() =>
                    openModal("reschedule", activeModal.appointment)
                  }
                >
                  Reschedule
                </Button>
                <Button
                  type="button"
                  variant="dangerSoft"
                  size="sm"
                  onClick={() => openModal("cancel", activeModal.appointment)}
                >
                  Cancel appointment
                </Button>
              </>
            ) : undefined
          }
        />
      )}

      {activeModal?.kind === "cancel" && (
        <CancelAppointmentDialog
          open
          onClose={closeModal}
          personName={getPatientName(
            activeModal.appointment.patientFirstName,
            activeModal.appointment.patientLastName,
          )}
          dateLabel={formatAppointmentDate(
            activeModal.appointment.startsAt,
            timeZone,
          )}
          timeLabel={formatAppointmentTimeRange(
            activeModal.appointment.startsAt,
            activeModal.appointment.endsAt,
            timeZone,
          )}
          isPending={cancelMutation.isPending}
          errorMessage={dialogError}
          onConfirm={handleConfirmCancel}
        />
      )}

      {activeModal?.kind === "reschedule" && user?.id && (
        <RescheduleAppointmentDialog
          key={activeModal.appointment.id}
          open
          onClose={closeModal}
          doctorId={user.id}
          currentSlotId={activeModal.appointment.slotId}
          personName={getPatientName(
            activeModal.appointment.patientFirstName,
            activeModal.appointment.patientLastName,
          )}
          currentDateLabel={formatAppointmentDate(
            activeModal.appointment.startsAt,
            timeZone,
          )}
          currentTimeLabel={formatAppointmentTimeRange(
            activeModal.appointment.startsAt,
            activeModal.appointment.endsAt,
            timeZone,
          )}
          timeZone={timeZone}
          isPending={rescheduleMutation.isPending}
          errorMessage={dialogError}
          onSubmit={handleSubmitReschedule}
        />
      )}
    </section>
  );
}
