import { Clock } from "lucide-react";
import type { FamilyRequest } from "../../../types/family";
import { formatDashboardDate, formatLabel } from "../../../utils/formatDisplay";
import { formatChildName } from "./formatChildName";

export default function PendingChildCard({
  request,
}: {
  request: FamilyRequest;
}) {
  const displayName = formatChildName(request.firstName, request.lastName);
  const details = [
    displayName,
    request.dateOfBirth
      ? `Born ${formatDashboardDate(request.dateOfBirth)}`
      : null,
    request.relationship ? formatLabel(request.relationship) : null,
  ]
    .filter(Boolean)
    .join(" · ");

  return (
    <div className="border-border/90 flex flex-col gap-2 rounded-3xl border border-dashed bg-white/70 p-5 sm:flex-row sm:items-center sm:justify-between">
      <div className="space-y-1">
        <div className="flex flex-wrap items-center gap-2">
          <span className="bg-status-pending-bg text-status-pending-text inline-flex items-center gap-1.5 rounded-full px-2.5 py-0.5 text-xs font-semibold">
            <Clock size={12} aria-hidden="true" />
            {request.status === "APPROVING"
              ? "Being applied"
              : "Pending approval"}
          </span>
          <p className="text-ink text-sm font-semibold">{details}</p>
        </div>
        <p className="text-ink/55 text-xs">
          Appears here once an admin approves your request.
        </p>
      </div>
    </div>
  );
}
