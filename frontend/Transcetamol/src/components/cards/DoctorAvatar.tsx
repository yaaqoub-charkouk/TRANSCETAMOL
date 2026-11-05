import Avatar from "../ui/Avatar";
import { useProfilePicture } from "../../hooks/useProfilePicture";
import type { DashboardDoctor } from "../../pages/patient/PatientDashboardTypes";

type Props = {
  doctor: DashboardDoctor | null;
};

export default function DoctorAvatar({ doctor }: Props) {
  const { data: pictureSrc } = useProfilePicture(doctor?.profilePictureId);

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
