import {
  ArrowLeft,
  ArrowRight,
  CalendarDays,
  Clock3,
  Hourglass,
  RefreshCw,
} from "lucide-react";
import type {
  DashboardAppointmentRequest,
  PendingRequestData,
} from "../../pages/patient/PatientDashboardTypes";
import DoctorAvatar from "./DoctorAvatar";
import { useState } from "react";
import Button from "../ui/Button";

type PendingRequestsCardProps = {
  data: PendingRequestData;
};

const statusLabels: Record<DashboardAppointmentRequest["status"], string> = {
  PENDING_APPROVAL: "Awaiting approval",
  ALTERNATIVE_PROPOSED: "Alternative proposed",
  APPROVED: "Approved",
  REJECTED: "Rejected",
  EXPIRED: "Expired",
  CANCELLED: "Cancelled",
};

export default function PendingRequestsCard({
  data,
}: PendingRequestsCardProps) {
  const [activeIndex, setActiveIndex] = useState(0);

  const { pendingRequestCount, pendingRequests } = data;
  const lastIndex = Math.max(0, pendingRequests.length - 1);
  const showedIndex = Math.min(lastIndex, activeIndex);

  return (
    <section className="min-w-0" aria-label="Pending appointment requests">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h4 className="font-heading text-base">Pending requests</h4>
        <span className="bg-status-pending-bg text-status-pending-text rounded-full px-3 py-1 text-xs font-medium">
          {pendingRequestCount} pending
        </span>
      </div>
      {pendingRequests.length === 0 ? (
        <p className="mt-3 text-sm text-gray-500">
          You have no pending appointment requests.
        </p>
      ) : (
        <>
          <ul className="mt-4 space-y-4">
            {pendingRequests
              .slice(showedIndex, showedIndex + 1)
              .map((request) => {
                const [reqStartDate, reqStartTime] =
                  request.requestedSlot.startsAt.split("T");
                const [reqEndDate, reqEndTime] =
                  request.requestedSlot.endsAt.split("T");
                const [reqYear, reqMonth, reqDay] = reqStartDate.split("-");
                const [reqEndYear, reqEndMonth, reqEndDay] =
                  reqEndDate.split("-");

                const [expDate, expTime] = request.expiresAt.split("T");
                const [expYear, expMonth, expDay] = expDate.split("-");

                const [altStartDate, altStartTime] =
                  request.alternativeSlot?.startsAt.split("T") ?? ["", ""];
                const [altEndDate, altEndTime] =
                  request.alternativeSlot?.endsAt.split("T") ?? ["", ""];
                const [altYear, altMonth, altDay] = altStartDate.split("-");
                const [altEndYear, altEndMonth, altEndDay] =
                  altEndDate.split("-");

                return (
                  <li
                    key={request.requestId}
                    className="rounded-2xl border border-amber-200/70 bg-amber-50/60 p-5 sm:p-6"
                  >
                    <div className="flex items-center gap-4 border-b border-amber-200/60 pb-5">
                      <DoctorAvatar doctor={request.doctor} />
                      <div className="min-w-0">
                        <p className="font-heading text-ink text-lg font-semibold">
                          {request.doctor
                            ? `Dr. ${request.doctor.firstName} ${request.doctor.lastName}`
                            : "Doctor details unavailable"}
                        </p>
                        {request.doctor?.specialtyName && (
                          <p className="text-sm text-gray-500">
                            {request.doctor.specialtyName}
                          </p>
                        )}
                      </div>
                    </div>

                    <div className="mt-4 flex flex-wrap items-center gap-2">
                      <span className="text-status-pending-text bg-status-pending-bg inline-flex items-center gap-1.5 rounded-full px-3 py-1.5 text-xs font-semibold">
                        <Hourglass className="h-3.5 w-3.5" aria-hidden="true" />
                        {statusLabels[request.status]}
                      </span>
                      <span className="text-ink/65 inline-flex items-center gap-1.5 text-xs">
                        {request.type === "RESCHEDULE" && (
                          <RefreshCw
                            className="h-3.5 w-3.5"
                            aria-hidden="true"
                          />
                        )}
                        {request.type === "RESCHEDULE"
                          ? "Reschedule request"
                          : "New booking"}
                      </span>
                    </div>

                    <div className="mt-4 space-y-3">
                      <div className="rounded-xl bg-white/60 p-3">
                        <div className="flex flex-wrap items-center justify-between gap-3">
                          <p className="text-ink/65 text-xs font-semibold">
                            Requested time
                          </p>
                          <span className="text-ink/60 text-xs">
                            {request.requestedSlot.mode === "ONLINE"
                              ? "Online"
                              : "In person"}
                          </span>
                        </div>
                        <div className="text-ink mt-2 flex flex-wrap items-center gap-x-4 gap-y-2 text-sm">
                          <span className="inline-flex items-center gap-2">
                            <CalendarDays
                              className="text-status-pending-text h-3.5 w-3.5"
                              aria-hidden="true"
                            />
                            {reqDay}/{reqMonth}/{reqYear}
                          </span>
                          <span className="inline-flex items-center gap-2 tabular-nums">
                            <Clock3
                              className="text-status-pending-text h-3.5 w-3.5"
                              aria-hidden="true"
                            />
                            {reqStartTime.slice(0, 5)}–{reqEndTime.slice(0, 5)}
                          </span>
                        </div>
                        {reqStartDate !== reqEndDate && (
                          <p className="text-ink/60 mt-1 text-xs">
                            Ends {reqEndDay}/{reqEndMonth}/{reqEndYear}
                          </p>
                        )}
                      </div>

                      {request.status === "ALTERNATIVE_PROPOSED" &&
                        (request.alternativeSlot ? (
                          <div className="rounded-xl border border-amber-200 bg-white p-3">
                            <div className="flex flex-wrap items-center justify-between gap-3">
                              <p className="text-status-pending-text text-xs font-semibold">
                                Proposed alternative
                              </p>
                              <span className="text-ink/60 text-xs">
                                {request.alternativeSlot.mode === "ONLINE"
                                  ? "Online"
                                  : "In person"}
                              </span>
                            </div>
                            <div className="text-ink mt-2 flex flex-wrap items-center gap-x-4 gap-y-2 text-sm">
                              <span className="inline-flex items-center gap-2">
                                <CalendarDays
                                  className="text-status-pending-text h-3.5 w-3.5"
                                  aria-hidden="true"
                                />
                                {altDay}/{altMonth}/{altYear}
                              </span>
                              <span className="inline-flex items-center gap-2 tabular-nums">
                                <Clock3
                                  className="text-status-pending-text h-3.5 w-3.5"
                                  aria-hidden="true"
                                />
                                {altStartTime.slice(0, 5)}–
                                {altEndTime.slice(0, 5)}
                              </span>
                            </div>
                            {altStartDate !== altEndDate && (
                              <p className="text-ink/60 mt-1 text-xs">
                                Ends {altEndDay}/{altEndMonth}/{altEndYear}
                              </p>
                            )}
                          </div>
                        ) : (
                          <p className="text-status-pending-text text-sm">
                            Alternative time details unavailable.
                          </p>
                        ))}
                    </div>

                    {request.type === "RESCHEDULE" && (
                      <p className="text-ink/65 mt-3 text-xs leading-relaxed">
                        Your original appointment remains confirmed until the
                        reschedule is approved.
                      </p>
                    )}
                    <div className="text-status-pending-text mt-4 flex items-start gap-2 border-t border-amber-200/60 pt-4 text-xs">
                      <Clock3
                        className="mt-0.5 h-3.5 w-3.5 shrink-0"
                        aria-hidden="true"
                      />
                      <p>
                        Request expires {expDay}/{expMonth}/{expYear} at{" "}
                        {expTime.slice(0, 5)}
                      </p>
                    </div>
                  </li>
                );
              })}
          </ul>
          {pendingRequests.length > 1 && (
            <div className="mt-5 flex items-center justify-end gap-4">
              <Button
                variant="secondary"
                className="h-11 w-11 border border-amber-200 p-0 hover:bg-amber-50"
                type="button"
                size="sm"
                disabled={showedIndex === 0}
                onClick={() => setActiveIndex(showedIndex - 1)}
                aria-label="Previous Request"
              >
                <ArrowLeft className="text-status-pending-text h-4 w-4 shrink-0" />
              </Button>
              <span
                className="text-ink/60 min-w-12 text-center text-xs font-medium"
                aria-live="polite"
              >
                {showedIndex + 1} of {pendingRequests.length}
              </span>
              <Button
                variant="secondary"
                className="h-11 w-11 border border-amber-200 p-0 hover:bg-amber-50"
                type="button"
                size="sm"
                disabled={showedIndex === lastIndex}
                onClick={() => setActiveIndex(showedIndex + 1)}
                aria-label="Next Request"
              >
                <ArrowRight className="text-status-pending-text h-4 w-4 shrink-0" />
              </Button>
            </div>
          )}
        </>
      )}
    </section>
  );
}
