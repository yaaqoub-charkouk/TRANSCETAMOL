import { useAuth } from "../../context/AuthContext";
import {
  formatDashboardDate,
  formatDate,
  formatFullName,
  formatLabel,
  formatTime,
  formatTimeRange,
} from "../../utils/formatDisplay";
import { ArrowLeft } from "lucide-react";
import ConsultationModeLabel from "../../components/cards/ConsultationModeLabel";
import { useNavigate, useLocation, useParams } from "react-router";
import Button from "../../components/ui/Button";
import Pending from "../../components/ui/Pending";
import DashboardCard from "../../components/cards/DashboardCard";
import DoctorAvatar from "../../components/cards/DoctorAvatar";
import PersonAvatar from "../../components/features/appointments/PersonAvatar";
import { mockConsultationDetails } from "./ConsultationDetails.mock";
import {
  ClinicalAssessmentCard,
  DiagnosesCard,
  ConsultationPrescriptionCard,
  DoctorNoteCard,
} from "./ConsultationDetailSections";
import { useConsultationDetails } from "../../hooks/useMedicalFolder";
import { ROLES } from "../../types";

export default function ConsultationDetails() {
  const navigate = useNavigate();
  const { consultationId } = useParams();
  const { state } = useLocation();
  const consultationQuery = useConsultationDetails(consultationId);
  const { isMockAuth, role, user } = useAuth();
  const isDoctor = role === ROLES.DOCTOR;
  const consultation = isMockAuth
    ? mockConsultationDetails.find((visit) => visit.id === consultationId)
    : consultationQuery.data;
  const origin = state?.fromTab;
  const fromTab =
    origin === "overview" || origin === "prescriptions"
      ? origin
      : "consultations";
  const fromPath =
    typeof state?.fromPath === "string"
      ? state.fromPath
      : isDoctor
        ? "/doctor/consultations"
        : "/patient/folder";
  const backTarget =
    fromPath === "/doctor/consultations"
      ? fromPath
      : `${fromPath}?tab=${fromTab}`;

  return (
    <section className="space-y-6">
      <header className="flex flex-col items-start gap-8">
        <Button
          type="button"
          variant="outline"
          size="sm"
          className="gap-2"
          onClick={() => navigate(backTarget)}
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
            <header className="flex flex-wrap items-start justify-between gap-4">
              {isDoctor ? (
                <span className="flex items-center gap-3">
                  <PersonAvatar
                    profilePictureId={consultation.patient.profilePictureId}
                    firstName={consultation.patient.firstName}
                    lastName={consultation.patient.lastName}
                    alt={formatFullName(
                      consultation.patient.firstName,
                      consultation.patient.lastName,
                      "Unnamed patient",
                    )}
                    className="h-11 w-11 text-sm"
                  />
                  <hgroup>
                    <h3 className="font-heading text-ink text-lg font-bold">
                      {formatFullName(
                        consultation.patient.firstName,
                        consultation.patient.lastName,
                        "Unnamed patient",
                      )}
                    </h3>
                    <p className="text-ink/60 text-sm">
                      {consultation.doctor.id !== user?.id
                        ? `Dr. ${formatFullName(consultation.doctor.firstName, consultation.doctor.lastName)}`
                        : "Patient"}
                    </p>
                  </hgroup>
                </span>
              ) : (
                <span className="flex items-center gap-3">
                  <DoctorAvatar doctor={consultation.doctor} />
                  <hgroup>
                    <h3 className="font-heading text-lg">
                      Dr. {consultation.doctor.firstName}{" "}
                      {consultation.doctor.lastName}
                    </h3>
                    <p className="text-sm text-gray-500">
                      {consultation.doctor.specialty}
                    </p>
                  </hgroup>
                </span>
              )}
              <section className="text-ink/75 text-sm sm:text-right">
                <time dateTime={consultation.startedAt} className="block">
                  {isDoctor
                    ? `${formatDashboardDate(consultation.startedAt)}, ${
                        consultation.closedAt
                          ? formatTimeRange(
                              consultation.startedAt,
                              consultation.closedAt,
                            )
                          : formatTime(consultation.startedAt)
                      }`
                    : formatDate(consultation.startedAt)}
                </time>
                <p className="flex flex-wrap items-center gap-1">
                  <ConsultationModeLabel mode={consultation.mode} /> -{" "}
                  {formatLabel(consultation.status)}
                </p>
              </section>
            </header>
            {consultation.chiefComplaint && (
              <p className="mt-4 text-sm">
                Reason for visit: {consultation.chiefComplaint}
              </p>
            )}
          </DashboardCard>
          <ClinicalAssessmentCard
            assessment={consultation.clinicalAssessment}
          />
          <section className="flex flex-col gap-6 lg:flex-row lg:items-start">
            <DiagnosesCard diagnoses={consultation.diagnoses} />
            <ConsultationPrescriptionCard
              prescription={consultation.prescription}
            />
          </section>
          {isDoctor && <DoctorNoteCard note={consultation.doctorNote} />}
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
