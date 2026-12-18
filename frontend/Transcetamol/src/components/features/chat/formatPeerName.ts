import type { ChatParticipant } from "../../../types/medical";

export function formatPeerName(peer: ChatParticipant): string {
  const fullName = [peer.firstName, peer.lastName].filter(Boolean).join(" ");
  if (peer.role === "DOCTOR") {
    return fullName ? `Dr. ${fullName}` : "Doctor";
  }
  return fullName || "Patient";
}
