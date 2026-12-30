import { AlertCircle, Check, Loader2 } from "lucide-react";
import type { AutosaveStatus } from "../../../../hooks/useAutosave";
import Button from "../../../ui/Button";

export interface SectionSaveHandle {
  status: AutosaveStatus;
  flush: () => Promise<boolean>;
  retry: () => Promise<boolean>;
}

export interface SectionSaveIndicatorProps {
  status: AutosaveStatus;
  error: string | null;
  onRetry: () => void;
}

export default function SectionSaveIndicator({
  status,
  error,
  onRetry,
}: SectionSaveIndicatorProps) {
  if (status === "idle") return null;

  return (
    <div className="text-xs font-medium" aria-live="polite">
      {status === "dirty" && <span className="text-ink/50">Unsaved</span>}
      {status === "saving" && (
        <span className="text-ink/60 inline-flex items-center gap-1">
          <Loader2 size={13} className="animate-spin" aria-hidden="true" />
          Saving...
        </span>
      )}
      {status === "saved" && (
        <span className="text-status-active-text inline-flex items-center gap-1">
          <Check size={13} aria-hidden="true" />
          Saved
        </span>
      )}
      {status === "error" && (
        <Button
          type="button"
          variant="dangerSoft"
          size="xs"
          onClick={onRetry}
          title={error ?? "Save failed"}
          className="gap-1"
        >
          <AlertCircle size={13} aria-hidden="true" />
          Retry
        </Button>
      )}
    </div>
  );
}
