import { ApiError } from "../../../../services/api";
import { formatFullName } from "../../../../utils/formatDisplay";

export function getPatientName(
  firstName: string | null | undefined,
  lastName: string | null | undefined,
): string {
  return formatFullName(firstName, lastName, "Unnamed patient");
}

export function getAppointmentActionError(
  error: unknown,
  action: "cancel" | "reschedule" | "request",
): string {
  if (error instanceof ApiError) {
    if (error.status === 403) {
      return "You are not authorized to perform this action.";
    }
    if (error.status === 404) {
      return action === "request"
        ? "This appointment request was not found."
        : "This appointment was not found.";
    }
    if (error.status === 409) {
      if (action === "cancel") {
        return "This appointment cannot be cancelled right now. Resolve any pending reschedule request first.";
      }
      if (action === "reschedule") {
        return "Unable to reschedule to this slot. The slot may be unavailable, too close to start time, or a reschedule request already exists.";
      }
      return "This request can no longer be updated. It may have expired or already been processed.";
    }
    if (error.status === 400 && action === "reschedule") {
      return "Please select a different available slot.";
    }
  }
  return "Something went wrong. Please try again.";
}
