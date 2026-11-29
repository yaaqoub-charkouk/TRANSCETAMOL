import type { ConsultationResponse } from "../../types/medical";

export const mockConsultations: ConsultationResponse[] = [
  {
    id: "3b36b888-1d3d-5b7e-91ef-1ec6bcbbe594",
    doctor: {
      id: "82bb2117-3450-5fcb-959f-deaad7723d57",
      firstName: "Emily",
      lastName: "Taylor",
      specialty: "General medicine",
      profilePictureId: null,
    },
    status: "OPEN",
    mode: "ONLINE",
    chiefComplaint: "Routine follow-up",
    startedAt: "2026-08-30T08:45:00",
    closedAt: null,
  },
  {
    id: "e7d2e6a8-86b4-5d0e-bf1f-1878875f408a",
    doctor: {
      id: "dfb54bb1-f280-5eb3-b126-c9b19db6cb7c",
      firstName: "Sarah",
      lastName: "Smith",
      specialty: "General medicine",
      profilePictureId: null,
    },
    status: "CLOSED",
    mode: "IN_PERSON",
    chiefComplaint: null,
    startedAt: "2026-08-25T08:30:00",
    closedAt: "2026-08-25T09:15:00",
  },
  {
    id: "7426deb1-2fa7-56d2-95a5-01488addd68a",
    doctor: {
      id: "3e99ff73-e76b-5574-8b14-aa14105bebe5",
      firstName: "Robert",
      lastName: "Chen",
      specialty: "Internal medicine",
      profilePictureId: null,
    },
    status: "CLOSED",
    mode: "IN_PERSON",
    chiefComplaint: "Review of recent test results",
    startedAt: "2026-08-15T08:30:00",
    closedAt: "2026-08-15T09:15:00",
  },
];
