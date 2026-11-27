import { mockTreatmentOverview } from "./Treatments.mock";
import { mockMedicalFolder } from "./MedicalFolder.mock";
import { useAuth } from "../../context/AuthContext";
import { formatLabel } from "../../utils/formatDisplay";
import { mockMedicalReports } from "./MedicalReports.mock";
import type { ConsultationResponse } from "../../types/medical";
import { mockAllergies, mockAllergyOverview } from "./Allergies.mock";
import { mockConsultations } from "./Consultations.mock";
import { mockNextVaccination, mockVaccinations } from "./Vaccinations.mock";
import { mockPrescriptions } from "./Prescriptions.mock";
import {
  CircleHelp,
  CircleMinus,
  CirclePlus,
  Droplet,
  FolderHeart,
  LayoutDashboard,
  CalendarDays,
  Pill,
  FileText,
  ShieldAlert,
  SyringeIcon,
  Files,
  type LucideIcon,
} from "lucide-react";
import Button from "../../components/ui/Button";
import { useMedicalFolder } from "../../hooks/useMedicalFolder";
import DashboardCard from "../../components/cards/DashboardCard";
import { useSearchParams } from "react-router";
import {
  AllergiesSection,
  AllSection,
  ConsultationsSection,
  MedicalReportsSection,
  PrescriptionsSection,
  TreatmentsSection,
  VaccinationsSection,
} from "./MedicalFolderSections";

const latestConsultation =
  mockConsultations.reduce<ConsultationResponse | null>(
    (latest, visit) =>
      latest === null || visit.startedAt > latest.startedAt ? visit : latest,
    null,
  );

const rhDisplay = {
  POSITIVE: { value: "Positive (+)", icon: CirclePlus },
  NEGATIVE: { value: "Negative (−)", icon: CircleMinus },
};

type Tab =
  | "overview"
  | "consultations"
  | "treatments"
  | "prescriptions"
  | "allergies"
  | "vaccinations"
  | "documents";
export default function PatientMedicalFolder() {
  const [params, setParams] = useSearchParams();
  const { isMockAuth } = useAuth();
  const folderQuery = useMedicalFolder();
  const folder = isMockAuth ? mockMedicalFolder : folderQuery.data;
  if (!folder || (!isMockAuth && folderQuery.isError)) {
    return (
      <section className="space-y-6">
        <h2 className="text-ink font-heading text-3xl font-bold">
          My Medical Folder
        </h2>
        {folderQuery.isError ? (
          <div className="space-y-3">
            <p role="alert">Couldn&apos;t load your medical folder.</p>
            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={() => folderQuery.refetch()}
              disabled={folderQuery.isFetching}
            >
              Retry
            </Button>
          </div>
        ) : folderQuery.isPending ? (
          <p role="status">Loading your medical folder…</p>
        ) : (
          <p>Medical folder unavailable.</p>
        )}
      </section>
    );
  }

  const folderFields = [
    {
      label: "Blood type",
      value: folder.bloodType ?? "Not recorded",
      icon: Droplet,
    },
    {
      label: "Rh factor",
      ...(folder.rhFactor
        ? rhDisplay[folder.rhFactor]
        : { value: "Not recorded", icon: CircleHelp }),
    },
    {
      label: "Folder status",
      value: formatLabel(folder.status),
      icon: FolderHeart,
    },
  ];
  const setActiveTab = (tab: Tab) => setParams({ tab });
  const getTabClass = ({ isActive }: { isActive: boolean }) =>
    `inline-flex items-center gap-2 whitespace-nowrap px-4 py-2 cursor-pointer transition-all duration-300
    ${isActive ? "border-b-2 border-primary text-primary font-semibold" : "text-ink/60 hover:scale-105 hover:text-ink"}`;
  const tabs: {
    id: Tab;
    label: string;
    icon: LucideIcon;
    component: React.ReactNode;
  }[] = [
    {
      id: "overview",
      label: "Overview",
      icon: LayoutDashboard,
      component: (
        <AllSection
          nextVaccination={mockNextVaccination}
          onViewVaccinations={() => setActiveTab("vaccinations")}
          onViewReports={() => setActiveTab("documents")}
          latestConsultation={latestConsultation}
          {...mockTreatmentOverview}
          {...mockAllergyOverview}
          onViewTreatments={() => setActiveTab("treatments")}
          onViewAllergies={() => setActiveTab("allergies")}
        />
      ),
    },
    {
      id: "consultations",
      label: "Consultations",
      icon: CalendarDays,
      component: <ConsultationsSection consultations={mockConsultations} />,
    },
    {
      id: "treatments",
      label: "Treatments",
      icon: Pill,
      component: <TreatmentsSection />,
    },
    {
      id: "prescriptions",
      label: "Prescriptions",
      icon: FileText,
      component: <PrescriptionsSection prescriptions={mockPrescriptions} />,
    },
    {
      id: "allergies",
      label: "Allergies",
      icon: ShieldAlert,
      component: <AllergiesSection allergies={mockAllergies} />,
    },
    {
      id: "vaccinations",
      label: "Vaccinations",
      icon: SyringeIcon,
      component: <VaccinationsSection vaccinations={mockVaccinations} />,
    },
    {
      id: "documents",
      label: "Medical Reports",
      icon: Files,
      component: <MedicalReportsSection reports={mockMedicalReports} />,
    },
  ];
  const selectedTab =
    tabs.find((tab) => tab.id === params.get("tab")) ?? tabs[0];
  return (
    <section className="space-y-6">
      <header className="space-y-4">
        <h2 className="text-ink font-heading text-3xl font-bold">
          My Medical Folder
        </h2>
        <div className="grid gap-4 sm:grid-cols-3">
          {folderFields.map(({ label, value, icon: Icon }) => (
            <DashboardCard key={label} className="flex items-center gap-3">
              <span className="bg-secondary text-primary inline-flex h-10 w-10 shrink-0 items-center justify-center rounded-xl">
                <Icon size={20} aria-hidden="true" />
              </span>
              <dl>
                <dt className="text-sm text-gray-500">{label}</dt>
                <dd className="font-heading text-xl font-semibold">{value}</dd>
              </dl>
            </DashboardCard>
          ))}
        </div>
      </header>
      <ul className="flex gap-6 overflow-x-auto border-b border-stone-200">
        {tabs.map(({ id, label, icon: Icon }) => (
          <li key={id}>
            <button
              type="button"
              aria-current={selectedTab.id === id ? "page" : undefined}
              className={getTabClass({ isActive: selectedTab.id === id })}
              onClick={() => setActiveTab(id)}
            >
              <Icon size={16} aria-hidden="true" />
              {label}
            </button>
          </li>
        ))}
      </ul>
      {isMockAuth || selectedTab.id === "treatments" ? (
        selectedTab.component
      ) : (
        <DashboardCard>{selectedTab.label} is not yet connected.</DashboardCard>
      )}
    </section>
  );
}
