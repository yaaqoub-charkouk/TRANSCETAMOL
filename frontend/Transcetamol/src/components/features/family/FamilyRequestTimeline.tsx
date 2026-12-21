import clsx from "clsx";
import { Plus, ShieldCheck } from "lucide-react";
import type {
  FamilyRequest,
  FamilyRequestStatus,
  ResponsibleChild,
} from "../../../types/family";
import { formatDashboardDate, formatLabel } from "../../../utils/formatDisplay";
import DashboardCard from "../../cards/DashboardCard";
import Button from "../../ui/Button";
import { formatChildName } from "./formatChildName";

const statusConfig: Record<
  FamilyRequestStatus,
  { label: string; pillClass: string; dotClass: string }
> = {
  PENDING: {
    label: "Pending",
    pillClass: "bg-status-pending-bg text-status-pending-text",
    dotClass: "bg-amber-500",
  },
  APPROVING: {
    label: "Being applied",
    pillClass: "bg-status-pending-bg text-status-pending-text",
    dotClass: "bg-amber-500",
  },
  APPROVED: {
    label: "Approved",
    pillClass: "bg-primary/10 text-primary",
    dotClass: "bg-primary",
  },
  REJECTED: {
    label: "Rejected",
    pillClass: "bg-status-severe-bg text-status-severe-text",
    dotClass: "bg-red-500",
  },
};

function getRequestTitle(
  request: FamilyRequest,
  childrenById: Map<string, ResponsibleChild>,
): string {
  if (request.type === "ADD_CHILD") {
    return `Add ${formatChildName(request.firstName, request.lastName)}`;
  }

  const matchedChild = request.childId
    ? childrenById.get(request.childId)
    : undefined;
  if (matchedChild) {
    return `Remove link · ${formatChildName(
      matchedChild.patientFirstName,
      matchedChild.patientLastName,
    )}`;
  }
  return "Remove family link";
}

export interface FamilyRequestTimelineProps {
  requests: FamilyRequest[];
  childrenList: ResponsibleChild[];
  onAddChild?: () => void;
}

export default function FamilyRequestTimeline({
  requests,
  childrenList,
  onAddChild,
}: FamilyRequestTimelineProps) {
  if (requests.length === 0) {
    return (
      <DashboardCard className="flex flex-col items-center justify-center gap-3 py-14 text-center">
        <div className="bg-primary/10 text-primary flex h-12 w-12 items-center justify-center rounded-2xl">
          <ShieldCheck size={22} aria-hidden="true" />
        </div>
        <h2 className="font-heading text-ink text-base font-bold">
          No requests yet
        </h2>
        <p className="text-ink/60 max-w-sm text-sm">
          When you submit a request to add a child or remove a family link, you
          can track its review status here.
        </p>
        <Button
          type="button"
          variant="primary"
          size="sm"
          disabled={!onAddChild}
          onClick={onAddChild}
          className="mt-1 gap-2"
        >
          <Plus size={16} aria-hidden="true" />
          Add a child
        </Button>
      </DashboardCard>
    );
  }

  const childrenById = new Map(
    childrenList.map((child) => [child.patientId, child]),
  );

  return (
    <DashboardCard className="border-border space-y-6 border p-6">
      <ol className="relative space-y-6">
        {requests.map((request, index) => {
          const status = statusConfig[request.status];
          const title = getRequestTitle(request, childrenById);
          const isLast = index === requests.length - 1;
          const dateText = request.decidedAt
            ? `Submitted ${formatDashboardDate(request.submittedAt)} · Decided ${formatDashboardDate(request.decidedAt)}`
            : `Submitted ${formatDashboardDate(request.submittedAt)}`;

          return (
            <li key={request.id} className="relative flex gap-4">
              <div className="flex flex-col items-center pt-1.5">
                <span
                  aria-hidden="true"
                  className={clsx(
                    "h-2.5 w-2.5 shrink-0 rounded-full",
                    status.dotClass,
                  )}
                />
                {!isLast && (
                  <span
                    aria-hidden="true"
                    className="bg-border mt-2 w-px flex-1"
                  />
                )}
              </div>

              <div
                className={clsx(
                  "min-w-0 flex-1 space-y-1.5",
                  !isLast && "pb-2",
                )}
              >
                <div className="flex flex-wrap items-center justify-between gap-2">
                  <h3 className="font-heading text-ink text-sm font-bold sm:text-base">
                    {title}
                  </h3>
                  <span
                    className={clsx(
                      "rounded-full px-2.5 py-0.5 text-xs font-semibold",
                      status.pillClass,
                    )}
                  >
                    {status.label}
                  </span>
                </div>

                <p className="text-ink/55 text-xs">
                  {dateText}
                  {request.type === "ADD_CHILD" && request.relationship
                    ? ` · ${formatLabel(request.relationship)}`
                    : ""}
                </p>

                {request.type === "REMOVE_LINK" && request.reason && (
                  <p className="text-ink/75 text-xs leading-relaxed wrap-break-word">
                    Reason: {request.reason}
                  </p>
                )}

                {request.status === "REJECTED" && request.rejectionReason && (
                  <p className="bg-status-severe-bg/60 text-status-severe-text rounded-xl px-3 py-2 text-xs leading-relaxed wrap-break-word">
                    {request.rejectionReason}
                  </p>
                )}
              </div>
            </li>
          );
        })}
      </ol>

      <div className="border-border text-ink/60 flex items-center gap-2 border-t pt-4 text-xs">
        <ShieldCheck
          size={15}
          aria-hidden="true"
          className="text-primary shrink-0"
        />
        <span>
          Every request is reviewed by an administrator with your proof
          document.
        </span>
      </div>
    </DashboardCard>
  );
}
