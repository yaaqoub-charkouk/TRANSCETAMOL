import MedicalReportRow from "../../components/cards/MedicalReportRow";
import VaccinationCard from "../../components/cards/VaccinationCard";
import AllergySeverityBadge from "../../components/cards/AllergySeverityBadge";
import AllergyCard from "../../components/cards/AllergyCard";
import { ArrowRight } from "lucide-react";
import DashboardCard from "../../components/cards/DashboardCard";
import Button from "../../components/ui/Button";
import Pending from "../../components/ui/Pending";
import TreatmentCard from "../../components/cards/TreatmentCard";
import PrescriptionCard from "../../components/cards/PrescriptionCard";
import ConsultationCard from "../../components/cards/ConsultationCard";
import type {
  AllergyOverviewResponse,
  ConsultationResponse,
  TreatmentOverviewResponse,
  VaccinationOverviewResponse,
} from "../../types/medical";
import { useState, type ReactNode } from "react";
import { mockTreatments } from "./Treatments.mock";
import {
  useMedicalFolderPagination,
  type MedicalFolderItems,
  type SortOption,
} from "../../hooks/usePagination";
import { useAuth } from "../../context/AuthContext";
import { ApiError } from "../../services/api";

import { mockConsultations } from "./Consultations.mock";
import { mockPrescriptions } from "./Prescriptions.mock";
import { mockAllergies } from "./Allergies.mock";
import { mockVaccinations } from "./Vaccinations.mock";
import { mockMedicalReports } from "./MedicalReports.mock";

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
  consultationFromPath,
  onSelectConsultation,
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
  consultationFromPath?: string;
  onSelectConsultation?: (consultationId: string) => void;
}) {
  return (
    <>
      <article className="mb-3 flex flex-col gap-3 lg:grid lg:grid-cols-2 lg:gap-6">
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
              fromPath={consultationFromPath}
              onSelectConsultation={onSelectConsultation}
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

function PaginatedSection<Tab extends keyof MedicalFolderItems>({
  tab,
  mockItems,
  patientId,
  sort,
  children,
}: {
  tab: Tab;
  mockItems: MedicalFolderItems[Tab][];
  patientId?: string;
  sort?: SortOption | SortOption[];
  children: (items: MedicalFolderItems[Tab][]) => ReactNode;
}) {
  const [page, setPage] = useState(0);
  const size = 10;
  const { user, isMockAuth, isAuthenticated } = useAuth();
  const query = useMedicalFolderPagination(tab, page, size, sort, patientId);
  const label = tab === "reports" ? "medical reports" : tab;
  if (!isMockAuth && (!isAuthenticated || !user?.id)) {
    return <p>Sign in to view your {label}.</p>;
  }
  if (!isMockAuth && query.isError) {
    if (query.error instanceof ApiError && query.error.status === 403) {
      return (
        <p role="alert" className="text-status-severe-text text-sm font-medium">
          You don&apos;t have access to view these {label}.
        </p>
      );
    }
    return (
      <div className="space-y-2">
        <p role="alert">Couldn&apos;t load {label}.</p>
        <Button
          type="button"
          size="sm"
          variant="outline"
          disabled={query.isFetching}
          onClick={() => query.refetch()}
        >
          Retry
        </Button>
      </div>
    );
  }
  const items =
    !patientId && isMockAuth
      ? mockItems.slice(page * size, (page + 1) * size)
      : query.data?.content;
  if (!items) {
    return (
      <Pending
        rows={3}
        label={`Loading ${label}`}
        className="border-border rounded-3xl border bg-white p-4 shadow-sm"
      />
    );
  }
  const totalPages =
    !patientId && isMockAuth
      ? Math.ceil(mockItems.length / size)
      : query.data!.totalPages;
  return (
    <>
      {children(items)}
      {totalPages > 0 && (
        <nav
          aria-label={`${label} pages`}
          className="mt-4 flex flex-wrap items-center justify-between gap-2"
        >
          <Button
            type="button"
            size="sm"
            variant="outline"
            disabled={page === 0}
            onClick={() => setPage(page - 1)}
          >
            Previous
          </Button>
          <span aria-live="polite" className="text-sm text-gray-500">
            Page {page + 1} of {totalPages}
          </span>
          <Button
            type="button"
            size="sm"
            variant="outline"
            disabled={page + 1 >= totalPages}
            onClick={() => setPage(page + 1)}
          >
            Next
          </Button>
        </nav>
      )}
    </>
  );
}

export function TreatmentsSection({ patientId }: { patientId?: string }) {
  return (
    <DashboardCard>
      <h3 className="font-heading mb-3 text-lg">Treatment history</h3>
      <PaginatedSection
        tab="treatments"
        mockItems={mockTreatments}
        patientId={patientId}
      >
        {(treatments) =>
          treatments.length === 0 ? (
            <p className="text-sm text-gray-500">No treatments recorded.</p>
          ) : (
            treatments.map((treatment) => (
              <TreatmentCard key={treatment.id} view="full" {...treatment} />
            ))
          )
        }
      </PaginatedSection>
    </DashboardCard>
  );
}

const CONSULTATIONS_SORT: SortOption[] = [
  { field: "status", direction: "desc" },
  { field: "startedAt", direction: "desc" },
];

export function ConsultationsSection({
  patientId,
  consultationFromPath,
  onSelectConsultation,
}: {
  patientId?: string;
  consultationFromPath?: string;
  onSelectConsultation?: (consultationId: string) => void;
}) {
  const fromPath =
    consultationFromPath ??
    (patientId ? `/patient/family/${patientId}/folder` : undefined);
  return (
    <DashboardCard>
      <h3 className="font-heading mb-3 text-lg">Consultations</h3>
      <PaginatedSection
        tab="consultations"
        mockItems={mockConsultations}
        patientId={patientId}
        sort={CONSULTATIONS_SORT}
      >
        {(consultations) =>
          consultations.length === 0 ? (
            <p className="py-3 text-sm text-gray-500">
              No consultations recorded.
            </p>
          ) : (
            <div className="grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-3">
              {consultations.map((consultation) => (
                <ConsultationCard
                  key={consultation.id}
                  consultation={consultation}
                  fromPath={fromPath}
                  onSelectConsultation={onSelectConsultation}
                />
              ))}
            </div>
          )
        }
      </PaginatedSection>
    </DashboardCard>
  );
}

export function PrescriptionsSection({ patientId }: { patientId?: string }) {
  return (
    <DashboardCard>
      <h3 className="font-heading mb-3 text-lg">Prescriptions</h3>
      <PaginatedSection
        tab="prescriptions"
        mockItems={mockPrescriptions}
        patientId={patientId}
      >
        {(prescriptions) =>
          prescriptions.length === 0 ? (
            <p className="py-3 text-sm text-gray-500">
              No prescriptions recorded.
            </p>
          ) : (
            prescriptions.map((prescription) => (
              <PrescriptionCard
                key={prescription.id}
                prescription={prescription}
              />
            ))
          )
        }
      </PaginatedSection>
    </DashboardCard>
  );
}

export function AllergiesSection({ patientId }: { patientId?: string }) {
  return (
    <section className="space-y-3">
      <h3 className="font-heading text-lg">Allergies</h3>
      <PaginatedSection
        tab="allergies"
        mockItems={mockAllergies}
        patientId={patientId}
      >
        {(allergies) =>
          allergies.length === 0 ? (
            <DashboardCard>No allergies recorded.</DashboardCard>
          ) : (
            <div className="grid grid-cols-1 gap-4 md:grid-cols-2 xl:grid-cols-3">
              {allergies.map((allergy) => (
                <AllergyCard key={allergy.id} allergy={allergy} />
              ))}
            </div>
          )
        }
      </PaginatedSection>
    </section>
  );
}

export function VaccinationsSection({ patientId }: { patientId?: string }) {
  return (
    <DashboardCard>
      <h3 className="font-heading text-lg">Vaccinations</h3>
      <PaginatedSection
        tab="vaccinations"
        mockItems={mockVaccinations}
        patientId={patientId}
      >
        {(vaccinations) =>
          vaccinations.length === 0 ? (
            <p className="py-3 text-sm text-gray-500">
              No vaccinations recorded.
            </p>
          ) : (
            <ul className="mt-3">
              {vaccinations.map((vaccination) => (
                <li key={vaccination.id}>
                  <VaccinationCard view="history" vaccination={vaccination} />
                </li>
              ))}
            </ul>
          )
        }
      </PaginatedSection>
    </DashboardCard>
  );
}

export function MedicalReportsSection({ patientId }: { patientId?: string }) {
  return (
    <DashboardCard>
      <h3 className="font-heading text-lg">Medical Reports</h3>
      <PaginatedSection
        tab="reports"
        mockItems={mockMedicalReports}
        patientId={patientId}
      >
        {(reports) =>
          reports.length === 0 ? (
            <p className="py-3 text-sm text-gray-500">
              No medical reports recorded.
            </p>
          ) : (
            <ul className="mt-3">
              {reports.map((report) => (
                <MedicalReportRow key={report.id} report={report} />
              ))}
            </ul>
          )
        }
      </PaginatedSection>
    </DashboardCard>
  );
}
