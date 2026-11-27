import MedicalReportRow from "../../components/cards/MedicalReportRow";
import VaccinationCard from "../../components/cards/VaccinationCard";
import AllergySeverityBadge from "../../components/cards/AllergySeverityBadge";
import AllergyCard from "../../components/cards/AllergyCard";
import { ArrowRight } from "lucide-react";
import DashboardCard from "../../components/cards/DashboardCard";
import Button from "../../components/ui/Button";
import TreatmentCard from "../../components/cards/TreatmentCard";
import PrescriptionCard from "../../components/cards/PrescriptionCard";
import ConsultationCard from "../../components/cards/ConsultationCard";
import type {
  AllergyOverviewResponse,
  AllergyResponse,
  ConsultationResponse,
  MedicalReportResponse,
  PrescriptionResponse,
  TreatmentOverviewResponse,
  VaccinationOverviewResponse,
  VaccinationResponse,
} from "../../types/medical";
import { useQuery } from "@tanstack/react-query";
import { useState } from "react";
import { getMockTreatmentsPage } from "./Treatments.mock";
import { getTreatmentsPage } from "../../hooks/usePagination";
import { useAuth } from "../../context/AuthContext";

export function AllSection({
  onViewTreatments,
  onViewAllergies,
  onViewVaccinations,
  onViewReports,
  nextVaccination,
  activeTreatmentsCount,
  activeTreatments,
  activeAllergiesCount,
  activeAllergies,
  latestConsultation,
}: {
  onViewTreatments: () => void;
  onViewAllergies: () => void;
  onViewVaccinations: () => void;
  onViewReports: () => void;
  nextVaccination: VaccinationOverviewResponse | null;
  activeTreatmentsCount: number;
  activeTreatments: TreatmentOverviewResponse[];
  activeAllergiesCount: number;
  activeAllergies: AllergyOverviewResponse[];
  latestConsultation: ConsultationResponse | null;
}) {
  return (
    <>
      <article className="flex flex-col gap-3 lg:grid lg:grid-cols-2 lg:gap-6">
        <DashboardCard className="flex flex-col gap-3">
          <div className="flex justify-between">
            <h4 className="font-heading text-lg">
              Active Treatments ({activeTreatmentsCount})
            </h4>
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
          {activeTreatments.length === 0 ? (
            <p className="text-sm text-gray-500">
              No active treatments recorded.
            </p>
          ) : (
            activeTreatments.map(({ id, ...preview }) => (
              <TreatmentCard key={id} view="compact" {...preview} />
            ))
          )}
        </DashboardCard>
        <DashboardCard className="space-y-3">
          <div className="flex items-center justify-between gap-3">
            <h3 className="font-heading text-lg">
              Active Allergies ({activeAllergiesCount})
            </h3>
            <Button
              size="sm"
              variant="secondary"
              className="gap-2"
              onClick={onViewAllergies}
              aria-label="View all allergies"
            >
              View all <ArrowRight size={16} aria-hidden="true" />
            </Button>
          </div>
          {activeAllergies.length === 0 ? (
            <p className="text-sm text-gray-500">
              No active allergies recorded.
            </p>
          ) : (
            <ul className="divide-y divide-stone-200">
              {activeAllergies.map((allergy) => (
                <li
                  key={allergy.id}
                  className="flex items-center justify-between gap-3 py-2"
                >
                  <span className="font-semibold">{allergy.allergen}</span>
                  <AllergySeverityBadge severity={allergy.severity} />
                </li>
              ))}
            </ul>
          )}
        </DashboardCard>
        <DashboardCard className="space-y-3">
          <div className="flex items-center justify-between gap-3">
            <h3 className="font-heading text-lg">Next Vaccination</h3>
            <Button
              size="sm"
              variant="secondary"
              className="gap-2"
              aria-label="View all vaccinations"
              onClick={onViewVaccinations}
            >
              View all <ArrowRight size={16} aria-hidden="true" />
            </Button>
          </div>
          {nextVaccination ? (
            <VaccinationCard view="overview" vaccination={nextVaccination} />
          ) : (
            <p className="text-sm text-gray-500">No upcoming vaccination.</p>
          )}
        </DashboardCard>
        <DashboardCard className="space-y-3">
          <h3 className="font-heading text-lg">Latest Consultation</h3>
          {latestConsultation ? (
            <ConsultationCard
              consultation={latestConsultation}
              fromTab="overview"
            />
          ) : (
            <p className="text-sm text-gray-500">No consultations recorded.</p>
          )}
        </DashboardCard>
      </article>
      <Button
        type="button"
        size="sm"
        variant="secondary"
        className="gap-2"
        onClick={onViewReports}
      >
        View medical reports <ArrowRight size={16} aria-hidden="true" />
      </Button>
    </>
  );
}

const treatmentsPageSize = 10;

export function TreatmentsSection() {
  const [page, setPage] = useState(0);
  const { user, isMockAuth, isAuthenticated } = useAuth();
  const userId = user?.id;
  const query = useQuery({
    queryKey: [
      "medical-folder",
      userId,
      "treatments",
      "page",
      page,
      treatmentsPageSize,
    ],
    queryFn: () => getTreatmentsPage(page, treatmentsPageSize),
    enabled: isAuthenticated && !isMockAuth && !!userId,
  });
  const result = isMockAuth
    ? getMockTreatmentsPage(page, treatmentsPageSize)
    : query.data;

  return (
    <DashboardCard>
      <h3 className="font-heading mb-3 text-lg">Treatment history</h3>
      {!isMockAuth && (!isAuthenticated || !userId) ? (
        <p>Sign in to view your treatments.</p>
      ) : !isMockAuth && query.isError ? (
        <div className="space-y-2">
          <p role="alert">Couldn&apos;t load your treatments.</p>
          <Button
            type="button"
            size="sm"
            variant="outline"
            onClick={() => query.refetch()}
            disabled={query.isFetching}
          >
            Retry
          </Button>
        </div>
      ) : !result ? (
        <p role="status">Loading treatments…</p>
      ) : (
        <>
          {result.content.length === 0 ? (
            <p className="text-sm text-gray-500">No treatments recorded.</p>
          ) : (
            result.content.map((treatment) => (
              <TreatmentCard key={treatment.id} view="full" {...treatment} />
            ))
          )}
          {result.totalPages > 0 && (
            <nav
              aria-label="Treatment history pages"
              className="mt-4 flex flex-wrap items-center justify-between gap-2"
            >
              <Button
                type="button"
                size="sm"
                variant="outline"
                disabled={result.first}
                onClick={() => setPage(result.number - 1)}
              >
                Previous
              </Button>
              <span aria-live="polite" className="text-sm text-gray-500">
                Page {result.number + 1} of {result.totalPages}
              </span>
              <Button
                type="button"
                size="sm"
                variant="outline"
                disabled={result.last}
                onClick={() => setPage(result.number + 1)}
              >
                Next
              </Button>
            </nav>
          )}
        </>
      )}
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
      <h3 className="font-heading mb-3 text-lg">Consultations</h3>
      {consultations.length === 0 ? (
        <p className="py-3 text-sm text-gray-500">No consultations recorded.</p>
      ) : (
        <div className="grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-3">
          {consultations.map((consultation) => (
            <ConsultationCard
              key={consultation.id}
              consultation={consultation}
            />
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
      <h3 className="font-heading mb-3 text-lg">Prescriptions</h3>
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

export function AllergiesSection({
  allergies,
}: {
  allergies: AllergyResponse[];
}) {
  return (
    <section className="space-y-3">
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

export function VaccinationsSection({
  vaccinations,
}: {
  vaccinations: VaccinationResponse[];
}) {
  return (
    <DashboardCard>
      <h3 className="font-heading text-lg">Vaccinations</h3>
      {vaccinations.length === 0 ? (
        <p className="py-3 text-sm text-gray-500">No vaccinations recorded.</p>
      ) : (
        <ul className="mt-3">
          {vaccinations.map((vaccination) => (
            <li key={vaccination.id}>
              <VaccinationCard view="history" vaccination={vaccination} />
            </li>
          ))}
        </ul>
      )}
    </DashboardCard>
  );
}

export function MedicalReportsSection({
  reports,
}: {
  reports: MedicalReportResponse[];
}) {
  return (
    <DashboardCard>
      <h3 className="font-heading text-lg">Medical Reports</h3>
      {reports.length === 0 ? (
        <p className="py-3 text-sm text-gray-500">
          No medical reports recorded.
        </p>
      ) : (
        <ul className="mt-3">
          {reports.map((report) => (
            <MedicalReportRow key={report.id} report={report} />
          ))}
        </ul>
      )}
    </DashboardCard>
  );
}
