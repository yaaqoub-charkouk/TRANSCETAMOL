import clsx from "clsx";
import { Check, Clock, X } from "lucide-react";
import type { PendingAppointmentRequestItem } from "../../../../types/appointment";
import {
  formatAppointmentDate,
  formatAppointmentDateTime,
  formatAppointmentTimeRange,
} from "../../../../utils/appointmentTime";
import { formatFullName } from "../../../../utils/formatDisplay";
import ConsultationModeLabel from "../../../cards/ConsultationModeLabel";
import DashboardCard from "../../../cards/DashboardCard";
import Button from "../../../ui/Button";
import {
  AppointmentRequestStatusBadge,
  AppointmentRequestTypeBadge,
} from "../../appointments/AppointmentStatusBadge";
import PersonAvatar from "../../appointments/PersonAvatar";

export interface DoctorRequestsListProps {
  requests: PendingAppointmentRequestItem[];
  timeZone: string;
  nowMs: number;
  approvingId: string | null;
  rejectingId: string | null;
  isBusy?: boolean;
  onApprove: (request: PendingAppointmentRequestItem) => void;
  onReject: (request: PendingAppointmentRequestItem) => void;
}

export default function DoctorRequestsList({
  requests,
  timeZone,
  nowMs,
  approvingId,
  rejectingId,
  isBusy = false,
  onApprove,
  onReject,
}: DoctorRequestsListProps) {
  return (
    <div className="space-y-4">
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
              <th className="px-4 py-3.5">Requested slot</th>
              <th className="px-4 py-3.5">Mode</th>
              <th className="px-4 py-3.5">Type</th>
              <th className="px-4 py-3.5">Status</th>
              <th className="rounded-tr-3xl px-6 py-3.5 text-right">Actions</th>
            </tr>
          </thead>
          <tbody className="divide-border divide-y">
            {requests.map((request) => {
              const name = formatFullName(
                request.patientFirstName,
                request.patientLastName,
                "Unnamed patient",
              );
              const dateLabel = formatAppointmentDate(
                request.requestedStart,
                timeZone,
              );
              const timeLabel = formatAppointmentTimeRange(
                request.requestedStart,
                request.requestedEnd,
                timeZone,
              );
              const expiresLabel = formatAppointmentDateTime(
                request.expiresAt,
                timeZone,
              );
              const isExpired = new Date(request.expiresAt).getTime() <= nowMs;
              const isApproving = approvingId === request.requestId;
              const isRejecting = rejectingId === request.requestId;
              const isRowMutating = isApproving || isRejecting;
              const canApprove =
                request.status === "PENDING_APPROVAL" && !isExpired;
              const canReject =
                request.status === "PENDING_APPROVAL" ||
                request.status === "ALTERNATIVE_PROPOSED";

              return (
                <tr
                  key={request.requestId}
                  className="hover:bg-canvas/40 transition-colors"
                >
                  <td className="px-6 py-4">
                    <div className="flex items-center gap-3">
                      <PersonAvatar
                        profilePictureId={request.patientProfilePictureId}
                        firstName={request.patientFirstName}
                        lastName={request.patientLastName}
                        alt={name}
                        className="h-9 w-9 text-xs"
                      />
                      <span className="font-heading text-ink truncate text-sm font-bold">
                        {name}
                      </span>
                    </div>
                  </td>

                  <td className="px-4 py-4">
                    <p className="text-ink text-sm font-semibold whitespace-nowrap">
                      {dateLabel}
                    </p>
                    <p className="text-ink/65 text-xs whitespace-nowrap">
                      {timeLabel}
                    </p>
                    {request.alternativeStart && request.alternativeEnd && (
                      <p className="text-ink/55 mt-0.5 text-xs whitespace-nowrap">
                        Alternative:{" "}
                        {formatAppointmentDate(
                          request.alternativeStart,
                          timeZone,
                        )}
                        ,{" "}
                        {formatAppointmentTimeRange(
                          request.alternativeStart,
                          request.alternativeEnd,
                          timeZone,
                        )}
                      </p>
                    )}
                  </td>

                  <td className="text-ink/75 px-4 py-4 text-sm whitespace-nowrap">
                    <ConsultationModeLabel mode={request.mode} />
                  </td>

                  <td className="px-4 py-4 whitespace-nowrap">
                    <AppointmentRequestTypeBadge type={request.type} />
                  </td>

                  <td className="px-4 py-4">
                    <div className="space-y-1">
                      <AppointmentRequestStatusBadge status={request.status} />
                      <p
                        className={clsx(
                          "flex items-center gap-1 text-xs whitespace-nowrap",
                          isExpired ? "text-red-600" : "text-ink/55",
                        )}
                      >
                        <Clock size={12} aria-hidden="true" />
                        {isExpired ? "Expired" : "Expires"} {expiresLabel}
                      </p>
                    </div>
                  </td>

                  <td className="px-6 py-4">
                    <div className="flex items-center justify-end gap-2">
                      {canApprove && (
                        <Button
                          type="button"
                          variant="primary"
                          size="xs"
                          disabled={isRowMutating}
                          onClick={() => onApprove(request)}
                          className="gap-1 py-1.5"
                        >
                          <Check size={14} aria-hidden="true" />
                          {isApproving ? "Approving..." : "Approve"}
                        </Button>
                      )}

                      {canReject && (
                        <Button
                          type="button"
                          variant="dangerSoft"
                          size="xs"
                          disabled={isRowMutating}
                          onClick={() => onReject(request)}
                          className="gap-1 py-1.5"
                        >
                          <X size={14} aria-hidden="true" />
                          {isRejecting ? "Rejecting..." : "Reject"}
                        </Button>
                      )}
                    </div>
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </DashboardCard>

      <div className={clsx("space-y-3 lg:hidden", isBusy && "opacity-70")}>
        {requests.map((request) => {
          const name = formatFullName(
            request.patientFirstName,
            request.patientLastName,
            "Unnamed patient",
          );
          const dateLabel = formatAppointmentDate(
            request.requestedStart,
            timeZone,
          );
          const timeLabel = formatAppointmentTimeRange(
            request.requestedStart,
            request.requestedEnd,
            timeZone,
          );
          const expiresLabel = formatAppointmentDateTime(
            request.expiresAt,
            timeZone,
          );
          const isExpired = new Date(request.expiresAt).getTime() <= nowMs;
          const isApproving = approvingId === request.requestId;
          const isRejecting = rejectingId === request.requestId;
          const isRowMutating = isApproving || isRejecting;
          const canApprove =
            request.status === "PENDING_APPROVAL" && !isExpired;
          const canReject =
            request.status === "PENDING_APPROVAL" ||
            request.status === "ALTERNATIVE_PROPOSED";

          return (
            <DashboardCard
              key={request.requestId}
              className="border-border space-y-3.5 border p-4"
            >
              <div className="flex items-start justify-between gap-3">
                <div className="flex min-w-0 items-center gap-3">
                  <PersonAvatar
                    profilePictureId={request.patientProfilePictureId}
                    firstName={request.patientFirstName}
                    lastName={request.patientLastName}
                    alt={name}
                    className="h-10 w-10 text-sm"
                  />
                  <div className="min-w-0">
                    <h2 className="font-heading text-ink truncate text-sm font-bold">
                      {name}
                    </h2>
                    <p className="text-ink/60 text-xs">
                      {dateLabel}, {timeLabel}
                    </p>
                  </div>
                </div>
                <AppointmentRequestTypeBadge
                  type={request.type}
                  className="shrink-0"
                />
              </div>

              <div className="flex flex-wrap items-center gap-2 text-xs">
                <ConsultationModeLabel mode={request.mode} />
                <AppointmentRequestStatusBadge status={request.status} />
              </div>

              {request.alternativeStart && request.alternativeEnd && (
                <p className="text-ink/60 text-xs">
                  Alternative:{" "}
                  {formatAppointmentDate(request.alternativeStart, timeZone)},{" "}
                  {formatAppointmentTimeRange(
                    request.alternativeStart,
                    request.alternativeEnd,
                    timeZone,
                  )}
                </p>
              )}

              <p
                className={clsx(
                  "flex items-center gap-1 text-xs",
                  isExpired ? "text-red-600" : "text-ink/55",
                )}
              >
                <Clock size={12} aria-hidden="true" />
                {isExpired ? "Expired" : "Expires"} {expiresLabel}
              </p>

              {(canApprove || canReject) && (
                <div className="flex flex-wrap items-center gap-2 pt-1">
                  {canApprove && (
                    <Button
                      type="button"
                      variant="primary"
                      size="sm"
                      disabled={isRowMutating}
                      onClick={() => onApprove(request)}
                      className="gap-1.5"
                    >
                      <Check size={14} aria-hidden="true" />
                      {isApproving ? "Approving..." : "Approve"}
                    </Button>
                  )}

                  {canReject && (
                    <Button
                      type="button"
                      variant="dangerSoft"
                      size="sm"
                      disabled={isRowMutating}
                      onClick={() => onReject(request)}
                      className="gap-1.5"
                    >
                      <X size={14} aria-hidden="true" />
                      {isRejecting ? "Rejecting..." : "Reject"}
                    </Button>
                  )}
                </div>
              )}
            </DashboardCard>
          );
        })}
      </div>
    </div>
  );
}
