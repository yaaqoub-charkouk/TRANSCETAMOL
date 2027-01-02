import {
  HeartHandshake,
  LayoutDashboard,
  ShieldCheck,
  Users,
} from "lucide-react";
import type { NavSection } from "../../types/nav";

export const adminSidebarSections: NavSection[] = [
  {
    title: "ADMINISTRATION",
    links: [
      { label: "Dashboard", href: "/admin/dashboard", icon: LayoutDashboard },
      { label: "Users", href: "/admin/users", icon: Users },
      {
        label: "Family Requests",
        href: "/admin/family",
        icon: HeartHandshake,
      },
      {
        label: "Doctor Verification",
        href: "/admin/verification",
        icon: ShieldCheck,
      },
    ],
  },
];
