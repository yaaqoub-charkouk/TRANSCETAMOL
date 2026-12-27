import { Pencil, Trash2 } from "lucide-react";
import type { PrescriptionItemResponse } from "../../../../../types/medical";
import Button from "../../../../ui/Button";
import { PRESCRIPTION_TYPE_CONFIG } from "./prescriptionItemConfig";

export interface PrescriptionItemRowProps {
  item: PrescriptionItemResponse;
  editable: boolean;
  onEdit?: (item: PrescriptionItemResponse) => void;
  onDelete?: (item: PrescriptionItemResponse) => void;
}

export default function PrescriptionItemRow({
  item,
  editable,
  onEdit,
  onDelete,
}: PrescriptionItemRowProps) {
  const dosageDisplay = [item.dosage, item.dosageUnit]
    .filter(Boolean)
    .join(" ");
  const metaParts = [
    dosageDisplay,
    item.frequency,
    item.duration,
    item.route,
    item.quantity !== null ? `Qty: ${item.quantity}` : null,
    item.priority !== null ? `Priority: ${item.priority}` : null,
  ].filter(Boolean);

  return (
    <li className="bg-canvas border-border flex flex-wrap items-start justify-between gap-3 rounded-2xl border p-4">
      <div className="min-w-0 flex-1 space-y-1.5">
        <div className="flex flex-wrap items-center gap-2">
          <span className="bg-secondary text-primary rounded-full px-2.5 py-0.5 text-xs font-semibold">
            {PRESCRIPTION_TYPE_CONFIG[item.type].label}
          </span>
          <h3 className="font-heading text-ink text-sm font-bold">
            {item.label}
          </h3>
        </div>

        {metaParts.length > 0 && (
          <p className="text-ink/75 text-xs font-medium">
            {metaParts.join(" · ")}
          </p>
        )}

        {item.details && (
          <p className="text-ink/70 text-xs wrap-break-word whitespace-pre-line">
            {item.details}
          </p>
        )}

        {item.instructions && (
          <p className="text-ink/60 text-xs wrap-break-word whitespace-pre-line">
            Instructions: {item.instructions}
          </p>
        )}
      </div>

      {editable && onEdit && onDelete && (
        <div className="flex shrink-0 items-center gap-1.5">
          <Button
            type="button"
            variant="ghost"
            size="xs"
            aria-label={`Edit ${item.label}`}
            onClick={() => onEdit(item)}
            className="h-8 w-8 p-0"
          >
            <Pencil size={15} aria-hidden="true" />
          </Button>
          <Button
            type="button"
            variant="dangerSoft"
            size="xs"
            aria-label={`Delete ${item.label}`}
            onClick={() => onDelete(item)}
            className="h-8 w-8 p-0"
          >
            <Trash2 size={15} aria-hidden="true" />
          </Button>
        </div>
      )}
    </li>
  );
}
