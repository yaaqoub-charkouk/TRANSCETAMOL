import { useQuery } from "@tanstack/react-query";
import keycloak from "../services/keycloak";
import { ApiError, secureResponse } from "../services/api";

export async function fetchFile(fileId: string): Promise<Blob> {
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
  return blob;
}

export async function fetchPublicDoctorPicture(
  doctorId: string,
  signal?: AbortSignal,
): Promise<Blob | null> {
  const response = await fetch(
    `${import.meta.env.VITE_API_GATEWAY_URL}/api/user/doctors/${doctorId}/profile-picture`,
    { method: "GET", signal },
  );

  if (response.status === 404) return null;
  if (!response.ok) {
    throw new Error("Failed to fetch public doctor profile picture");
  }

  return response.blob();
}

export function usePublicDoctorPicture(
  doctorId: string | undefined | null,
  profilePictureId: string | undefined | null,
) {
  return useQuery<string | undefined>({
    queryKey: ["publicDoctorPicture", doctorId, profilePictureId],
    queryFn: async ({ signal }) => {
      const blob = await fetchPublicDoctorPicture(doctorId!, signal);
      return blob ? URL.createObjectURL(blob) : undefined;
    },
    enabled: Boolean(doctorId && profilePictureId),
    staleTime: 5 * 60 * 1000,
  });
}

export async function fetchAdminProfilePicture(
  userId: string,
  signal?: AbortSignal,
): Promise<Blob | null> {
  try {
    const response = await secureResponse(
      `/files/admin/users/${userId}/profile-picture`,
      { signal },
    );
    return await response.blob();
  } catch (error) {
    if (error instanceof ApiError && error.status === 404) {
      return null;
    }
    throw error;
  }
}

export function useAdminProfilePicture(userId: string | undefined | null) {
  return useQuery<string | undefined>({
    queryKey: ["adminProfilePicture", userId],
    queryFn: async ({ signal }) => {
      const blob = await fetchAdminProfilePicture(userId!, signal);
      return blob ? URL.createObjectURL(blob) : undefined;
    },
    enabled: Boolean(userId),
    retry: false,
    staleTime: 5 * 60 * 1000,
  });
}

export function useProfilePicture(fileId: string | undefined | null) {
  return useQuery({
    queryKey: ["profilePicture", fileId],
    queryFn: async () => URL.createObjectURL(await fetchFile(fileId!)),
    enabled: !!fileId,
    staleTime: 5 * 60 * 1000,
  });
}

export function useFileFetch(fileId: string) {
  return useQuery({
    queryKey: ["files", fileId],
    queryFn: () => fetchFile(fileId),
    enabled: !!fileId,
    staleTime: 10 * 60 * 1000,
  });
}
