import type { User } from "../types";
import { useProfilePicture } from "../hooks/useProfilePicture";
import AvatarUpload from "../components/ui/form/AvatarUpload";
import { secureFetch } from "../services/api";
import { useQueryClient } from "@tanstack/react-query";

const MAX_FILE_SIZE = 5 * 1024 * 1024;

export default function ProfilePictureUpload({ profile }: { profile: User }) {
  const { data: pictureUrl, isLoading: isPictureLoading } = useProfilePicture(
    profile.profilePictureId,
  );

  const queryClient = useQueryClient();

  const handleFileSelected = async (file: File) => {
    if (!file) return;
    if (!file.type.startsWith("image/")) {
      alert("Please select an image file");
      return;
    }
    if (file.size > MAX_FILE_SIZE) {
      alert("Please select an image file smaller than 5MB");
      return;
    }

    try {
      if (file) {
        const formData = new FormData();
        formData.append("file", file);
        const uploadResponse = await secureFetch("/files/upload", {
          method: "POST",
          body: formData,
        });
        if (uploadResponse) {
          await secureFetch("/user/users/me/profile-picture", {
            method: "PUT",
            body: JSON.stringify({
              profilePictureId: uploadResponse.id,
            }),
          });
        }
        queryClient.invalidateQueries({
          queryKey: ["profilePicture", profile.profilePictureId],
        });
        queryClient.invalidateQueries({ queryKey: ["currentUser"] });
      }
    } catch (error) {
      console.error("Error uploading profile picture: ", error);
    }
  };

  return (
    <div className="flex flex-col items-center gap-2">
      <AvatarUpload
        firstName={profile.firstName}
        lastName={profile.lastName}
        src={pictureUrl}
        alt={`${profile.firstName} ${profile.lastName}`}
        className="border-border h-28 w-28 cursor-pointer border hover:brightness-95"
        onChange={handleFileSelected}
      />
      {isPictureLoading && (
        <span className="text-xs text-gray-400">Loading photo...</span>
      )}
    </div>
  );
}
