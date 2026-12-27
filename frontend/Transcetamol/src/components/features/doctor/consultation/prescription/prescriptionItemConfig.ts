import type { PrescriptionItemResponse } from "../../../../../types/medical";

export type PrescriptionItemType = PrescriptionItemResponse["type"];

export type PrescriptionOptionalField =
  | "dosage"
  | "dosageUnit"
  | "frequency"
  | "duration"
  | "route"
  | "quantity"
  | "details"
  | "instructions"
  | "priority";

export interface PrescriptionTypeConfig {
  label: string;
  placeholder: string;
  primaryFields: PrescriptionOptionalField[];
  moreFields: PrescriptionOptionalField[];
}

export const PRESCRIPTION_ITEM_TYPES: PrescriptionItemType[] = [
  "MEDICATION",
  "LAB_TEST",
  "IMAGING",
  "DIET",
  "PHYSIOTHERAPY",
  "LIFESTYLE",
  "REFERRAL",
];

export const PRESCRIPTION_TYPE_CONFIG: Record<
  PrescriptionItemType,
  PrescriptionTypeConfig
> = {
  MEDICATION: {
    label: "Medication",
    placeholder: "e.g., Amoxicillin, Metformin",
    primaryFields: [
      "dosage",
      "dosageUnit",
      "frequency",
      "duration",
      "route",
      "instructions",
    ],
    moreFields: ["quantity", "details", "priority"],
  },
  LAB_TEST: {
    label: "Lab test",
    placeholder: "e.g., Complete Blood Count (CBC), HbA1c",
    primaryFields: ["details", "instructions"],
    moreFields: ["frequency", "duration", "priority"],
  },
  IMAGING: {
    label: "Imaging",
    placeholder: "e.g., Chest X-ray, Abdominal ultrasound",
    primaryFields: ["details", "instructions"],
    moreFields: ["priority"],
  },
  DIET: {
    label: "Diet",
    placeholder: "e.g., Low-sodium diet",
    primaryFields: ["details", "duration", "instructions"],
    moreFields: ["priority"],
  },
  PHYSIOTHERAPY: {
    label: "Physiotherapy",
    placeholder: "e.g., Lumbar stabilization exercises",
    primaryFields: ["frequency", "duration", "details", "instructions"],
    moreFields: ["quantity", "priority"],
  },
  LIFESTYLE: {
    label: "Lifestyle",
    placeholder: "e.g., Daily 30-minute brisk walk",
    primaryFields: ["frequency", "duration", "details", "instructions"],
    moreFields: ["priority"],
  },
  REFERRAL: {
    label: "Referral",
    placeholder: "e.g., Cardiology consultation",
    primaryFields: ["details", "instructions"],
    moreFields: ["priority"],
  },
};
