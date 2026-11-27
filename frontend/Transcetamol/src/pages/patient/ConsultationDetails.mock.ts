import type { ConsultationDetailsResponse } from "../../types/medical";
import { mockConsultations } from "./Consultations.mock";
import { mockPrescriptions } from "./Prescriptions.mock";

export const mockConsultationDetails: ConsultationDetailsResponse[] =
  mockConsultations.map((visit) => {
    const rx = mockPrescriptions.find(
      (record) => record.consultationId === visit.id,
    );
    const assessed = visit.id === "3b36b888-1d3d-5b7e-91ef-1ec6bcbbe594";
    const createdAt = visit.startedAt;
    return {
      ...visit,
      patient: {
        id: "demo-patient",
        firstName: "Demo",
        lastName: "Patient",
        email: "patient@example.test",
        profilePictureId: null,
      },
      doctorNote: null,
      clinicalAssessment: assessed
        ? {
            id: "demo-assessment",
            subjectiveNotes:
              "Patient reports shoulder discomfort when reaching overhead.",
            objectiveFindings: "Movement reviewed during the video visit.",
            assessmentSummary:
              "Shoulder symptoms discussed. Follow-up assessment planned.",
            createdAt,
            updatedAt: createdAt,
          }
        : null,
      diagnoses: assessed
        ? [
            {
              id: "demo-diagnosis",
              code: null,
              label: "Shoulder pain",
              primary: true,
              status: "SUSPECTED",
              severity: "MILD",
              description: "Discomfort with overhead movement.",
              createdAt,
            },
          ]
        : [],
      prescription: rx
        ? {
            id: rx.id,
            status: rx.status,
            validUntil: rx.validUntil,
            generalInstructions: rx.generalInstructions,
            createdAt: rx.createdAt,
            updatedAt: rx.updatedAt,
            items: assessed
              ? [
                  {
                    id: "demo-item",
                    type: "PHYSIOTHERAPY",
                    label: "Shoulder mobility assessment",
                    details: "Initial assessment",
                    dosage: null,
                    dosageUnit: null,
                    frequency: null,
                    duration: null,
                    route: null,
                    quantity: 1,
                    instructions: null,
                    priority: null,
                    createdAt: rx.createdAt,
                  },
                ]
              : [],
          }
        : null,
    };
  });
