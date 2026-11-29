import { secureFetch } from "../services/api";


export async function uploadProfilePicture(file: File) {
  const formData = new FormData();
  formData.append("file", file);
  const uploadResponse = await secureFetch("/files/upload", {
    method: "POST",
    body: formData,
  });
  if (!uploadResponse?.id) throw new Error("Failed to upload profile picture");
  await secureFetch("/user/users/me/profile-picture", {
    method: "PUT",
    body: JSON.stringify({ profilePictureId: uploadResponse.id }),
  });
}