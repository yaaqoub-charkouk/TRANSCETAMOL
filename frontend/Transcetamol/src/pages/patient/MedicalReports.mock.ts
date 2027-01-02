import type { MedicalReportResponse } from "../../types/medical";

export const mockMedicalReports: MedicalReportResponse[] = [
  {
    id: "38ab4fea-f0e6-4386-9938-d6487b6a1b34",
    originalFileName:
      "laboratory-results-follow-up-consultation-november-2026.pdf",
    contentType: "application/pdf",
    documentType: "LAB_RESULT",
    title: "Laboratory results",
    description: "Results from the November follow-up visit.",
    fileId: "9e96a4d8-a582-465b-b2a4-95c276f911bd",
    createdAt: "2026-11-18T10:30:00",
  },
  {
    id: "1cf8fa56-be94-462d-889e-10d3080baaef",
    originalFileName: "shoulder-imaging-report.pdf",
    contentType: "application/pdf",
    documentType: "IMAGING",
    title: "Shoulder imaging report",
    description: null,
    fileId: "41815954-dbac-4042-8464-79c0c4f64036",
    createdAt: "2026-10-12T15:00:00",
  },
  {
    id: "a561f03f-8e43-4b68-b9d0-bbf164177593",
    originalFileName: "consultation-summary.pdf",
    contentType: "application/pdf",
    documentType: "CLINICAL_NOTE",
    title: "Consultation summary",
    description: "Patient copy of the visit summary.",
    fileId: "55685596-d972-43b4-8c3e-545e317d675e",
    createdAt: "2026-08-30T10:00:00",
  },
];
