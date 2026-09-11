import { HardDriveUpload } from "lucide-react";
import Button from "../../components/ui/Button";
import { useState } from "react";
import {
  AllergiesSection,
  AllSection,
  DocumentsSection,
  PrescriptionsSection,
} from "./MedicalFolderSections";

type Tab = "all" | "prescriptions" | "allergies" | "documents";
//TODO: complete this page
export default function PatientMedicalFolder() {
  const [activeTab, setActiveTab] = useState<Tab>("all");
  const getTabClass = ({ isActive }: { isActive: boolean }) =>
    `px-4 py-2 cursor-pointer transition-all duration-300
    ${isActive ? "border-b-2 border-primary text-primary font-semibold" : "text-ink/60 hover:scale-105 hover:text-ink"}`;
  const tabs: { id: Tab; label: string }[] = [
    { id: "all", label: "All" },
    { id: "prescriptions", label: "Prescriptions" },
    { id: "allergies", label: "Allergies" },
    { id: "documents", label: "Documents" },
  ];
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
      <ul className="flex gap-6 border-b border-stone-200">
        {tabs.map((tab) => (
          <li
            key={tab.id}
            className={getTabClass({ isActive: activeTab === tab.id })}
            onClick={() => setActiveTab(tab.id)}
          >
            {tab.label}
          </li>
        ))}
      </ul>
      {activeTab === "all" && <AllSection />}
      {activeTab === "prescriptions" && <PrescriptionsSection />}
      {activeTab === "allergies" && <AllergiesSection />}
      {activeTab === "documents" && <DocumentsSection />}
    </section>
  );
}
