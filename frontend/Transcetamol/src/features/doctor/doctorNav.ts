import type { NavSection } from "../../types/nav";
import {
  Users,
  CalendarHeart,
  Stethoscope,
  Brain,
  MessagesSquare,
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
      },
      {
        label: "Appointments",
        href: "/doctor/appointments",
        icon: CalendarHeart,
      },
      {
        label: "Consultations",
        href: "/doctor/consultations",
        icon: Stethoscope,
      },
    ],
  },
  {
    title: "TOOLS",
    links: [
      { label: "AI Assistant", href: "/doctor/ai", icon: Brain },
      { label: "Chat", href: "/doctor/chat", icon: MessagesSquare },
    ],
  },
  {
    title: "ACCOUNT",
    links: [{ label: "Settings", href: "/doctor/settings", icon: Settings }],
  },
];
