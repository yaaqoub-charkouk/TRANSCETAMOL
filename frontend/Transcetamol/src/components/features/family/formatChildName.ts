import { formatFullName } from "../../../utils/formatDisplay";

export function formatChildName(
  firstName: string | null | undefined,
  lastName: string | null | undefined,
): string {
  return formatFullName(firstName, lastName, "Unnamed child");
}
