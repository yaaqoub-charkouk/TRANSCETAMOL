import {
  AlertCircle,
  Bot,
  Check,
  Clock,
  Loader2,
  LogOut,
  Stethoscope,
} from "lucide-react";
import type { AutosaveStatus } from "../../../../hooks/useAutosave";
import { useElapsedTimer } from "../../../../hooks/useElapsedTimer";
import Button from "../../../ui/Button";

export interface ConsultationTopBarProps {
  patientName: string;
  startedAt: string;
  saveStatus: AutosaveStatus;
  onRetrySave: () => void;
  showAiPanel: boolean;
  onOpenAiPanel: () => void;
  onRequestClose: () => void;
}

export default function ConsultationTopBar({
  patientName,
  startedAt,
  saveStatus,
  onRetrySave,
  showAiPanel,
  onOpenAiPanel,
  onRequestClose,
}: ConsultationTopBarProps) {
  const elapsed = useElapsedTimer(startedAt);

  return (
    <header className="border-border sticky top-0 z-20 flex flex-wrap items-center justify-between gap-3 border-b bg-white px-4 py-3 lg:fixed lg:inset-x-0 lg:top-0 lg:h-16 lg:px-6 lg:py-0">
      <div className="flex flex-wrap items-center gap-3">
        <div className="bg-primary/10 text-primary flex h-9 w-9 items-center justify-center rounded-2xl">
          <Stethoscope size={18} aria-hidden="true" />
        </div>
        <div>
          <div className="flex flex-wrap items-center gap-2">
            <h1 className="font-heading text-ink text-base font-extrabold tracking-tight sm:text-lg">
              Consultation
            </h1>
            <span className="bg-status-active-bg text-status-active-text inline-flex items-center gap-1.5 rounded-full px-2.5 py-0.5 text-xs font-semibold">
              <span className="bg-status-active-text h-1.5 w-1.5 rounded-full" />
              Open
            </span>
          </div>
          <p className="text-ink/60 text-xs">{patientName}</p>
        </div>

        <div
          className="bg-canvas border-border text-ink inline-flex items-center gap-1.5 rounded-full border px-3 py-1 font-mono text-xs font-semibold"
          aria-label="Elapsed consultation time"
        >
          <Clock size={14} className="text-primary" aria-hidden="true" />
          <span>{elapsed}</span>
        </div>
      </div>

      <div className="flex flex-wrap items-center gap-2.5">
        <div className="text-xs font-medium" aria-live="polite">
          {saveStatus === "saving" && (
            <span className="text-ink/60 inline-flex items-center gap-1.5">
              <Loader2 size={14} className="animate-spin" aria-hidden="true" />
              Saving...
            </span>
          )}
          {saveStatus === "dirty" && (
            <span className="text-ink/50">Unsaved changes</span>
          )}
          {saveStatus === "saved" && (
            <span className="text-status-active-text inline-flex items-center gap-1">
              <Check size={14} aria-hidden="true" />
              Saved
            </span>
          )}
          {saveStatus === "error" && (
            <Button
              type="button"
              variant="dangerSoft"
              size="xs"
              onClick={onRetrySave}
              className="gap-1.5 py-1"
            >
              <AlertCircle size={14} aria-hidden="true" />
              Save failed - Retry
            </Button>
          )}
        </div>

        {!showAiPanel && (
          <Button
            type="button"
            variant="secondary"
            size="sm"
            onClick={onOpenAiPanel}
            className="gap-1.5"
          >
            <Bot size={15} aria-hidden="true" />
            <span className="sr-only sm:not-sr-only">AI Assistant</span>
          </Button>
        )}

        <Button
          type="button"
          variant="dangerOutline"
          size="sm"
          onClick={onRequestClose}
          className="gap-1.5"
        >
          <LogOut size={15} aria-hidden="true" />
          End consultation
        </Button>
      </div>
    </header>
  );
}
