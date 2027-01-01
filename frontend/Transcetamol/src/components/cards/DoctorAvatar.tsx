import Avatar from "../ui/Avatar";
import { useAuth } from "../../context/AuthContext";
import {
  useProfilePicture,
  usePublicDoctorPicture,
} from "../../hooks/useProfilePicture";
import type { DoctorIdentity } from "../../types/medical";
import { formatFullName } from "../../utils/formatDisplay";

type Props = {
  doctor: (DoctorIdentity & { userId?: string }) | null;
  className?: string;
};

export default function DoctorAvatar({
  doctor,
  className = "h-12 w-12",
}: Props) {
  const { isAuthenticated, isMockAuth } = useAuth();
  const { data: privatePictureSrc } = useProfilePicture(
    isAuthenticated && !isMockAuth ? doctor?.profilePictureId : null,
  );
  const { data: publicPictureSrc } = usePublicDoctorPicture(
    !isAuthenticated ? doctor?.userId : null,
    !isAuthenticated ? doctor?.profilePictureId : null,
  );
  const pictureSrc = isAuthenticated ? privatePictureSrc : publicPictureSrc;
  const alt = doctor
    ? `Dr. ${formatFullName(doctor.firstName, doctor.lastName, "Doctor")}`
    : "Doctor";

  return (
    <Avatar
      src={pictureSrc}
      firstName={doctor?.firstName ?? ""}
      lastName={doctor?.lastName ?? ""}
      alt={alt}
      className={className}
    />
  );
}
