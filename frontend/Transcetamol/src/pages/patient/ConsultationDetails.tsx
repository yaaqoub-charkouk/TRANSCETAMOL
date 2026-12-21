import { useAuth } from "../../context/AuthContext";
import { formatDate } from "../../utils/formatDisplay";
import { ArrowLeft } from "lucide-react";
import ConsultationModeLabel from "../../components/cards/ConsultationModeLabel";
import { useNavigate, useLocation, useParams } from "react-router";
import Button from "../../components/ui/Button";
import Pending from "../../components/ui/Pending";
import DashboardCard from "../../components/cards/DashboardCard";
import DoctorAvatar from "../../components/cards/DoctorAvatar";
import { mockConsultationDetails } from "./ConsultationDetails.mock";
import {
  ClinicalAssessmentCard,
  DiagnosesCard,
  ConsultationPrescriptionCard,
} from "./ConsultationDetailSections";
import { useConsultationDetails } from "../../hooks/useMedicalFolder";

export default function ConsultationDetails() {
  const navigate = useNavigate();
  const { consultationId } = useParams();
  const { state } = useLocation();
  const consultationQuery = useConsultationDetails(consultationId);
  const { isMockAuth } = useAuth();
  const consultation = isMockAuth
    ? mockConsultationDetails.find((visit) => visit.id === consultationId)
    : consultationQuery.data;
  const origin = state?.fromTab;
  const fromTab =
    origin === "overview" || origin === "prescriptions"
      ? origin
      : "consultations";
  const fromPath =
    typeof state?.fromPath === "string" ? state.fromPath : "/patient/folder";

  return (
    <section className="space-y-6">
      <header className="flex flex-col items-start gap-8">
        <Button
          type="button"
          variant="outline"
          size="sm"
          className="gap-2"
          onClick={() => navigate(`${fromPath}?tab=${fromTab}`)}
        >
          <ArrowLeft size={16} aria-hidden="true" /> Back to {fromTab}
        </Button>
        <h2 className="font-heading text-3xl font-bold">
          Consultation details
        </h2>
      </header>
      {consultation ? (
        <>
          <DashboardCard>
            <div className="flex flex-wrap items-start justify-between gap-4">
              <div className="flex items-center gap-3">
                <DoctorAvatar doctor={consultation.doctor} />
                <div>
                  <h3 className="font-heading text-lg">
                    Dr. {consultation.doctor.firstName}{" "}
                    {consultation.doctor.lastName}
                  </h3>
                  <p className="text-sm text-gray-500">
                    {consultation.doctor.specialty}
                  </p>
                </div>
              </div>
              <div className="text-sm">
                <time dateTime={consultation.startedAt}>
                  {formatDate(consultation.startedAt)}
                </time>
                <p className="flex flex-wrap items-center gap-1">
                  <ConsultationModeLabel mode={consultation.mode} /> ·{" "}
                  {consultation.status}
                </p>
              </div>
            </div>
            {consultation.chiefComplaint && (
              <p className="mt-4 text-sm">
                Reason for visit: {consultation.chiefComplaint}
              </p>
            )}
          </DashboardCard>
          <ClinicalAssessmentCard
            assessment={consultation.clinicalAssessment}
          />
          <div className="flex flex-col gap-6 lg:flex-row lg:items-start">
            <DiagnosesCard diagnoses={consultation.diagnoses} />
            <ConsultationPrescriptionCard
              prescription={consultation.prescription}
            />
          </div>
        </>
      ) : !isMockAuth && consultationQuery.isLoading ? (
        <DashboardCard>
          <Pending rows={3} label="Loading consultation details" />
        </DashboardCard>
      ) : !isMockAuth && consultationQuery.isError ? (
        <DashboardCard>
          <p role="alert">Couldn&apos;t load this consultation.</p>
          <Button
            type="button"
            size="sm"
            variant="outline"
            onClick={() => consultationQuery.refetch()}
            disabled={consultationQuery.isFetching}
          >
            Retry
          </Button>
        </DashboardCard>
      ) : (
        <DashboardCard>Consultation unavailable.</DashboardCard>
      )}
    </section>
  );
}
