import { useRef } from "react";
import { Camera, Pencil } from "lucide-react";
import { useAuth } from "../context/AuthContext";
import DashboardCard from "../components/cards/DashboardCard";
import Button from "../components/ui/Button";
import type { User } from "../types";
import { useProfilePicture } from "../hooks/useProfilePicture";
import AvatarUpload from "../components/ui/form/AvatarUpload";

const MAX_FILE_SIZE_MB = 5;

export default function ProfilePictureUpload({
  profile,
  onFileSelected,
}: {
  profile: User;
  onFileSelected: (file: File) => void;
}) {
  const { role } = useAuth();
  const inputRef = useRef<HTMLInputElement>(null);
  const { data: pictureUrl, isLoading: isPictureLoading } = useProfilePicture(
    profile.profilePictureId,
  );

  return (
    <DashboardCard className="border-border flex flex-col items-center gap-5 border sm:flex-row">
      <div className="relative shrink-0">
        <AvatarUpload
          inputRef={inputRef}
          firstName={profile.firstName}
          lastName={profile.lastName}
          src={pictureUrl}
          alt={`${profile.firstName} ${profile.lastName}`}
          className="bg-primary/70 h-24 w-24 cursor-pointer text-3xl hover:brightness-95"
          maxSizeMB={MAX_FILE_SIZE_MB}
          onChange={onFileSelected}
        />
        <button
          type="button"
          aria-label="Choose profile picture"
          onClick={() => inputRef.current?.click()}
          className="border-border text-ink absolute right-0 bottom-0 cursor-pointer rounded-full border bg-white p-2 shadow-sm"
        >
          <Camera size={16} />
        </button>
      </div>
      <div className="min-w-0 flex-1 space-y-1 text-center sm:text-left">
        <h2 className="font-heading text-ink text-xl font-bold">
          {profile.firstName} {profile.lastName}
        </h2>
        <p className="text-ink/60 text-sm wrap-anywhere">{profile.email}</p>
        {role && (
          <span className="bg-primary/10 text-primary inline-flex rounded-full px-3 py-1 text-xs font-semibold capitalize">
            {role.replaceAll("_", " ").toLowerCase()}
          </span>
        )}
        {isPictureLoading && (
          <p className="text-ink/60 text-xs">Loading photo...</p>
        )}
      </div>
      <Button
        type="button"
        variant="outline"
        size="sm"
        className="gap-2"
        onClick={() => inputRef.current?.click()}
      >
        <Pencil size={15} /> Change photo
      </Button>
    </DashboardCard>
  );
}
