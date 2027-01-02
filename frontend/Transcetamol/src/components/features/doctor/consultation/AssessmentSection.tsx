import { ClipboardList } from "lucide-react";
import { useEffect, useState } from "react";
import { useAutosave } from "../../../../hooks/useAutosave";
import { useUpdateClinicalAssessment } from "../../../../hooks/useConsultationWorkspace";
import type { ClinicalAssessmentPayload } from "../../../../types/consultation";
import type { ClinicalAssessmentResponse } from "../../../../types/medical";
import DashboardCard from "../../../cards/DashboardCard";
import AutoResizeTextarea from "../../../ui/AutoResizeTextarea";
import SectionSaveIndicator, {
  type SectionSaveHandle,
} from "./SectionSaveIndicator";

export interface AssessmentSectionProps {
  consultationId: string;
  initialAssessment: ClinicalAssessmentResponse | null;
  onRegisterSave: (handle: SectionSaveHandle) => void;
}

export default function AssessmentSection({
  consultationId,
  initialAssessment,
  onRegisterSave,
}: AssessmentSectionProps) {
  const [values, setValues] = useState<ClinicalAssessmentPayload>({
    subjectiveNotes: initialAssessment?.subjectiveNotes ?? "",
    objectiveFindings: initialAssessment?.objectiveFindings ?? "",
    assessmentSummary: initialAssessment?.assessmentSummary ?? "",
  });

  const updateAssessment = useUpdateClinicalAssessment(consultationId);

  const { status, error, scheduleSave, flush, retry } =
    useAutosave<ClinicalAssessmentPayload>({
      onSave: (next) => updateAssessment.mutateAsync(next),
    });

  useEffect(() => {
    onRegisterSave({ status, flush, retry });
  }, [onRegisterSave, status, flush, retry]);

  const handleFieldChange = (
    field: keyof ClinicalAssessmentPayload,
    nextText: string,
  ) => {
    const nextValues = { ...values, [field]: nextText };
    setValues(nextValues);
    scheduleSave(nextValues);
  };

  return (
    <DashboardCard className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <div className="flex items-center gap-2.5">
          <span className="bg-secondary text-primary inline-flex h-8 w-8 shrink-0 items-center justify-center rounded-xl">
            <ClipboardList size={16} aria-hidden="true" />
          </span>
          <div>
            <h2 className="font-heading text-ink text-base font-bold">
              Clinical assessment <span className="text-red-500">*</span>
            </h2>
            <p className="text-ink/55 text-xs">
              Required before closing the consultation.
            </p>
          </div>
        </div>

        <SectionSaveIndicator
          status={status}
          error={error}
          onRetry={() => void retry()}
        />
      </div>

      <div className="space-y-4">
        <AutoResizeTextarea
          label="Subjective notes"
          minRows={3}
          placeholder="Symptoms reported by the patient, duration, triggers..."
          value={values.subjectiveNotes}
          onChange={(event) =>
            handleFieldChange("subjectiveNotes", event.target.value)
          }
          onBlur={() => void flush()}
        />

        <AutoResizeTextarea
          label="Objective findings"
          minRows={3}
          placeholder="Vital signs, physical examination findings, measurements..."
          value={values.objectiveFindings}
          onChange={(event) =>
            handleFieldChange("objectiveFindings", event.target.value)
          }
          onBlur={() => void flush()}
        />

        <AutoResizeTextarea
          label="Assessment summary"
          minRows={3}
          placeholder="Clinical impression and next steps..."
          value={values.assessmentSummary}
          error={status === "error" ? (error ?? undefined) : undefined}
          onChange={(event) =>
            handleFieldChange("assessmentSummary", event.target.value)
          }
          onBlur={() => void flush()}
        />
      </div>
    </DashboardCard>
  );
}
