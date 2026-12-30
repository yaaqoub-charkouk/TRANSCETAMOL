import clsx from "clsx";
import { AlertCircle, ChevronRight } from "lucide-react";
import { useState } from "react";
import AddAllergyDialog from "../../components/features/doctor/consultation/AddAllergyDialog";
import AssessmentSection from "../../components/features/doctor/consultation/AssessmentSection";
import ChiefComplaintSection from "../../components/features/doctor/consultation/ChiefComplaintSection";
import CloseConsultationDialog from "../../components/features/doctor/consultation/CloseConsultationDialog";
import ConsultationTopBar from "../../components/features/doctor/consultation/ConsultationTopBar";
import DiagnosesSection from "../../components/features/doctor/consultation/DiagnosesSection";
import DoctorNoteSection from "../../components/features/doctor/consultation/DoctorNoteSection";
import MedicalFolderModal from "../../components/features/doctor/consultation/MedicalFolderModal";
import PatientContextPanel from "../../components/features/doctor/consultation/PatientContextPanel";
import PrescriptionSection from "../../components/features/doctor/consultation/prescription/PrescriptionSection";
import PreviousConsultationModal from "../../components/features/doctor/consultation/PreviousConsultationModal";
import Button from "../../components/ui/Button";
import Dialog from "../../components/ui/Dialog";
import { useConsultationAutosave } from "../../hooks/useConsultationAutosave";
import type { ConsultationCompletionController } from "../../hooks/useConsultationCompletion";
import { useSectionScroll } from "../../hooks/useSectionScroll";
import { useUnsavedChangesGuard } from "../../hooks/useUnsavedChangesGuard";
import type { ConsultationDetailsResponse } from "../../types/medical";
import AiAssistantPage from "../AiAssistantPage";

export type ConsultationSectionId =
  "complaint" | "assessment" | "diagnoses" | "prescription" | "notes";

const EDITOR_SECTIONS: { id: ConsultationSectionId; label: string }[] = [
  { id: "complaint", label: "Complaint" },
  { id: "assessment", label: "Assessment" },
  { id: "diagnoses", label: "Diagnoses" },
  { id: "prescription", label: "Prescription" },
  { id: "notes", label: "Notes" },
];

export interface ConsultationWorkspacePageProps {
  consultation: ConsultationDetailsResponse;
  completion: ConsultationCompletionController;
  refreshError?: boolean;
  isRefreshing?: boolean;
  onRetryRefresh?: () => void;
}

export default function ConsultationWorkspacePage({
  consultation,
  completion,
  refreshError = false,
  isRefreshing = false,
  onRetryRefresh,
}: ConsultationWorkspacePageProps) {
  const [showAiPanel, setShowAiPanel] = useState(true);
  const [showAddAllergy, setShowAddAllergy] = useState(false);
  const [showFolderModal, setShowFolderModal] = useState(false);
  const [hasChiefComplaintDraft, setHasChiefComplaintDraft] = useState(
    Boolean(consultation.chiefComplaint?.trim()),
  );
  const [hasUnsubmittedDiagnosis, setHasUnsubmittedDiagnosis] = useState(false);
  const [selectedPreviousConsultationId, setSelectedPreviousConsultationId] =
    useState<string | null>(null);

  const { saveStatus, hasUnsavedAutosaves, registrars, flushAll, retryFailed } =
    useConsultationAutosave();

  const { activeSection, registerSection, scrollToSection } =
    useSectionScroll<ConsultationSectionId>("complaint");

  const hasUnsavedChanges = hasUnsavedAutosaves || hasUnsubmittedDiagnosis;
  const blocker = useUnsavedChangesGuard(
    hasUnsavedChanges && !completion.isClosed,
  );

  const patientName = `${consultation.patient.firstName} ${consultation.patient.lastName}`;

  return (
    <div className="bg-canvas flex min-h-dvh flex-col">
      <ConsultationTopBar
        patientName={patientName}
        startedAt={consultation.startedAt}
        saveStatus={saveStatus}
        onRetrySave={retryFailed}
        showAiPanel={showAiPanel}
        onOpenAiPanel={() => setShowAiPanel(true)}
        onRequestClose={() => void completion.openDialog(flushAll)}
      />

      <div className="grid flex-1 grid-cols-1 items-start lg:grid-cols-12">
        <aside className="border-border border-b bg-white p-4 lg:sticky lg:top-0 lg:col-span-3 lg:h-dvh lg:overflow-y-auto lg:border-r lg:border-b-0 lg:pt-20">
          <PatientContextPanel
            consultation={consultation}
            onOpenFolder={() => setShowFolderModal(true)}
            onAddAllergy={() => setShowAddAllergy(true)}
            onSelectPreviousConsultation={setSelectedPreviousConsultationId}
          />
        </aside>

        <main
          className={clsx(
            "min-w-0 lg:pt-16",
            showAiPanel ? "lg:col-span-6" : "lg:col-span-9",
          )}
        >
          <nav
            aria-label="Consultation sections"
            className="border-border bg-canvas/95 sticky top-0 z-10 flex items-center gap-1 overflow-x-auto border-b px-4 py-2.5 backdrop-blur-xs lg:top-16 lg:px-6"
          >
            {EDITOR_SECTIONS.map((section) => (
              <button
                key={section.id}
                type="button"
                onClick={() => scrollToSection(section.id)}
                className={clsx(
                  "shrink-0 cursor-pointer rounded-full px-3.5 py-1.5 text-sm font-semibold transition-colors",
                  activeSection === section.id
                    ? "bg-primary text-white"
                    : "text-ink/70 hover:text-ink hover:bg-white",
                )}
              >
                {section.label}
              </button>
            ))}
          </nav>

          <div className="mx-auto max-w-3xl space-y-6 p-4 lg:p-6">
            {refreshError && (
              <div
                role="alert"
                className="flex flex-wrap items-center justify-between gap-3 rounded-2xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700"
              >
                <span className="flex items-center gap-2 font-medium">
                  <AlertCircle
                    size={16}
                    className="shrink-0"
                    aria-hidden="true"
                  />
                  Couldn&apos;t refresh the latest consultation details. Your
                  unsaved edits are preserved.
                </span>
                <Button
                  type="button"
                  variant="dangerOutline"
                  size="xs"
                  disabled={isRefreshing}
                  onClick={onRetryRefresh}
                >
                  {isRefreshing ? "Retrying..." : "Retry"}
                </Button>
              </div>
            )}

            <section
              ref={registerSection("complaint")}
              className="scroll-mt-32"
            >
              <ChiefComplaintSection
                consultationId={consultation.id}
                initialValue={consultation.chiefComplaint}
                onRegisterSave={registrars.complaint}
                onValidChange={setHasChiefComplaintDraft}
              />
            </section>

            <section
              ref={registerSection("assessment")}
              className="scroll-mt-32"
            >
              <AssessmentSection
                consultationId={consultation.id}
                initialAssessment={consultation.clinicalAssessment}
                onRegisterSave={registrars.assessment}
              />
            </section>

            <section
              ref={registerSection("diagnoses")}
              className="scroll-mt-32"
            >
              <DiagnosesSection
                consultationId={consultation.id}
                diagnoses={consultation.diagnoses}
                onDirtyChange={setHasUnsubmittedDiagnosis}
              />
            </section>

            <section
              ref={registerSection("prescription")}
              className="scroll-mt-32"
            >
              <PrescriptionSection
                consultationId={consultation.id}
                patientName={patientName}
                doctorName={`Dr. ${consultation.doctor.firstName} ${consultation.doctor.lastName}`}
                prescription={consultation.prescription}
                onRegisterSave={registrars.prescription}
              />
            </section>

            <section ref={registerSection("notes")} className="scroll-mt-32">
              <DoctorNoteSection
                consultationId={consultation.id}
                initialContent={consultation.doctorNote?.content ?? null}
                onRegisterSave={registrars.notes}
              />
            </section>
          </div>
        </main>

        <aside
          className={clsx(
            "border-border relative border-t bg-white lg:sticky lg:top-0 lg:col-span-3 lg:h-dvh lg:border-t-0 lg:border-l lg:pt-16",
            !showAiPanel && "hidden",
          )}
        >
          <button
            type="button"
            onClick={() => setShowAiPanel(false)}
            aria-label="Close AI Assistant"
            title="Close AI Assistant"
            className="border-border text-ink/70 hover:border-primary hover:text-primary absolute top-1/2 -left-3.5 z-10 hidden h-7 w-7 -translate-y-1/2 cursor-pointer items-center justify-center rounded-full border bg-white shadow-sm transition-colors lg:flex"
          >
            <ChevronRight size={15} aria-hidden="true" />
          </button>

          <div className="flex h-144 min-h-0 flex-col p-4 lg:h-full">
            <div className="mb-2 flex justify-end lg:hidden">
              <Button
                type="button"
                variant="ghost"
                size="xs"
                onClick={() => setShowAiPanel(false)}
                className="gap-1"
              >
                Hide AI
                <ChevronRight size={14} aria-hidden="true" />
              </Button>
            </div>
            <div className="min-h-0 flex-1">
              <AiAssistantPage
                patientId={consultation.patient.id}
                variant="card"
                onBeforeSend={flushAll}
              />
            </div>
          </div>
        </aside>
      </div>

      <MedicalFolderModal
        open={showFolderModal}
        onClose={() => setShowFolderModal(false)}
        patientId={consultation.patient.id}
        patientName={patientName}
        onSelectConsultation={setSelectedPreviousConsultationId}
      />

      <AddAllergyDialog
        open={showAddAllergy}
        onClose={() => setShowAddAllergy(false)}
        consultationId={consultation.id}
        patientId={consultation.patient.id}
      />

      <PreviousConsultationModal
        consultationId={selectedPreviousConsultationId}
        onClose={() => setSelectedPreviousConsultationId(null)}
      />

      <CloseConsultationDialog
        completion={completion}
        consultation={consultation}
        hasChiefComplaintDraft={hasChiefComplaintDraft}
        hasUnsubmittedDiagnosis={hasUnsubmittedDiagnosis}
        onConfirmEnd={() => void completion.confirmEnd(flushAll)}
        onJumpToSection={(section) => scrollToSection(section)}
      />

      <Dialog
        open={blocker.state === "blocked"}
        onClose={() => blocker.reset?.()}
        title="Unsaved changes"
        description="Some consultation edits have not finished saving yet. Leaving now may discard them."
        size="md"
      >
        <div className="flex justify-end gap-3">
          <Button
            type="button"
            variant="outline"
            size="sm"
            onClick={() => blocker.reset?.()}
          >
            Stay
          </Button>
          <Button
            type="button"
            variant="danger"
            size="sm"
            onClick={() => blocker.proceed?.()}
          >
            Leave anyway
          </Button>
        </div>
      </Dialog>
    </div>
  );
}
