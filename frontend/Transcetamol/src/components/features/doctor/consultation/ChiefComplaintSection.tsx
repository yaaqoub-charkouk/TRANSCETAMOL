import { MessageSquareText } from "lucide-react";
import { useEffect, useState } from "react";
import { useAutosave } from "../../../../hooks/useAutosave";
import { useUpdateChiefComplaint } from "../../../../hooks/useConsultationWorkspace";
import DashboardCard from "../../../cards/DashboardCard";
import AutoResizeTextarea from "../../../ui/AutoResizeTextarea";
import SectionSaveIndicator, {
  type SectionSaveHandle,
} from "./SectionSaveIndicator";

export interface ChiefComplaintSectionProps {
  consultationId: string;
  initialValue: string | null;
  onRegisterSave: (handle: SectionSaveHandle) => void;
  onValidChange?: (isValid: boolean) => void;
}

export default function ChiefComplaintSection({
  consultationId,
  initialValue,
  onRegisterSave,
  onValidChange,
}: ChiefComplaintSectionProps) {
  const [value, setValue] = useState(initialValue ?? "");
  const [touched, setTouched] = useState(false);
  const updateComplaint = useUpdateChiefComplaint(consultationId);
  const isNonEmpty = value.trim().length > 0;

  const { status, error, scheduleSave, flush, retry } = useAutosave<string>({
    canSave: (next) => next.trim().length > 0,
    onSave: (next) =>
      updateComplaint.mutateAsync({ chiefComplaint: next.trim() }),
  });

  useEffect(() => {
    onRegisterSave({ status, flush, retry });
  }, [onRegisterSave, status, flush, retry]);

  useEffect(() => {
    onValidChange?.(isNonEmpty);
  }, [onValidChange, isNonEmpty]);

  const blankError =
    touched && !isNonEmpty
      ? "Chief complaint is required to save and close this consultation."
      : undefined;

  return (
    <DashboardCard className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <div className="flex items-center gap-2.5">
          <span className="bg-secondary text-primary inline-flex h-8 w-8 shrink-0 items-center justify-center rounded-xl">
            <MessageSquareText size={16} aria-hidden="true" />
          </span>
          <div>
            <h2 className="font-heading text-ink text-base font-bold">
              Chief complaint <span className="text-red-500">*</span>
            </h2>
            <p className="text-ink/55 text-xs">
              Primary reason for today&apos;s visit.
            </p>
          </div>
        </div>

        <SectionSaveIndicator
          status={status}
          error={error}
          onRetry={() => void retry()}
        />
      </div>

      <AutoResizeTextarea
        aria-label="Chief complaint"
        minRows={2}
        placeholder="e.g., Persistent dry cough and mild fever for 4 days..."
        value={value}
        error={
          blankError ?? (status === "error" ? (error ?? undefined) : undefined)
        }
        onChange={(event) => {
          const next = event.target.value;
          setValue(next);
          setTouched(true);
          scheduleSave(next);
        }}
        onBlur={() => {
          setTouched(true);
          void flush();
        }}
      />
    </DashboardCard>
  );
}
