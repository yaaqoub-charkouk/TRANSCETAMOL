import PatientMedicalFolder from "../../../../pages/patient/PatientMedicalFolder";
import Dialog from "../../../ui/Dialog";

export interface MedicalFolderModalProps {
  open: boolean;
  onClose: () => void;
  patientId: string;
  patientName: string;
  onSelectConsultation?: (consultationId: string) => void;
}

export default function MedicalFolderModal({
  open,
  onClose,
  patientId,
  patientName,
  onSelectConsultation,
}: MedicalFolderModalProps) {
  return (
    <Dialog
      open={open}
      onClose={onClose}
      title={`${patientName} — Medical Folder`}
      description="Read-only view during active consultation."
      size="full"
    >
      {open && (
        <PatientMedicalFolder
          patientId={patientId}
          title={patientName}
          consultationFromPath={`/doctor/patients/${patientId}/folder`}
          onSelectConsultation={onSelectConsultation}
          useLocalTab
        />
      )}
    </Dialog>
  );
}
