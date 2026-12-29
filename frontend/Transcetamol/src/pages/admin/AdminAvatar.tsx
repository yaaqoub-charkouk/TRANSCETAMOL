import { useEffect, useState } from "react";
import { useQuery } from "@tanstack/react-query";
import Avatar from "../../components/ui/Avatar";
import { useAuth } from "../../context/AuthContext";
import { secureResponse } from "../../services/api";

export default function AdminAvatar({
  userId,
  name = "",
  className = "h-10 w-10 text-sm",
}: {
  userId?: string | null;
  name?: string;
  className?: string;
}) {
  const { user, isMockAuth } = useAuth();
  const [photo, setPhoto] = useState<{ blob: Blob; url: string }>();
  const [failedUrl, setFailedUrl] = useState("");
  const query = useQuery({
    queryKey: ["admin-profile-picture", user?.id, isMockAuth, userId],
    queryFn: async ({ signal }) => {
      const response = await secureResponse(
        `/files/admin/users/${userId}/profile-picture`,
        { signal },
      );
      return response.blob();
    },
    enabled: !!userId && !isMockAuth,
    retry: false,
    staleTime: 60_000,
    gcTime: 60_000,
  });
  useEffect(() => {
    if (!query.data) return;
    const url = URL.createObjectURL(query.data);
    setPhoto({ blob: query.data, url });
    return () => URL.revokeObjectURL(url);
  }, [query.data]);
  const parts = name
    .replace(/^Dr\.\s*/, "")
    .trim()
    .split(/\s+/);
  const src =
    !query.isError && photo?.blob === query.data && photo?.url !== failedUrl
      ? photo?.url
      : undefined;
  return (
    <span className="shrink-0" onError={() => setFailedUrl(photo?.url || "")}>
      <Avatar
        src={src}
        firstName={parts[0] || ""}
        lastName={parts.slice(1).join(" ")}
        alt={name ? `${name} profile picture` : "Profile picture"}
        className={className}
      />
    </span>
  );
}
