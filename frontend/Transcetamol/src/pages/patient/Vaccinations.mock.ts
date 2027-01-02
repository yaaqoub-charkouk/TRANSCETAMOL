import type {
  VaccinationOverviewResponse,
  VaccinationResponse,
} from "../../types/medical";

export const mockVaccinations: VaccinationResponse[] = [
  {
    id: "0bb959fa-80bf-4d85-a65c-f3bdbeeb372a",
    vaccineName: "Seasonal influenza",
    doseNumber: null,
    administrationDate: null,
    nextDueDate: "2026-12-04",
    status: "SCHEDULED",
    notes: null,
  },
  {
    id: "658dc663-33ad-4ff1-a6f7-d4ba607bead9",
    vaccineName: "Hepatitis B",
    doseNumber: 1,
    administrationDate: "2026-11-06",
    nextDueDate: "2026-12-06",
    status: "GIVEN",
    notes: "Recorded at the clinic visit.",
  },
  {
    id: "af92e858-4c70-460d-b1ec-e0fc514ea7ac",
    vaccineName: "Hepatitis A",
    doseNumber: 2,
    administrationDate: "2026-09-15",
    nextDueDate: null,
    status: "COMPLETED",
    notes: null,
  },
  {
    id: "2ad43505-f5d8-4aed-aca5-d50af13874d8",
    vaccineName: "Tetanus booster",
    doseNumber: null,
    administrationDate: null,
    nextDueDate: "2026-10-12",
    status: "OVERDUE",
    notes: null,
  },
];

const scheduledDose = mockVaccinations.find(
  (vaccination) => vaccination.status === "SCHEDULED",
);

export const mockNextVaccination: VaccinationOverviewResponse | null =
  scheduledDose
    ? {
        id: scheduledDose.id,
        vaccineName: scheduledDose.vaccineName,
        nextDueDate: scheduledDose.nextDueDate,
      }
    : null;
