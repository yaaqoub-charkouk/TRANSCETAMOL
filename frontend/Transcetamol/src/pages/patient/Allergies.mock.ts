import type {
  AllergyOverviewResponse,
  AllergyResponse,
} from "../../types/medical";

export const mockAllergies: AllergyResponse[] = [
  {
    id: "d85f8d42-8359-414f-8095-47153eff5801",
    allergen: "Pollen",
    allergyType: "ENVIRONMENTAL",
    reaction: "Sneezing and itchy eyes",
    severity: "MILD",
    clinicalStatus: "ACTIVE",
    verificationStatus: "SUSPECTED",
    discoveredAt: "2026-04-12T10:00:00",
    notes: null,
  },
  {
    id: "40cb724d-9dc8-490b-bbc0-ce34749d56aa",
    allergen: "Peanut",
    allergyType: "FOOD",
    reaction: "Hives and difficulty breathing",
    severity: "SEVERE",
    clinicalStatus: "ACTIVE",
    verificationStatus: "CONFIRMED",
    discoveredAt: null,
    notes: null,
  },
  {
    id: "66cfe5a6-9e97-4ec5-93cf-71aab61bde37",
    allergen: "Egg",
    allergyType: "FOOD",
    reaction: "Hives",
    severity: "MODERATE",
    clinicalStatus: "RESOLVED",
    verificationStatus: "CONFIRMED",
    discoveredAt: "2021-06-08T14:30:00",
    notes: "Marked resolved at follow-up.",
  },
];

const active = mockAllergies.filter(
  (allergy) => allergy.clinicalStatus === "ACTIVE",
);

export const mockAllergyOverview = {
  activeAllergiesCount: active.length,
  activeAllergies: active
    .slice(0, 3)
    .map(({ id, allergen, severity }): AllergyOverviewResponse => ({
      id,
      allergen,
      severity,
    })),
};
