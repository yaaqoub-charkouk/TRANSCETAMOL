import { useParams } from "react-router";
import DashboardCard from "../../components/cards/DashboardCard";
import Button from "../../components/ui/Button";
import Pending from "../../components/ui/Pending";
import { useAuth } from "../../context/AuthContext";
import DoctorView from "../../features/doctor/DoctorView";
import { useConsultationCompletion } from "../../hooks/useConsultationCompletion";
import { useConsultationDetails } from "../../hooks/useMedicalFolder";
import ConsultationDetails from "../patient/ConsultationDetails";
import ConsultationWorkspacePage from "./ConsultationWorkspacePage";

export default function DoctorConsultationRoute() {
  const { consultationId } = useParams();
  return (
    <DoctorConsultationContent
      key={consultationId ?? "none"}
      consultationId={consultationId}
    />
  );
}

function DoctorConsultationContent({
  consultationId,
}: {
  consultationId: string | undefined;
}) {
  const { user } = useAuth();
  const consultationQuery = useConsultationDetails(consultationId);
  const consultation = consultationQuery.data;
  const completion = useConsultationCompletion({
    consultationId: consultation?.id,
    patientId: consultation?.patient.id,
  });

  if (!consultation && consultationQuery.isLoading) {
    return (
      <DoctorView>
        <DashboardCard>
          <Pending rows={3} label="Loading consultation" />
        </DashboardCard>
      </DoctorView>
    );
  }

  if (!consultation && consultationQuery.isError) {
    return (
      <DoctorView>
        <DashboardCard className="space-y-4">
          <p role="alert" className="text-ink text-sm">
            Couldn&apos;t load this consultation.
          </p>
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
      </DoctorView>
    );
  }

  const isEditableOpenConsultation =
    !!consultation &&
    !!user?.id &&
    consultation.doctor.id === user.id &&
    (consultation.status === "OPEN" || completion.isClosed);

  if (isEditableOpenConsultation) {
    return (
      <ConsultationWorkspacePage
        key={consultation.id}
        consultation={consultation}
        completion={completion}
        refreshError={consultationQuery.isError}
        isRefreshing={consultationQuery.isFetching}
        onRetryRefresh={() => void consultationQuery.refetch()}
      />
    );
  }

  return (
    <DoctorView>
      <ConsultationDetails />
    </DoctorView>
  );
}
