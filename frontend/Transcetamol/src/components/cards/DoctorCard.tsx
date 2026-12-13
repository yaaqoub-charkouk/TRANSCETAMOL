import { Link } from "react-router";
import { BriefcaseMedical } from "lucide-react";
import { useAuth } from "../../context/AuthContext";
import { useProfilePicture } from "../../hooks/useProfilePicture";
import type { DoctorPublicResponse } from "../../types/medical";
import { formatLabel } from "../../utils/formatDisplay";
import Avatar from "../ui/Avatar";
import Button from "../ui/Button";

export type DoctorCardProps = Pick<
  DoctorPublicResponse,
  | "userId"
  | "firstName"
  | "lastName"
  | "specialtyName"
  | "profilePictureId"
  | "yearsExperience"
  | "consultationMode"
>;

export default function DoctorCard({
  userId,
  firstName,
  lastName,
  specialtyName,
  profilePictureId,
  yearsExperience,
  consultationMode,
  className,
}: DoctorCardProps & { className?: string }) {
  const { isAuthenticated, isMockAuth } = useAuth();
  const { data: pictureSrc } = useProfilePicture(
    isAuthenticated && !isMockAuth ? profilePictureId : null,
  );

  return (
    <div
      className={`ring-border flex flex-col justify-between overflow-hidden rounded-3xl bg-white p-6 shadow-sm ring-1 transition-all hover:shadow-md ${className || ""}`}
    >
      <div className="flex items-start gap-4">
        <div className="relative flex h-16 w-16 shrink-0 items-center justify-center rounded-full">
          <Avatar
            src={pictureSrc}
            alt={`Dr. ${firstName} ${lastName}`}
            firstName={firstName}
            lastName={lastName}
            className="h-full w-full rounded-full object-cover"
          />
        </div>
        <div className="flex min-w-0 flex-col">
          <h3 className="text-ink truncate text-lg font-bold">
            Dr. {firstName} {lastName}
          </h3>
          <p className="text-ink/70 text-sm">{specialtyName}</p>
          <div className="text-ink/60 mt-1 flex flex-wrap items-center gap-x-2 gap-y-1 text-xs">
            <span className="inline-flex items-center gap-1">
              <BriefcaseMedical className="text-primary h-3.5 w-3.5" />
              {yearsExperience} yrs
            </span>
            <span>· {formatLabel(consultationMode)}</span>
          </div>
        </div>
      </div>
      <div className="mt-6 flex justify-end">
        <Link to={`/doctors/${userId}`}>
          <Button
            variant="outline"
            className="hover:bg-primary/10 hover:text-primary w-full"
          >
            View Profile
          </Button>
        </Link>
      </div>
    </div>
  );
}
