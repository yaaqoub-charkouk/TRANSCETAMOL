export function formatChildName(
  firstName: string | null | undefined,
  lastName: string | null | undefined,
): string {
  const full = `${firstName ?? ""} ${lastName ?? ""}`.trim();
  return full || "Unnamed child";
}
