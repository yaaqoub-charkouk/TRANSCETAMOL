import { useConsultationDetails } from "../../../../hooks/useMedicalFolder";
import {
  ClinicalAssessmentCard,
  ConsultationPrescriptionCard,
  DiagnosesCard,
} from "../../../../pages/patient/ConsultationDetailSections";
import {
  formatDashboardDate,
  formatLabel,
} from "../../../../utils/formatDisplay";
import ConsultationModeLabel from "../../../cards/ConsultationModeLabel";
import DoctorAvatar from "../../../cards/DoctorAvatar";
import Button from "../../../ui/Button";
import Dialog from "../../../ui/Dialog";
import Pending from "../../../ui/Pending";

export interface PreviousConsultationModalProps {
  consultationId: string | null;
  onClose: () => void;
}

export default function PreviousConsultationModal({
  consultationId,
  onClose,
}: PreviousConsultationModalProps) {
  const consultationQuery = useConsultationDetails(consultationId ?? undefined);
  const consultation = consultationQuery.data;

  return (
    <Dialog
      open={!!consultationId}
      onClose={onClose}
      title="Consultation details"
      description={
        consultation
          ? `${formatDashboardDate(consultation.startedAt)} (${formatLabel(consultation.status)})`
          : undefined
      }
      size="2xl"
    >
      {consultationQuery.isLoading ? (
        <Pending rows={4} label="Loading previous consultation" />
      ) : consultationQuery.isError ? (
        <div className="space-y-3">
          <p role="alert" className="text-ink text-sm">
            Couldn&apos;t load this consultation.
          </p>
          <Button
            type="button"
            variant="outline"
            size="sm"
            onClick={() => consultationQuery.refetch()}
            disabled={consultationQuery.isFetching}
          >
            Retry
          </Button>
        </div>
      ) : consultation ? (
        <div className="space-y-4">
          <div className="bg-canvas border-border flex flex-wrap items-center justify-between gap-3 rounded-2xl border p-4">
            <div className="flex items-center gap-3">
              <DoctorAvatar doctor={consultation.doctor} />
              <div>
                <p className="font-heading text-ink text-sm font-bold">
                  Dr. {consultation.doctor.firstName}{" "}
                  {consultation.doctor.lastName}
                </p>
                <p className="text-ink/60 text-xs">
                  {consultation.doctor.specialty}
                </p>
              </div>
            </div>
            <div className="text-ink/70 text-xs font-medium">
              <ConsultationModeLabel mode={consultation.mode} />
            </div>
          </div>

          {consultation.chiefComplaint && (
            <div className="bg-canvas border-border rounded-2xl border p-4">
              <p className="text-ink/60 text-xs font-semibold uppercase">
                Chief complaint
              </p>
              <p className="text-ink mt-1 text-sm wrap-break-word whitespace-pre-line">
                {consultation.chiefComplaint}
              </p>
            </div>
          )}

          <ClinicalAssessmentCard
            assessment={consultation.clinicalAssessment}
          />
          <DiagnosesCard diagnoses={consultation.diagnoses} />
          <ConsultationPrescriptionCard
            prescription={consultation.prescription}
          />
        </div>
      ) : (
        <p className="text-ink/60 text-sm">Consultation unavailable.</p>
      )}
    </Dialog>
  );
}
