import { useProfilePicture } from "../../../hooks/useProfilePicture";
import Avatar from "../../ui/Avatar";

export interface PersonAvatarProps {
  profilePictureId: string | null | undefined;
  firstName: string | null | undefined;
  lastName: string | null | undefined;
  alt: string;
  className?: string;
}

export default function PersonAvatar({
  profilePictureId,
  firstName,
  lastName,
  alt,
  className,
}: PersonAvatarProps) {
  const avatarQuery = useProfilePicture(profilePictureId);
  return (
    <Avatar
      src={avatarQuery.data}
      firstName={firstName ?? ""}
      lastName={lastName ?? ""}
      alt={alt}
      className={className}
    />
  );
}
