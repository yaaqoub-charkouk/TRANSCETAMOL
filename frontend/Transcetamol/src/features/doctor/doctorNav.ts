import type { NavSection } from "../../types/nav";
import {
  Users,
  CalendarHeart,
  FolderHeart,
  Pill,
  Brain,
  MessagesSquare,
  ShieldCheck,
  Settings,
  CircleGauge,
} from "lucide-react";

export const doctorSidebarSections: NavSection[] = [
  {
    title: "CLINICAL",
    links: [
      { label: "Dashboard", href: "/doctor/dashboard", icon: CircleGauge },
      {
        label: "My Patients",
        href: "/doctor/patients",
        icon: Users,
        badge: 12,
      },
      {
        label: "Appointments",
        href: "/doctor/appointments",
        icon: CalendarHeart,
      },
      { label: "Medical Records", href: "/doctor/records", icon: FolderHeart },
      { label: "Prescriptions", href: "/doctor/prescriptions", icon: Pill },
    ],
  },
  {
    title: "TOOLS",
    links: [
      { label: "AI Assistant", href: "/doctor/ai", icon: Brain },
      { label: "Chat", href: "/doctor/chat", icon: MessagesSquare, badge: 1 },
      { label: "Verify Account", href: "/doctor/verify", icon: ShieldCheck },
    ],
  },
  {
    title: "ACCOUNT",
    links: [{ label: "Settings", href: "/doctor/settings", icon: Settings }],
  },
];
