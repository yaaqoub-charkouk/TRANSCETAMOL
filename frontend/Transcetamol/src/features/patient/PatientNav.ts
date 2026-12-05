import type { NavSection } from "../../types/nav";
import {
  Users,
  FolderHeart,
  Brain,
  LayoutDashboard,
  CalendarHeart,
  Search,
  MessagesSquare,
  Stethoscope,
} from "lucide-react";

export const patientSidebarSections: NavSection[] = [
  {
    title: "MY HEALTH",
    links: [
      { label: "Dashboard", href: "/patient/dashboard", icon: LayoutDashboard },
      { label: "My Doctors", href: "/patient/my-doctors", icon: Stethoscope },
      { label: "Medical Folder", href: "/patient/folder", icon: FolderHeart },
    ],
  },
  {
    title: "APPOINTMENTS",
    links: [
      {
        label: "My Reservations",
        href: "/patient/reservations",
        icon: CalendarHeart,
      },
      { label: "Find a Doctor", href: "/patient/search", icon: Search },
    ],
  },
  {
    title: "FAMILY",
    links: [
      { label: "Children's Profiles", href: "/patient/family", icon: Users },
    ],
  },
  {
    title: "SUPPORT",
    links: [
      {
        label: "Chat with Doctor",
        href: "/patient/chat",
        icon: MessagesSquare,
        badge: 2,
      },
      { label: "Ask AI", href: "/patient/ai", icon: Brain },
    ],
  },
];
