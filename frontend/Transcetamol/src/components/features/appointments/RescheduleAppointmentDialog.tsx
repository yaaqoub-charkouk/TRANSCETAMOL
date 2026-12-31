import { AlertCircle, Info } from "lucide-react";
import { useState } from "react";
import type { AvailableSlot } from "../../../types/appointment";
import Button from "../../ui/Button";
import Dialog from "../../ui/Dialog";
import SlotSelector from "./SlotSelector";

export interface RescheduleAppointmentDialogProps {
  open: boolean;
  onClose: () => void;
  doctorId: string;
  currentSlotId: string;
  personName: string;
  currentDateLabel: string;
  currentTimeLabel: string;
  timeZone: string;
  isPending: boolean;
  errorMessage?: string | null;
  onSubmit: (newSlotId: string) => void;
}

export default function RescheduleAppointmentDialog({
  open,
  onClose,
  doctorId,
  currentSlotId,
  personName,
  currentDateLabel,
  currentTimeLabel,
  timeZone,
  isPending,
  errorMessage,
  onSubmit,
}: RescheduleAppointmentDialogProps) {
  const [selectedSlot, setSelectedSlot] = useState<AvailableSlot | null>(null);
  const [minStartMs] = useState(() => Date.now() + 60 * 60 * 1000);

  return (
    <Dialog
      open={open}
      onClose={onClose}
      preventClose={isPending}
      title="Reschedule appointment"
      description="Select a new available time slot for this appointment."
      size="xl"
    >
      <div className="flex min-h-128 flex-col space-y-5">
        <div className="border-border bg-canvas/60 rounded-2xl border p-4 text-sm">
          <p className="text-ink/50 text-xs font-medium">Current appointment</p>
          <p className="font-heading text-ink mt-0.5 font-bold">{personName}</p>
          <p className="text-ink/65 mt-0.5 text-xs">
            {currentDateLabel}, {currentTimeLabel}
          </p>
        </div>

        <div className="bg-status-pending-bg/70 text-status-pending-text flex items-start gap-2 rounded-2xl px-4 py-3 text-xs font-medium">
          <Info size={15} aria-hidden="true" className="mt-0.5 shrink-0" />
          <span>
            Rescheduling creates a request. The current appointment stays
            confirmed until the request is approved.
          </span>
        </div>

        <SlotSelector
          doctorId={doctorId}
          timeZone={timeZone}
          selectedSlotId={selectedSlot?.id ?? null}
          onSelectSlot={setSelectedSlot}
          excludeSlotId={currentSlotId}
          minStartMs={minStartMs}
          enabled={open}
        />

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

        <div className="border-border mt-auto flex flex-wrap items-center justify-end gap-2.5 border-t pt-4">
          <Button
            type="button"
            variant="outline"
            size="sm"
            disabled={isPending}
            onClick={onClose}
          >
            Cancel
          </Button>
          <Button
            type="button"
            variant="primary"
            size="sm"
            disabled={!selectedSlot || isPending}
            onClick={() => {
              if (selectedSlot) onSubmit(selectedSlot.id);
            }}
          >
            {isPending ? "Submitting..." : "Submit reschedule request"}
          </Button>
        </div>
      </div>
    </Dialog>
  );
}
