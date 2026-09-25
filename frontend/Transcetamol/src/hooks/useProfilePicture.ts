import { useQuery } from "@tanstack/react-query";
import keycloak from "../services/keycloak";

async function fetchProfilePicture(fileId: string): Promise<string> {
  try {
    await keycloak.updateToken(30);
  } catch (err) {
    console.error("Error updating token", err);
    keycloak.logout();
    throw new Error("Authentication failed", { cause: err });
  }
  const response = await fetch(
    `${import.meta.env.VITE_API_GATEWAY_URL}/api/files/${fileId}/content`,
    {
      method: "GET",
      headers: {
        Authorization: `Bearer ${keycloak.token}`,
        "X-User-Id": keycloak.tokenParsed?.sub || "",
      },
    },
  );

  if (!response.ok) throw new Error("Failed to fetch profile picture");

  const blob = await response.blob();
  return URL.createObjectURL(blob);
}

export function useProfilePicture(fileId: string | undefined | null) {
  return useQuery({
    queryKey: ["profilePicture", fileId],
    queryFn: () => fetchProfilePicture(fileId!),
    enabled: !!fileId,
    staleTime: 5 * 60 * 1000,
  });
}
