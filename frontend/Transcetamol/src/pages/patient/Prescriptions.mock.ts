import type { PrescriptionResponse } from "../../types/medical";

export const mockPrescriptions: PrescriptionResponse[] = [
  {
    id: "49efc425-4996-5550-bb9c-422a5d2a4e6d",
    consultationId: "3b36b888-1d3d-5b7e-91ef-1ec6bcbbe594",
    doctor: {
      id: "82bb2117-3450-5fcb-959f-deaad7723d57",
      firstName: "Emily",
      lastName: "Taylor",
      specialty: "General medicine",
      profilePictureId: null,
    },
    status: "DRAFT",
    generalInstructions: null,
    validUntil: null,
    createdAt: "2026-08-30T09:00:00",
    updatedAt: "2026-08-30T09:00:00",
  },
  {
    id: "ee4577af-55e5-538a-89aa-721bc84c5573",
    consultationId: "e7d2e6a8-86b4-5d0e-bf1f-1878875f408a",
    doctor: {
      id: "dfb54bb1-f280-5eb3-b126-c9b19db6cb7c",
      firstName: "Sarah",
      lastName: "Smith",
      specialty: "General medicine",
      profilePictureId: null,
    },
    status: "FINAL",
    generalInstructions: "Review at your follow-up appointment.",
    validUntil: "2026-09-25",
    createdAt: "2026-08-25T09:00:00",
    updatedAt: "2026-08-25T09:00:00",
  },
  {
    id: "fe1b68f9-5b95-5c46-9561-4bec6ed41a01",
    consultationId: "7426deb1-2fa7-56d2-95a5-01488addd68a",
    doctor: {
      id: "3e99ff73-e76b-5574-8b14-aa14105bebe5",
      firstName: "Robert",
      lastName: "Chen",
      specialty: "Internal medicine",
      profilePictureId: null,
    },
    status: "CANCELLED",
    generalInstructions: null,
    validUntil: null,
    createdAt: "2026-08-15T09:00:00",
    updatedAt: "2026-08-15T09:00:00",
  },
];
