import { useCallback, useEffect, useState } from "react";
import { useAutosave } from "../../../../../hooks/useAutosave";
import { useUpdatePrescription } from "../../../../../hooks/useConsultationWorkspace";
import AutoResizeTextarea from "../../../../ui/AutoResizeTextarea";
import Button from "../../../../ui/Button";
import DatePicker from "../../../../ui/form/DatePicker";
import SectionSaveIndicator, {
  type SectionSaveHandle,
} from "../SectionSaveIndicator";

function getTodayDate(): Date {
  const today = new Date();
  today.setHours(0, 0, 0, 0);
  return today;
}

function getMaxValidUntilDate(): Date {
  const max = getTodayDate();
  max.setFullYear(max.getFullYear() + 5);
  return max;
}

interface DraftMetaValues {
  generalInstructions: string;
  validUntil: string;
}

export interface PrescriptionDraftMetaProps {
  consultationId: string;
  initialGeneralInstructions: string | null;
  initialValidUntil: string | null;
  onRegisterSave: (handle: SectionSaveHandle) => void;
}

export default function PrescriptionDraftMeta({
  consultationId,
  initialGeneralInstructions,
  initialValidUntil,
  onRegisterSave,
}: PrescriptionDraftMetaProps) {
  const [values, setValues] = useState<DraftMetaValues>({
    generalInstructions: initialGeneralInstructions ?? "",
    validUntil: initialValidUntil ?? "",
  });

  const updatePrescription = useUpdatePrescription(consultationId);

  const { status, error, scheduleSave, flush, retry } =
    useAutosave<DraftMetaValues>({
      onSave: (next) =>
        updatePrescription.mutateAsync({
          generalInstructions: next.generalInstructions.trim() || null,
          validUntil: next.validUntil || null,
        }),
    });

  useEffect(() => {
    onRegisterSave({ status, flush, retry });
  }, [onRegisterSave, status, flush, retry]);

  useEffect(() => {
    return () => {
      onRegisterSave({
        status: "idle",
        flush: async () => true,
        retry: async () => true,
      });
    };
  }, [onRegisterSave]);

  const handleChange = (field: keyof DraftMetaValues, nextValue: string) => {
    const next = { ...values, [field]: nextValue };
    setValues(next);
    scheduleSave(next);
  };

  const handleBlur = useCallback(() => {
    void flush();
  }, [flush]);

  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between gap-2">
        <p className="text-ink/60 text-xs font-semibold uppercase">
          Prescription details
        </p>
        <SectionSaveIndicator
          status={status}
          error={error}
          onRetry={() => void retry()}
        />
      </div>

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
        <div className="sm:col-span-2">
          <AutoResizeTextarea
            label="General instructions"
            minRows={2}
            placeholder="Overall instructions for the patient or pharmacy..."
            value={values.generalInstructions}
            error={status === "error" ? (error ?? undefined) : undefined}
            onChange={(event) =>
              handleChange("generalInstructions", event.target.value)
            }
            onBlur={() => void flush()}
          />
        </div>

        <div className="relative space-y-1">
          <DatePicker
            label="Valid until"
            placeholder="Optional expiry date"
            value={values.validUntil}
            fromDate={getTodayDate()}
            toDate={getMaxValidUntilDate()}
            onChange={(nextDate) => handleChange("validUntil", nextDate)}
            onBlur={handleBlur}
          />
          {values.validUntil && (
            <Button
              type="button"
              variant="ghost"
              size="xs"
              onClick={() => {
                handleChange("validUntil", "");
                void flush();
              }}
              className="text-ink/55 px-1"
            >
              Clear date
            </Button>
          )}
        </div>
      </div>
    </div>
  );
}
