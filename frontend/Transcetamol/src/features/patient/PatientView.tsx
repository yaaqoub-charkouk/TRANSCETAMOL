import { patientSidebarSections } from "./PatientNav";
import Dashboard from "../../pages/Dashboard";
import { ROLES } from "../../types/index";
import { useDoctorPatientConversation } from "../../hooks/useDoctorPatientConversation";

export default function PatientView() {
  const { data } = useDoctorPatientConversation();
  const unreadChatCount = data?.totalUnreadMessages ?? 0;

  const sections = patientSidebarSections.map((section) => ({
    ...section,
    links: section.links.map((link) =>
      link.href === "/patient/chat"
        ? { ...link, badge: unreadChatCount > 0 ? unreadChatCount : undefined }
        : link,
    ),
  }));

  return <Dashboard sections={sections} role={ROLES.PATIENT} />;
}
