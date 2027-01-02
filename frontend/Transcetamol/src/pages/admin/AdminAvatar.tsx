import Avatar from "../../components/ui/Avatar";
import { useAdminProfilePicture } from "../../hooks/useProfilePicture";

export default function AdminAvatar({
  userId,
  name = "",
  className = "h-10 w-10 text-sm",
}: {
  userId?: string | null;
  name?: string;
  className?: string;
}) {
  const { data: pictureSrc } = useAdminProfilePicture(userId);
  const parts = name
    .replace(/^Dr\.\s*/, "")
    .trim()
    .split(/\s+/);

  return (
    <Avatar
      src={pictureSrc}
      firstName={parts[0] || ""}
      lastName={parts.slice(1).join(" ")}
      alt={name ? `${name} profile picture` : "Profile picture"}
      className={className}
    />
  );
}
