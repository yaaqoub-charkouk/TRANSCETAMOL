import type { AllergyResponse } from "../../types/medical";
import { formatLabel } from "../../utils/formatDisplay";

const severityStyles = {
  MILD: "bg-gray-100 text-gray-700",
  MODERATE: "bg-amber-50 text-amber-800",
  SEVERE: "bg-red-50 text-red-600",
} satisfies Record<AllergyResponse["severity"], string>;

export default function AllergySeverityBadge({
  severity,
}: {
  severity: AllergyResponse["severity"];
}) {
  return (
    <span
      className={`shrink-0 rounded-full px-3 py-1 text-xs font-semibold ${severityStyles[severity]}`}
    >
      {formatLabel(severity)}
    </span>
  );
}
