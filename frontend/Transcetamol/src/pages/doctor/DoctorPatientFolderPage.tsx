import { AlertCircle, Bot, MessageSquare } from "lucide-react";
import { useNavigate, useParams } from "react-router";
import Button from "../../components/ui/Button";
import { useDoctorPatients } from "../../hooks/useDoctorPatients";
import { useOpenConversation } from "../../hooks/useOpenConversation";
import NotFound from "../NotFound";
import PatientMedicalFolder from "../patient/PatientMedicalFolder";

export interface DoctorPatientFolderPageProps {
  patientId?: string;
  showBackLink?: boolean;
  fromPath?: string;
}

export default function DoctorPatientFolderPage({
  patientId: patientIdProp,
  showBackLink = true,
  fromPath,
}: DoctorPatientFolderPageProps) {
  const params = useParams();
  const navigate = useNavigate();
  const patientId = patientIdProp ?? params.patientId;
  const { data: patientsPage } = useDoctorPatients({
    status: "ACTIVE",
    page: 0,
    size: 100,
  });
  const openConversation = useOpenConversation();

  if (!patientId) return <NotFound />;

  const patient = patientsPage?.content.find(
    (item) => item.patientId === patientId,
  );
  const fullName = patient
    ? `${patient.patientFirstName ?? ""} ${patient.patientLastName ?? ""}`.trim()
    : "";
  const title = fullName
    ? `${fullName}'s Medical Folder`
    : "Patient Medical Folder";
  const folderPath = fromPath ?? `/doctor/patients/${patientId}/folder`;

  const handleOpenChat = () => {
    openConversation.mutate(patientId, {
      onSuccess: (conversation) => {
        navigate("/doctor/chat", {
          state: { conversationId: conversation.id },
        });
      },
    });
  };

  return (
    <div className="space-y-4">
      {openConversation.isError && (
        <div
          role="alert"
          className="bg-status-severe-bg text-status-severe-text flex items-center gap-2 rounded-2xl px-4 py-3 text-xs font-medium"
        >
          <AlertCircle size={15} aria-hidden="true" className="shrink-0" />
          <span>Couldn&apos;t open the conversation. Please try again.</span>
        </div>
      )}

      <PatientMedicalFolder
        patientId={patientId}
        title={title}
        backTo={
          showBackLink
            ? { to: "/doctor/patients", label: "Back to My Patients" }
            : undefined
        }
        consultationFromPath={folderPath}
        headerMeta={
          patient?.primaryDoctor ? (
            <span className="bg-primary/10 text-primary rounded-full px-2.5 py-1 text-xs font-semibold">
              Primary doctor
            </span>
          ) : undefined
        }
        headerActions={
          <>
            <Button
              type="button"
              variant="outline"
              size="sm"
              disabled={openConversation.isPending}
              onClick={handleOpenChat}
              className="gap-1.5"
            >
              <MessageSquare size={14} aria-hidden="true" />
              {openConversation.isPending ? "Opening..." : "Chat"}
            </Button>
            <Button
              type="button"
              variant="primary"
              size="sm"
              onClick={() => navigate("/doctor/ai", { state: { patientId } })}
              className="gap-1.5"
            >
              <Bot size={14} aria-hidden="true" />
              Ask AI
            </Button>
          </>
        }
      />
    </div>
  );
}
