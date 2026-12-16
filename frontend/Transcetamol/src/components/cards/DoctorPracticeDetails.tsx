import { BriefcaseBusiness, MapPin, UserRound, Video } from "lucide-react";
import type { DoctorPublicResponse } from "../../types/medical";

const consultationModes = {
  ONLINE: { label: "Video consultation", icon: Video },
  INPERSON: { label: "In person", icon: UserRound },
  BOTH: { label: "Video & in person", icon: Video },
};

export default function DoctorPracticeDetails({
  doctor,
}: {
  doctor: DoctorPublicResponse;
}) {
  const mode = consultationModes[doctor.consultationMode];
  const ModeIcon = mode?.icon;

  return (
    <ul className="text-ink/80 space-y-2 text-sm">
      {mode && ModeIcon && (
        <li className="flex items-center gap-2">
          <ModeIcon
            size={16}
            className="text-primary/80 shrink-0"
            aria-hidden="true"
          />
          {mode.label}
        </li>
      )}
      {doctor.officeAddress && (
        <li className="flex items-start gap-2">
          <MapPin
            size={16}
            className="text-primary/80 mt-0.5 shrink-0"
            aria-hidden="true"
          />
          <span className="wrap-break-word">{doctor.officeAddress}</span>
        </li>
      )}
      {doctor.yearsExperience != null && (
        <li className="flex items-center gap-2">
          <BriefcaseBusiness
            size={16}
            className="text-primary/80 shrink-0"
            aria-hidden="true"
          />
          {doctor.yearsExperience}{" "}
          {doctor.yearsExperience === 1 ? "year" : "years"} of experience
        </li>
      )}
    </ul>
  );
}
