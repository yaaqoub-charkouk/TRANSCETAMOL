import type { NavSection } from "../../types/nav";
import {
  Users,
  AlertTriangle,
  FolderHeart,
  Pill,
  Brain,
  LayoutDashboard,
  UploadCloud,
  CalendarHeart,
  Search,
  MessagesSquare,
} from "lucide-react";

export const patientSidebarSections: NavSection[] = [
  {
    title: "MY HEALTH",
    links: [
      { label: "Dashboard", href: "/patient/dashboard", icon: LayoutDashboard },
      { label: "Medical Folder", href: "/patient/folder", icon: FolderHeart },
      { label: "Prescriptions", href: "/patient/prescriptions", icon: Pill },
      { label: "Allergies", href: "/patient/allergies", icon: AlertTriangle },
      { label: "Upload Documents", href: "/patient/documents", icon: UploadCloud },
    ],
  },
  {
    title: "APPOINTMENTS",
    links: [
      { label: "My Reservations", href: "/patient/reservations", icon: CalendarHeart },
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
      { label: "Chat with Doctor", href: "/patient/chat", icon: MessagesSquare, badge: 2 },
      { label: "Ask AI", href: "/patient/ai", icon: Brain },
    ],
  },
];
