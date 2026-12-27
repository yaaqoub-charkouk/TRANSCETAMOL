import clsx from "clsx";
import { Pencil, Trash2 } from "lucide-react";
import type { DiagnosisResponse } from "../../../../types/medical";
import { formatLabel } from "../../../../utils/formatDisplay";
import Button from "../../../ui/Button";

const statusBadgeStyles: Record<DiagnosisResponse["status"], string> = {
  CONFIRMED: "bg-status-active-bg text-status-active-text",
  SUSPECTED: "bg-status-pending-bg text-status-pending-text",
  RULED_OUT: "bg-stone-100 text-ink/60",
};

const severityBadgeStyles: Record<
  NonNullable<DiagnosisResponse["severity"]>,
  string
> = {
  MILD: "bg-stone-100 text-ink/70",
  MODERATE: "bg-amber-50 text-amber-800",
  SEVERE: "bg-red-50 text-red-700",
};

export interface DiagnosisItemCardProps {
  diagnosis: DiagnosisResponse;
  onEdit: (diagnosis: DiagnosisResponse) => void;
  onDelete: (diagnosis: DiagnosisResponse) => void;
}

export default function DiagnosisItemCard({
  diagnosis,
  onEdit,
  onDelete,
}: DiagnosisItemCardProps) {
  return (
    <li className="bg-canvas border-border flex flex-wrap items-start justify-between gap-3 rounded-2xl border p-4">
      <div className="min-w-0 flex-1 space-y-1.5">
        <div className="flex flex-wrap items-center gap-2">
          {diagnosis.code && (
            <span className="border-border text-ink/75 rounded-lg border bg-white px-2 py-0.5 font-mono text-xs font-semibold">
              {diagnosis.code}
            </span>
          )}
          <h3 className="font-heading text-ink text-sm font-bold">
            {diagnosis.label}
          </h3>
          {diagnosis.primary && (
            <span className="bg-secondary text-primary rounded-full px-2.5 py-0.5 text-xs font-semibold">
              Primary
            </span>
          )}
          <span
            className={clsx(
              "rounded-full px-2.5 py-0.5 text-xs font-semibold",
              statusBadgeStyles[diagnosis.status],
            )}
          >
            {formatLabel(diagnosis.status)}
          </span>
          {diagnosis.severity && (
            <span
              className={clsx(
                "rounded-full px-2.5 py-0.5 text-xs font-semibold",
                severityBadgeStyles[diagnosis.severity],
              )}
            >
              {formatLabel(diagnosis.severity)}
            </span>
          )}
        </div>

        {diagnosis.description && (
          <p className="text-ink/70 text-sm wrap-break-word whitespace-pre-line">
            {diagnosis.description}
          </p>
        )}
      </div>

      <div className="flex shrink-0 items-center gap-1.5">
        <Button
          type="button"
          variant="ghost"
          size="xs"
          aria-label={`Edit ${diagnosis.label}`}
          onClick={() => onEdit(diagnosis)}
          className="h-8 w-8 p-0"
        >
          <Pencil size={15} aria-hidden="true" />
        </Button>
        <Button
          type="button"
          variant="dangerSoft"
          size="xs"
          aria-label={`Delete ${diagnosis.label}`}
          onClick={() => onDelete(diagnosis)}
          className="h-8 w-8 p-0"
        >
          <Trash2 size={15} aria-hidden="true" />
        </Button>
      </div>
    </li>
  );
}
