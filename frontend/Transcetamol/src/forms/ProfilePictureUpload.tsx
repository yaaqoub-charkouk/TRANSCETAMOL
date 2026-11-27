import type { User } from "../types";
import { useProfilePicture } from "../hooks/useProfilePicture";
import AvatarUpload from "../components/ui/form/AvatarUpload";

const MAX_FILE_SIZE_MB = 5;


/** Picker only — the parent form decides when to upload. */
export default function ProfilePictureUpload({
  profile,
  onFileSelected,
}: {
  profile: User;
  onFileSelected: (file: File) => void;
}) {
  const { data: pictureUrl, isLoading: isPictureLoading } = useProfilePicture(
    profile.profilePictureId,
  );

  return (
    <div className="flex flex-col items-center gap-2">
      <AvatarUpload
        firstName={profile.firstName}
        lastName={profile.lastName}
        src={pictureUrl}
        alt={`${profile.firstName} ${profile.lastName}`}
        className="border-border h-28 w-28 cursor-pointer border hover:brightness-95"
        maxSizeMB={MAX_FILE_SIZE_MB}
        onChange={onFileSelected}
      />
      {isPictureLoading && (
        <span className="text-xs text-gray-400">Loading photo...</span>
      )}
    </div>
  );
}
