import { ArrowRight, Plus, HardDriveUpload } from "lucide-react";
import Button from "../../components/ui/Button";
import DashboardCard from "../../components/ui/DashboardCard";
import { useState } from "react";

type Tab = "all" | "prescriptions" | "allergies" | "documents";
//TODO: complete this page
export default function PatientMedicalFolder() {
  const [activeTab, setActiveTab] = useState<Tab>("all");
  const getTabClass = ({ isActive }: { isActive: boolean }) =>
    `px-4 py-2 cursor-pointer transition-colors
    ${isActive ? "border-b-2 border-primary text-primary font-semibold" : "text-ink/70 hover:text-ink"}`;
    const tabs: {id: Tab, label: string}[] =[
      {id: 'all', label: 'All'},
      {id: 'prescriptions', label: 'Prescriptions'},
      {id: 'allergies', label: 'Allergies'},
      {id: 'documents', label: 'Documents'},
    ]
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
      <article className="flex flex-col gap-3 lg:grid lg:grid-cols-2 lg:gap-6">
        <DashboardCard>
          <div className="flex justify-between">
            <h3 className="font-heading text-lg">Active Prescriptions</h3>
            <Button size="sm" variant="secondary" className="gap-2 underline">
              View all
              <ArrowRight className="h-3 w-3" />
            </Button>
          </div>
        </DashboardCard>
        <DashboardCard>
          <div className="flex flex-col gap-3">
            <h3 className="font-heading text-lg">Allergies</h3>
            <Button
              size="sm"
              variant="ghost"
              className="gap-2 border-2 border-stone-200"
            >
              <Plus className="h-3 w-3" />
              Add Allergy
            </Button>
          </div>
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
    </section>
  );
}
