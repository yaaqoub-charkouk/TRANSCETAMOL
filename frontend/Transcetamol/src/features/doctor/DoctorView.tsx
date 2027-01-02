import type { ReactNode } from "react";
import { doctorSidebarSections } from "./doctorNav";
import Dashboard from "../../pages/Dashboard";
import { ROLES } from "../../types/index";
import { useDoctorPatientConversation } from "../../hooks/useDoctorPatientConversation";

export default function DoctorView({ children }: { children?: ReactNode }) {
  const { data } = useDoctorPatientConversation();
  const unreadChatCount = data?.totalUnreadMessages ?? 0;

  const sections = doctorSidebarSections.map((section) => ({
    ...section,
    links: section.links.map((link) =>
      link.href === "/doctor/chat"
        ? { ...link, badge: unreadChatCount > 0 ? unreadChatCount : undefined }
        : link,
    ),
  }));

  return (
    <Dashboard sections={sections} role={ROLES.DOCTOR}>
      {children}
    </Dashboard>
  );
}
