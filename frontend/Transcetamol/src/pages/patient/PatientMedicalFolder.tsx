import { useState } from "react";
import { mockTreatmentOverview } from "./Treatments.mock";
import Pending from "../../components/ui/Pending";
import { mockMedicalFolder } from "./MedicalFolder.mock";
import { useAuth } from "../../context/AuthContext";
import { formatLabel } from "../../utils/formatDisplay";
import type { ConsultationResponse } from "../../types/medical";
import { mockAllergyOverview } from "./Allergies.mock";
import { mockConsultations } from "./Consultations.mock";
import { mockNextVaccination } from "./Vaccinations.mock";
import {
  ArrowLeft,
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
import {
  useMedicalFolder,
  useMedicalFolderOverview,
} from "../../hooks/useMedicalFolder";
import DashboardCard from "../../components/cards/DashboardCard";
import { Link, useSearchParams } from "react-router";
import { ApiError } from "../../services/api";
import {
  AllergiesSection,
  AllSection,
  ConsultationsSection,
  MedicalReportsSection,
  PrescriptionsSection,
  TreatmentsSection,
  VaccinationsSection,
} from "./MedicalFolderSections";
import NotFound from "../NotFound";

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
export interface PatientMedicalFolderProps {
  patientId?: string;
  title?: string;
  backTo?: { to: string; label: string };
  consultationFromPath?: string;
  onSelectConsultation?: (consultationId: string) => void;
  headerMeta?: React.ReactNode;
  headerActions?: React.ReactNode;
  useLocalTab?: boolean;
}

export default function PatientMedicalFolder({
  patientId,
  title = "My Medical Folder",
  backTo,
  consultationFromPath: consultationFromPathProp,
  onSelectConsultation,
  headerMeta,
  headerActions,
  useLocalTab = false,
}: PatientMedicalFolderProps) {
  const [params, setParams] = useSearchParams();
  const [localTab, setLocalTab] = useState<Tab>("overview");
  const { isMockAuth } = useAuth();
  const folderQuery = useMedicalFolder(patientId);
  const activeTab = useLocalTab ? localTab : (params.get("tab") ?? "overview");
  const overviewQuery = useMedicalFolderOverview(
    activeTab === "overview",
    patientId,
  );
  const useMock = !patientId && isMockAuth;
  const folder = useMock ? mockMedicalFolder : folderQuery.data;
  const isForbidden =
    folderQuery.isError &&
    folderQuery.error instanceof ApiError &&
    folderQuery.error.status === 403;

  if (!folder || (!useMock && folderQuery.isError)) {
    return (
      <section className="space-y-6">
        <div className="space-y-2">
          {backTo && (
            <Link
              to={backTo.to}
              className="text-ink/60 hover:text-ink inline-flex items-center gap-1.5 text-sm font-medium transition-colors"
            >
              <ArrowLeft size={16} aria-hidden="true" />
              {backTo.label}
            </Link>
          )}
          <h2 className="text-ink font-heading text-3xl font-bold">{title}</h2>
        </div>
        {isForbidden ? (
          <DashboardCard className="space-y-3">
            <p
              role="alert"
              className="text-status-severe-text text-sm font-semibold"
            >
              You don&apos;t have access to this medical folder.
            </p>
            {backTo && (
              <Link
                to={backTo.to}
                className="text-primary inline-flex items-center gap-1.5 text-sm font-semibold hover:underline"
              >
                <ArrowLeft size={15} aria-hidden="true" />
                {backTo.label}
              </Link>
            )}
          </DashboardCard>
        ) : folderQuery.isError ? (
          <div className="space-y-3">
            <p role="alert">Couldn&apos;t load the medical folder.</p>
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
          <DashboardCard>
            <Pending rows={3} label="Loading medical folder" />
          </DashboardCard>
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
  const setActiveTab = (tab: Tab) =>
    useLocalTab ? setLocalTab(tab) : setParams({ tab });
  const getTabClass = ({ isActive }: { isActive: boolean }) =>
    `inline-flex items-center gap-2 whitespace-nowrap px-4 py-2 cursor-pointer transition-all duration-300
    ${isActive ? "border-b-2 border-primary text-primary font-semibold" : "text-ink/60 hover:scale-105 hover:text-ink"}`;

  const overview = useMock
    ? {
        ...mockTreatmentOverview,
        ...mockAllergyOverview,
        nextVaccination: mockNextVaccination,
        latestConsultation,
      }
    : overviewQuery.data;

  const consultationFromPath =
    consultationFromPathProp ??
    (patientId ? `/patient/family/${patientId}/folder` : undefined);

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
      component: overview ? (
        <AllSection
          {...overview}
          consultationFromPath={consultationFromPath}
          onSelectConsultation={onSelectConsultation}
          onViewVaccinations={() => setActiveTab("vaccinations")}
          onViewReports={() => setActiveTab("documents")}
          onViewTreatments={() => setActiveTab("treatments")}
          onViewAllergies={() => setActiveTab("allergies")}
        />
      ) : overviewQuery.isError ? (
        <DashboardCard>
          <p role="alert">Couldn&apos;t load the overview.</p>
          <Button
            onClick={() => overviewQuery.refetch()}
            disabled={overviewQuery.isFetching}
          >
            Retry
          </Button>
        </DashboardCard>
      ) : overviewQuery.isPending ? (
        <DashboardCard>
          <Pending rows={3} label="Loading overview" />
        </DashboardCard>
      ) : (
        <p>Overview unavailable.</p>
      ),
    },
    {
      id: "consultations",
      label: "Consultations",
      icon: CalendarDays,
      component: (
        <ConsultationsSection
          patientId={patientId}
          consultationFromPath={consultationFromPath}
          onSelectConsultation={onSelectConsultation}
        />
      ),
    },
    {
      id: "treatments",
      label: "Treatments",
      icon: Pill,
      component: <TreatmentsSection patientId={patientId} />,
    },
    {
      id: "prescriptions",
      label: "Prescriptions",
      icon: FileText,
      component: <PrescriptionsSection patientId={patientId} />,
    },
    {
      id: "allergies",
      label: "Allergies",
      icon: ShieldAlert,
      component: <AllergiesSection patientId={patientId} />,
    },
    {
      id: "vaccinations",
      label: "Vaccinations",
      icon: SyringeIcon,
      component: <VaccinationsSection patientId={patientId} />,
    },
    {
      id: "documents",
      label: "Medical Reports",
      icon: Files,
      component: <MedicalReportsSection patientId={patientId} />,
    },
  ];

  const selectedTab = tabs.find((tab) => tab.id === activeTab);
  if (!selectedTab) return <NotFound />;

  return (
    <section className="space-y-6">
      <header className="space-y-4">
        <div className="flex flex-wrap items-end justify-between gap-4">
          <div className="space-y-2">
            {backTo && (
              <Link
                to={backTo.to}
                className="text-ink/60 hover:text-ink inline-flex items-center gap-1.5 text-sm font-medium transition-colors"
              >
                <ArrowLeft size={16} aria-hidden="true" />
                {backTo.label}
              </Link>
            )}
            <div className="flex flex-wrap items-center gap-2.5">
              <h2 className="text-ink font-heading text-3xl font-bold">
                {title}
              </h2>
              {headerMeta}
            </div>
          </div>
          {headerActions && (
            <div className="flex flex-wrap items-center gap-2">
              {headerActions}
            </div>
          )}
        </div>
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
      {useMock || selectedTab.id !== "overview" ? (
        selectedTab.component
      ) : (
        <DashboardCard>{selectedTab.component}</DashboardCard>
      )}
    </section>
  );
}
