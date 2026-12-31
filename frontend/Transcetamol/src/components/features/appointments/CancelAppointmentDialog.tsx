import { AlertCircle } from "lucide-react";
import Button from "../../ui/Button";
import Dialog from "../../ui/Dialog";

export interface CancelAppointmentDialogProps {
  open: boolean;
  onClose: () => void;
  personName: string;
  dateLabel: string;
  timeLabel: string;
  isPending: boolean;
  errorMessage?: string | null;
  onConfirm: () => void;
}

export default function CancelAppointmentDialog({
  open,
  onClose,
  personName,
  dateLabel,
  timeLabel,
  isPending,
  errorMessage,
  onConfirm,
}: CancelAppointmentDialogProps) {
  return (
    <Dialog
      open={open}
      onClose={onClose}
      preventClose={isPending}
      title="Cancel appointment"
      description="This will release the time slot and mark the appointment as cancelled."
      size="md"
    >
      <div className="space-y-4">
        <div className="border-border bg-canvas/60 rounded-2xl border p-4 text-sm">
          <p className="font-heading text-ink font-bold">{personName}</p>
          <p className="text-ink/65 mt-1 text-xs">
            {dateLabel}, {timeLabel}
          </p>
        </div>

        {errorMessage && (
          <div
            role="alert"
            className="bg-status-severe-bg text-status-severe-text flex items-start gap-2 rounded-2xl px-4 py-3 text-xs font-medium"
          >
            <AlertCircle
              size={15}
              aria-hidden="true"
              className="mt-0.5 shrink-0"
            />
            <span>{errorMessage}</span>
          </div>
        )}

        <div className="flex flex-wrap items-center justify-end gap-2.5 pt-2">
          <Button
            type="button"
            variant="outline"
            size="sm"
            disabled={isPending}
            onClick={onClose}
          >
            Keep appointment
          </Button>
          <Button
            type="button"
            variant="danger"
            size="sm"
            disabled={isPending}
            onClick={onConfirm}
          >
            {isPending ? "Cancelling..." : "Cancel appointment"}
          </Button>
        </div>
      </div>
    </Dialog>
  );
}
