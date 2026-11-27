import { MapPin, Video, type LucideIcon } from "lucide-react";
import type { ConsultationResponse } from "../../types/medical";

type Mode = ConsultationResponse["mode"];

const modeDisplay = {
  ONLINE: { label: "Online", icon: Video },
  IN_PERSON: { label: "In person", icon: MapPin },
} satisfies Record<Mode, { label: string; icon: LucideIcon }>;

export default function ConsultationModeLabel({ mode }: { mode: Mode }) {
  const { label, icon: Icon } = modeDisplay[mode];
  return (
    <span className="inline-flex items-center gap-1.5">
      <Icon size={16} aria-hidden="true" />
      {label}
    </span>
  );
}
