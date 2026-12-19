import Avatar from "../ui/Avatar";
import { useAuth } from "../../context/AuthContext";
import { useProfilePicture } from "../../hooks/useProfilePicture";
import type { DoctorIdentity } from "../../types/medical";

type Props = {
  doctor: DoctorIdentity | null;
};

export default function DoctorAvatar({ doctor }: Props) {
  const { isAuthenticated, isMockAuth } = useAuth();
  const { data: pictureSrc } = useProfilePicture(
    isAuthenticated && !isMockAuth ? doctor?.profilePictureId : null,
  );

  return (
    <Avatar
      src={pictureSrc}
      firstName={doctor?.firstName ?? ""}
      lastName={doctor?.lastName ?? ""}
      alt={doctor ? `Dr. ${doctor.firstName} ${doctor.lastName}` : "Doctor"}
      className="h-12 w-12"
    />
  );
}
