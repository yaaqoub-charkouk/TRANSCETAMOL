import type { PrescriptionDetailsResponse } from "../../../../../types/medical";
import {
  formatDashboardDate,
  formatLabel,
} from "../../../../../utils/formatDisplay";
import Dialog from "../../../../ui/Dialog";
import PrescriptionItemRow from "./PrescriptionItemRow";

export interface PrescriptionPreviewDialogProps {
  open: boolean;
  onClose: () => void;
  patientName: string;
  doctorName: string;
  prescription: PrescriptionDetailsResponse;
}

export default function PrescriptionPreviewDialog({
  open,
  onClose,
  patientName,
  doctorName,
  prescription,
}: PrescriptionPreviewDialogProps) {
  return (
    <Dialog
      open={open}
      onClose={onClose}
      title="Prescription preview"
      description={`${formatLabel(prescription.status)} · ${patientName}`}
      size="2xl"
    >
      <div className="space-y-5">
        <div className="bg-canvas border-border grid grid-cols-1 gap-3 rounded-2xl border p-4 text-sm sm:grid-cols-3">
          <div>
            <p className="text-ink/55 text-xs font-semibold uppercase">
              Patient
            </p>
            <p className="text-ink mt-0.5 font-semibold">{patientName}</p>
          </div>
          <div>
            <p className="text-ink/55 text-xs font-semibold uppercase">
              Prescriber
            </p>
            <p className="text-ink mt-0.5 font-semibold">{doctorName}</p>
          </div>
          <div>
            <p className="text-ink/55 text-xs font-semibold uppercase">
              Valid until
            </p>
            <p className="text-ink mt-0.5 font-semibold">
              {prescription.validUntil
                ? formatDashboardDate(prescription.validUntil)
                : "Not specified"}
            </p>
          </div>
        </div>

        {prescription.generalInstructions && (
          <div className="bg-canvas border-border rounded-2xl border p-4">
            <p className="text-ink/55 text-xs font-semibold uppercase">
              General instructions
            </p>
            <p className="text-ink mt-1 text-sm wrap-break-word whitespace-pre-line">
              {prescription.generalInstructions}
            </p>
          </div>
        )}

        <div className="space-y-2.5">
          <p className="text-ink/55 text-xs font-semibold uppercase">
            Items ({prescription.items.length})
          </p>
          {prescription.items.length > 0 ? (
            <ul className="space-y-2.5">
              {prescription.items.map((item) => (
                <PrescriptionItemRow
                  key={item.id}
                  item={item}
                  editable={false}
                />
              ))}
            </ul>
          ) : (
            <p className="text-ink/55 text-sm">No items added yet.</p>
          )}
        </div>
      </div>
    </Dialog>
  );
}
