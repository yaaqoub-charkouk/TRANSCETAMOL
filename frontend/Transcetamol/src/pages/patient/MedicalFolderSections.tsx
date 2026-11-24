import AllergySeverityBadge from "../../components/cards/AllergySeverityBadge";
import AllergyCard from "../../components/cards/AllergyCard";
import { ArrowRight, HardDriveUpload } from "lucide-react";
import DashboardCard from "../../components/cards/DashboardCard";
import Button from "../../components/ui/Button";
import TreatmentCard from "../../components/cards/TreatmentCard";
import PrescriptionCard from "../../components/cards/PrescriptionCard";
import ConsultationCard from "../../components/cards/ConsultationCard";
import type { AllergyOverviewResponse, AllergyResponse, ConsultationResponse, PrescriptionResponse } from "../../types/medical";

export function AllSection({
  onViewTreatments,
  onViewAllergies,
  activeAllergiesCount,
  activeAllergies,
}: {
  onViewTreatments: () => void;
  onViewAllergies: () => void;
  activeAllergiesCount: number;
  activeAllergies: AllergyOverviewResponse[];
}) {
  return (
    <>
      <article className="flex flex-col gap-3 lg:grid lg:grid-cols-2 lg:gap-6">
        <DashboardCard className="flex flex-col gap-3">
          <div className="flex justify-between">
            <h4 className="font-heading text-lg">Active Treatments</h4>
            <Button
              onClick={onViewTreatments}
              size="sm"
              variant="secondary"
              className="gap-2 underline"
            >
              View all
              <ArrowRight className="h-3 w-3" />
            </Button>
          </div>
          <TreatmentCard
            title="Amoxicillin 500mg"
            currentInstructions="Twice daily — 10 days"
            status="ACTIVE"
            startDate="2026-08-25"
          />
          <TreatmentCard
            title="Metformin 850mg"
            currentInstructions="Once daily with meals — 30 days"
            status="ACTIVE"
            startDate="2026-08-15"
          />
        </DashboardCard>
        <DashboardCard className="space-y-3">
          <div className="flex items-center justify-between gap-3">
            <h3 className="font-heading text-lg">Active Allergies ({activeAllergiesCount})</h3>
            <Button size="sm" variant="secondary" className="gap-2" onClick={onViewAllergies} aria-label="View all allergies">
              View all <ArrowRight size={16} aria-hidden="true" />
            </Button>
          </div>
          {activeAllergies.length === 0 ? (
            <p className="text-sm text-gray-500">No active allergies recorded.</p>
          ) : (
            <ul className="divide-y divide-stone-200">
              {activeAllergies.map((allergy) => (
                <li key={allergy.id} className="flex items-center justify-between gap-3 py-2">
                  <span className="font-semibold">{allergy.allergen}</span>
                  <AllergySeverityBadge severity={allergy.severity} />
                </li>
              ))}
            </ul>
          )}
        </DashboardCard>
      </article>
      <DashboardCard>
        <div className="flex flex-col gap-3">
          <div className="flex justify-between">
            <h3 className="font-heading text-lg">Documents</h3>
            <Button
              variant="ghost"
              size="sm"
              className="w-fit gap-2 border-2 border-stone-200"
            >
              <HardDriveUpload className="h-5 w-5" />
              Upload
            </Button>
          </div>
        </div>
      </DashboardCard>
    </>
  );
}

export function TreatmentsSection() {
  return (
    <DashboardCard>
      <h3 className="font-heading text-lg">Treatment history</h3>
      <TreatmentCard
        view="full"
        title="Amoxicillin 500mg"
        currentInstructions="Twice daily — 10 days"
        status="ACTIVE"
        startDate="2026-08-25"
      />
      <TreatmentCard
        view="full"
        title="Metformin 850mg"
        currentInstructions="Once daily with meals — 30 days"
        status="ACTIVE"
        startDate="2026-08-15"
      />
      <TreatmentCard
        view="full"
        title="Azithromycin 250mg"
        currentInstructions="Once daily — 5 days"
        status="COMPLETED"
        startDate="2026-03-18"
        endDate="2026-03-22"
      />
    </DashboardCard>
  );
}

export function ConsultationsSection({
  consultations,
}: {
  consultations: ConsultationResponse[];
}) {
  return (
    <DashboardCard>
      <h3 className="font-heading text-lg">Consultations</h3>
      {consultations.length === 0 ? (
        <p className="py-3 text-sm text-gray-500">No consultations recorded.</p>
      ) : (
        <div className="mt-4 grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-3">
          {consultations.map((consultation) => (
            <ConsultationCard key={consultation.id} consultation={consultation} />
          ))}
        </div>
      )}
    </DashboardCard>
  );
}

export function PrescriptionsSection({
  prescriptions,
}: {
  prescriptions: PrescriptionResponse[];
}) {
  return (
    <DashboardCard>
      <h3 className="font-heading text-lg">Prescriptions</h3>
      {prescriptions.length === 0 ? (
        <p className="py-3 text-sm text-gray-500">No prescriptions recorded.</p>
      ) : (
        prescriptions.map((prescription) => (
          <PrescriptionCard key={prescription.id} prescription={prescription} />
        ))
      )}
    </DashboardCard>
  );
}

export function AllergiesSection({ allergies }: { allergies: AllergyResponse[] }) {
  return (
    <section className="space-y-4">
      <h3 className="font-heading text-lg">Allergies</h3>
      {allergies.length === 0 ? (
        <DashboardCard>No allergies recorded.</DashboardCard>
      ) : (
        <div className="grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-3">
          {allergies.map((allergy) => (
            <AllergyCard key={allergy.id} allergy={allergy} />
          ))}
        </div>
      )}
    </section>
  );
}

export function DocumentsSection() {
  return (
    <>
      <h1>Document Section</h1>
    </>
  );
}
