import { Lock } from "lucide-react";
import { useEffect, useState } from "react";
import { useAutosave } from "../../../../hooks/useAutosave";
import { useUpdateDoctorNote } from "../../../../hooks/useConsultationWorkspace";
import DashboardCard from "../../../cards/DashboardCard";
import AutoResizeTextarea from "../../../ui/AutoResizeTextarea";
import SectionSaveIndicator, {
  type SectionSaveHandle,
} from "./SectionSaveIndicator";

export interface DoctorNoteSectionProps {
  consultationId: string;
  initialContent: string | null;
  onRegisterSave: (handle: SectionSaveHandle) => void;
}

export default function DoctorNoteSection({
  consultationId,
  initialContent,
  onRegisterSave,
}: DoctorNoteSectionProps) {
  const [content, setContent] = useState(initialContent ?? "");
  const updateNote = useUpdateDoctorNote(consultationId);

  const { status, error, scheduleSave, flush, retry } = useAutosave<string>({
    onSave: (next) => updateNote.mutateAsync({ content: next }),
  });

  useEffect(() => {
    onRegisterSave({ status, flush, retry });
  }, [onRegisterSave, status, flush, retry]);

  return (
    <DashboardCard className="space-y-4">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <div className="flex items-center gap-2.5">
          <span className="bg-secondary text-primary inline-flex h-8 w-8 shrink-0 items-center justify-center rounded-xl">
            <Lock size={16} aria-hidden="true" />
          </span>
          <div>
            <h2 className="font-heading text-ink text-base font-bold">
              Doctor notes
            </h2>
            <p className="text-ink/55 text-xs">
              Private clinical notes — not shared with the patient.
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
        aria-label="Doctor notes"
        minRows={3}
        placeholder="Follow-up reminders, differential considerations, private notes..."
        value={content}
        error={status === "error" ? (error ?? undefined) : undefined}
        onChange={(event) => {
          const next = event.target.value;
          setContent(next);
          scheduleSave(next);
        }}
        onBlur={() => void flush()}
      />
    </DashboardCard>
  );
}
