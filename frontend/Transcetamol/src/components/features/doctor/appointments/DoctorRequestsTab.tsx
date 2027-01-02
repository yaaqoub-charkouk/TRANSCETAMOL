import { AlertCircle, CheckCircle2, Inbox } from "lucide-react";
import { useState } from "react";
import {
  useApproveAppointmentRequest,
  useDoctorPendingRequests,
  useRejectAppointmentRequest,
} from "../../../../hooks/useDoctorAppointments";
import type { PendingAppointmentRequestItem } from "../../../../types/appointment";
import DashboardCard from "../../../cards/DashboardCard";
import Button from "../../../ui/Button";
import Pending from "../../../ui/Pending";
import AppointmentPagination from "../../appointments/AppointmentPagination";
import DoctorRequestsList from "./DoctorRequestsList";
import { getAppointmentActionError, getPatientName } from "./appointmentErrors";

const PAGE_SIZE = 10;

export interface DoctorRequestsTabProps {
  search: string;
  page: number;
  timeZone: string;
  nowMs: number;
  onPageChange: (nextPage: number) => void;
}

export default function DoctorRequestsTab({
  search,
  page,
  timeZone,
  nowMs,
  onPageChange,
}: DoctorRequestsTabProps) {
  const [feedback, setFeedback] = useState<{
    kind: "success" | "error";
    message: string;
  } | null>(null);

  const requestsQuery = useDoctorPendingRequests({
    search,
    page,
    size: PAGE_SIZE,
  });
  const approveMutation = useApproveAppointmentRequest();
  const rejectMutation = useRejectAppointmentRequest();

  const handleApprove = (request: PendingAppointmentRequestItem) => {
    setFeedback(null);
    approveMutation.mutate(request.requestId, {
      onSuccess: () => {
        const name = getPatientName(
          request.patientFirstName,
          request.patientLastName,
        );
        setFeedback({
          kind: "success",
          message: `Approved appointment request for ${name}.`,
        });
      },
      onError: (error) => {
        setFeedback({
          kind: "error",
          message: getAppointmentActionError(error, "request"),
        });
      },
    });
  };

  const handleReject = (request: PendingAppointmentRequestItem) => {
    setFeedback(null);
    rejectMutation.mutate(request.requestId, {
      onSuccess: () => {
        const name = getPatientName(
          request.patientFirstName,
          request.patientLastName,
        );
        setFeedback({
          kind: "success",
          message: `Rejected appointment request for ${name}.`,
        });
      },
      onError: (error) => {
        setFeedback({
          kind: "error",
          message: getAppointmentActionError(error, "request"),
        });
      },
    });
  };

  return (
    <section
      id="appointments-panel-requests"
      role="tabpanel"
      aria-labelledby="appointments-tab-requests"
      className="space-y-4"
    >
      {feedback && (
        <p
          role={feedback.kind === "error" ? "alert" : "status"}
          className={
            feedback.kind === "error"
              ? "bg-status-severe-bg text-status-severe-text flex items-center gap-2 rounded-2xl px-4 py-3 text-sm font-medium"
              : "bg-status-active-bg text-status-active-text flex items-center gap-2 rounded-2xl px-4 py-3 text-sm font-medium"
          }
        >
          {feedback.kind === "error" ? (
            <AlertCircle size={16} aria-hidden="true" className="shrink-0" />
          ) : (
            <CheckCircle2 size={16} aria-hidden="true" className="shrink-0" />
          )}
          <span>{feedback.message}</span>
        </p>
      )}

      {requestsQuery.isPending ? (
        <DashboardCard className="border-border border">
          <Pending
            rows={4}
            label="Loading appointment requests"
            className="p-0"
          />
        </DashboardCard>
      ) : requestsQuery.isError ? (
        <DashboardCard className="border-border flex flex-col items-center justify-center gap-3 border py-12 text-center">
          <span
            aria-hidden="true"
            className="bg-status-severe-bg text-status-severe-text inline-flex h-11 w-11 items-center justify-center rounded-2xl"
          >
            <AlertCircle size={20} />
          </span>
          <p role="alert" className="font-heading text-ink text-sm font-bold">
            Couldn&apos;t load appointment requests.
          </p>
          <Button
            type="button"
            size="sm"
            disabled={requestsQuery.isFetching}
            onClick={() => void requestsQuery.refetch()}
          >
            {requestsQuery.isFetching ? "Loading..." : "Retry"}
          </Button>
        </DashboardCard>
      ) : requestsQuery.data.requests.length === 0 ? (
        <DashboardCard className="border-border flex flex-col items-center justify-center gap-3 border py-16 text-center">
          <span
            aria-hidden="true"
            className="bg-primary/10 text-primary inline-flex h-12 w-12 items-center justify-center rounded-2xl"
          >
            <Inbox size={22} />
          </span>
          <h2 className="font-heading text-ink text-base font-bold">
            No pending requests
          </h2>
          <p className="text-ink/60 max-w-sm text-sm">
            {search
              ? "No pending requests match your search."
              : "New booking and reschedule requests waiting for review will appear here."}
          </p>
        </DashboardCard>
      ) : (
        <>
          <DoctorRequestsList
            requests={requestsQuery.data.requests}
            timeZone={timeZone}
            nowMs={nowMs}
            approvingId={
              approveMutation.isPending
                ? (approveMutation.variables ?? null)
                : null
            }
            rejectingId={
              rejectMutation.isPending
                ? (rejectMutation.variables ?? null)
                : null
            }
            isBusy={requestsQuery.isFetching}
            onApprove={handleApprove}
            onReject={handleReject}
          />

          <AppointmentPagination
            page={requestsQuery.data.page}
            size={requestsQuery.data.size}
            totalElements={requestsQuery.data.totalElements}
            totalPages={requestsQuery.data.totalPages}
            itemLabel={{ singular: "request", plural: "requests" }}
            disabled={requestsQuery.isFetching}
            onPageChange={onPageChange}
          />
        </>
      )}
    </section>
  );
}
