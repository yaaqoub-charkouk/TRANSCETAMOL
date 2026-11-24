import { mockAllergies, mockAllergyOverview } from "./Allergies.mock";
import { mockConsultations } from "./Consultations.mock";
import { mockPrescriptions } from "./Prescriptions.mock";
import {
  HardDriveUpload,
  LayoutDashboard,
  CalendarDays,
  Pill,
  FileText,
  ShieldAlert,
  Files,
  type LucideIcon,
} from "lucide-react";
import Button from "../../components/ui/Button";
import { useSearchParams } from "react-router";
import {
  AllergiesSection,
  AllSection,
  ConsultationsSection,
  DocumentsSection,
  PrescriptionsSection,
  TreatmentsSection,
} from "./MedicalFolderSections";

type Tab =
  | "all"
  | "consultations"
  | "treatments"
  | "prescriptions"
  | "allergies"
  | "documents";
//TODO: complete this page
export default function PatientMedicalFolder() {
  const [params, setParams] = useSearchParams();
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
      id: "all",
      label: "Overview",
      icon: LayoutDashboard,
      component: (
        <AllSection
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
      id: "documents",
      label: "Documents",
      icon: Files,
      component: <DocumentsSection />,
    },
  ];
  const activeTab =
    tabs.find((tab) => tab.id === params.get("tab"))?.id ?? "all";
  return (
    <section className="space-y-6">
      <article className="flex flex-col gap-3 lg:flex-row lg:items-center lg:justify-between">
        <div className="flex flex-col gap-3">
          <h2 className="text-ink font-heading text-3xl font-bold">
            My Medical Folder
          </h2>
        </div>
        <Button variant="primary" size="md" className="gap-2">
          <HardDriveUpload className="h-5 w-5" />
          Upload Medical Record
        </Button>
      </article>
      <ul className="flex gap-6 overflow-x-auto border-b border-stone-200">
        {tabs.map(({ id, label, icon: Icon }) => (
          <li key={id}>
            <button
              type="button"
              aria-current={activeTab === id ? "page" : undefined}
              className={getTabClass({ isActive: activeTab === id })}
              onClick={() => setActiveTab(id)}
            >
              <Icon size={16} aria-hidden="true" />
              {label}
            </button>
          </li>
        ))}
      </ul>
      {tabs.find((tab) => tab.id === activeTab)?.component}
      {/* {activeTab === "all" && (
        <AllSection onViewTreatments={() => setActiveTab("treatments")} />
      )}
      {activeTab === "consultations" && (
        <ConsultationsSection consultations={mockConsultations} />
      )}
      {activeTab === "treatments" && <TreatmentsSection />}
      {activeTab === "prescriptions" && (
        <PrescriptionsSection prescriptions={mockPrescriptions} />
      )}
      {activeTab === "allergies" && <AllergiesSection />}
      {activeTab === "documents" && <DocumentsSection />} */}
    </section>
  );
}
