import { LayoutDashboard, ShieldCheck, Users } from "lucide-react";
import Dashboard from "../../pages/Dashboard";
import type { NavSection } from "../../types/nav";
import { ROLES } from "../../types";

const adminSidebarSections: NavSection[] = [
  {
    title: "ADMINISTRATION",
    links: [
      { label: "Dashboard", href: "/admin/dashboard", icon: LayoutDashboard },
      { label: "Users", href: "/admin/users", icon: Users },
      { label: "Family Requests", href: "/admin/family", icon: Users },
      {
        label: "Doctor Verification",
        href: "/admin/verification",
        icon: ShieldCheck,
      },
    ],
  },
];

export default function AdminView() {
  return <Dashboard sections={adminSidebarSections} role={ROLES.ADMIN} />;
}
