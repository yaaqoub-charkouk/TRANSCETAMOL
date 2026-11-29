import type { Page } from "../../hooks/usePagination";
import type {
  TreatmentResponse,
  TreatmentOverviewResponse,
} from "../../types/medical";

export const mockTreatments: TreatmentResponse[] = [
  {
    id: "6f38078e-f54c-4cb5-8ee5-9280e5516843",
    title: "Amoxicillin 500mg",
    description: null,
    status: "ACTIVE",
    currentInstructions: "Twice daily — 10 days",
    diagnosisId: null,
    diagnosisLabel: null,
    startDate: "2026-08-25",
    endDate: null,
    createdAt: "2026-08-25T09:00:00",
    updatedAt: "2026-08-25T09:00:00",
  },
  {
    id: "f44c8c6c-4ebf-40f1-ab04-beb7ce232db8",
    title: "Metformin 850mg",
    description: null,
    status: "ACTIVE",
    currentInstructions: "Once daily with meals — 30 days",
    diagnosisId: null,
    diagnosisLabel: null,
    startDate: "2026-08-15",
    endDate: null,
    createdAt: "2026-08-15T09:00:00",
    updatedAt: "2026-08-15T09:00:00",
  },
  {
    id: "ae16301c-70a9-41a3-9c9e-8e5ef7c23b82",
    title: "Physiotherapy",
    description: null,
    status: "ACTIVE",
    currentInstructions: "Review progress at the next visit.",
    diagnosisId: null,
    diagnosisLabel: null,
    startDate: "2026-08-10",
    endDate: null,
    createdAt: "2026-08-10T09:00:00",
    updatedAt: "2026-08-10T09:00:00",
  },
  {
    id: "0d34dbc3-170d-4184-b0aa-37b72a65d5ae",
    title: "Activity diary",
    description: null,
    status: "ACTIVE",
    currentInstructions: null,
    diagnosisId: null,
    diagnosisLabel: null,
    startDate: "2026-08-05",
    endDate: null,
    createdAt: "2026-08-05T09:00:00",
    updatedAt: "2026-08-05T09:00:00",
  },
  {
    id: "eab48b5e-0300-4554-964a-cbbd34871f58",
    title: "Azithromycin 250mg",
    description: null,
    status: "COMPLETED",
    currentInstructions: "Once daily — 5 days",
    diagnosisId: null,
    diagnosisLabel: null,
    startDate: "2026-03-18",
    endDate: "2026-03-22",
    createdAt: "2026-03-18T09:00:00",
    updatedAt: "2026-03-22T09:00:00",
  },
];

const active = mockTreatments.filter(
  (treatment) => treatment.status === "ACTIVE",
);

export const mockTreatmentOverview = {
  activeTreatmentsCount: active.length,
  activeTreatments: active
    .slice(0, 3)
    .map(
      ({
        id,
        title,
        status,
        startDate,
        currentInstructions,
      }): TreatmentOverviewResponse => ({
        id,
        title,
        status,
        startDate,
        currentInstructions,
      }),
    ),
};

export function getMockTreatmentsPage(page: number, size: number): Page<TreatmentResponse> {
  const totalElements = mockTreatments.length;
  const totalPages = Math.ceil(totalElements / size);
  return {
    content: mockTreatments.slice(page * size, (page + 1) * size),
    number: page,
    size,
    totalElements,
    totalPages,
    first: page === 0,
    last: page + 1 >= totalPages,
  };
}
