import { AlertCircle, CheckCircle2 } from "lucide-react";
import type { ConsultationCompletionController } from "../../../../hooks/useConsultationCompletion";
import type { ConsultationDetailsResponse } from "../../../../types/medical";
import Button from "../../../ui/Button";
import Dialog from "../../../ui/Dialog";

export interface CloseConsultationDialogProps {
  completion: ConsultationCompletionController;
  consultation: ConsultationDetailsResponse;
  hasChiefComplaintDraft: boolean;
  hasUnsubmittedDiagnosis: boolean;
  onConfirmEnd: () => void;
  onJumpToSection: (
    section: "complaint" | "assessment" | "diagnoses" | "prescription",
  ) => void;
}

export default function CloseConsultationDialog({
  completion,
  consultation,
  hasChiefComplaintDraft,
  hasUnsubmittedDiagnosis,
  onConfirmEnd,
  onJumpToSection,
}: CloseConsultationDialogProps) {
  const hasChiefComplaint =
    hasChiefComplaintDraft && Boolean(consultation.chiefComplaint?.trim());
  const hasAssessment = Boolean(consultation.clinicalAssessment);
  const hasNoDraftPrescription = consultation.prescription?.status !== "DRAFT";
  const allReady =
    hasChiefComplaint &&
    hasAssessment &&
    hasNoDraftPrescription &&
    !hasUnsubmittedDiagnosis;

  const checklist: {
    label: string;
    ok: boolean;
    section: "complaint" | "assessment" | "diagnoses" | "prescription";
  }[] = [
    {
      label: "Chief complaint recorded",
      ok: hasChiefComplaint,
      section: "complaint",
    },
    {
      label: "Clinical assessment recorded",
      ok: hasAssessment,
      section: "assessment",
    },
    {
      label: "No draft prescription remaining",
      ok: hasNoDraftPrescription,
      section: "prescription",
    },
    ...(hasUnsubmittedDiagnosis
      ? [
          {
            label: "Unsaved diagnosis form (save or cancel before ending)",
            ok: false,
            section: "diagnoses" as const,
          },
        ]
      : []),
  ];

  const isQueueFailed = completion.status === "queueFailed";
  const title = isQueueFailed
    ? "Consultation closed: finish queue"
    : completion.isClosed
      ? "Finishing consultation..."
      : "End consultation";
  const description = isQueueFailed
    ? "The consultation is closed, but completing the queue entry failed. You can retry or return to your dashboard."
    : completion.isClosed
      ? "The consultation is closed. Updating the appointment queue..."
      : "Once closed, this consultation becomes read-only and can no longer be edited.";

  return (
    <Dialog
      open={completion.dialogOpen}
      onClose={completion.closeDialog}
      title={title}
      description={description}
      preventClose={completion.isBusy || completion.isClosed}
      size="md"
    >
      <div className="space-y-4">
        {!completion.isClosed && (
          <ul className="space-y-2">
            {checklist.map((item) => (
              <li
                key={item.label}
                className="bg-canvas border-border flex items-center justify-between gap-2 rounded-xl border px-3.5 py-2.5 text-sm"
              >
                <span className="flex items-center gap-2 font-medium">
                  {item.ok ? (
                    <CheckCircle2
                      size={16}
                      className="text-status-active-text shrink-0"
                      aria-hidden="true"
                    />
                  ) : (
                    <AlertCircle
                      size={16}
                      className="shrink-0 text-red-600"
                      aria-hidden="true"
                    />
                  )}
                  <span className={item.ok ? "text-ink" : "text-red-700"}>
                    {item.label}
                  </span>
                </span>
                {!item.ok && (
                  <Button
                    type="button"
                    variant="ghost"
                    size="xs"
                    onClick={() => {
                      completion.closeDialog();
                      onJumpToSection(item.section);
                    }}
                    className="text-primary"
                  >
                    Go to section
                  </Button>
                )}
              </li>
            ))}
          </ul>
        )}

        {completion.error && (
          <p role="alert" className="text-sm font-medium text-red-600">
            {completion.error}
          </p>
        )}

        <div className="flex justify-end gap-3 pt-1">
          {completion.isClosed ? (
            <>
              <Button
                type="button"
                variant="outline"
                size="sm"
                disabled={completion.isBusy}
                onClick={completion.continueToDashboard}
              >
                Continue to dashboard
              </Button>
              <Button
                type="button"
                variant="primary"
                size="sm"
                disabled={completion.isBusy}
                onClick={() => void completion.retryQueueCompletion()}
              >
                {completion.status === "completingQueue"
                  ? "Retrying..."
                  : "Retry queue completion"}
              </Button>
            </>
          ) : (
            <>
              <Button
                type="button"
                variant="outline"
                size="sm"
                disabled={completion.isBusy}
                onClick={completion.closeDialog}
              >
                Cancel
              </Button>
              <Button
                type="button"
                variant="danger"
                size="sm"
                disabled={!allReady || completion.isBusy}
                onClick={onConfirmEnd}
              >
                {completion.isBusy ? "Ending..." : "End consultation"}
              </Button>
            </>
          )}
        </div>
      </div>
    </Dialog>
  );
}
