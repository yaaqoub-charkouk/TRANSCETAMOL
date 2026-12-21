import { useParams } from "react-router";
import { formatChildName } from "../../components/features/family/formatChildName";
import { useMyChildren } from "../../hooks/useFamily";
import NotFound from "../NotFound";
import PatientMedicalFolder from "./PatientMedicalFolder";

export default function ChildMedicalFolderPage() {
  const { childId } = useParams();
  const { data: children } = useMyChildren();

  if (!childId) return <NotFound />;

  const child = children?.find((item) => item.patientId === childId);
  const title = child
    ? `${formatChildName(child.patientFirstName, child.patientLastName)}'s Medical Folder`
    : "Child's Medical Folder";

  return (
    <PatientMedicalFolder
      patientId={childId}
      title={title}
      backTo={{ to: "/patient/family", label: "Back to My Family" }}
    />
  );
}
