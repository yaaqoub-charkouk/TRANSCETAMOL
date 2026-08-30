import { ArrowRight, Plus, HardDriveUpload } from "lucide-react";
import Button from "../../components/ui/Button";
import DashboardCard from "../../components/ui/DashboardCard";
import AiChatWidget from "../../components/ui/AiChatWidget";

//TODO: complete this page
export default function PatientMedicalFolder() {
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
          Upload Medical Records
        </Button>
      </article>
      <ul className="flex gap-6 px-4 py-2 border-b-2 border-stone-200">
        <li>All</li>
        <li>Prescriptions</li>
        <li>Allergies</li>
        <li>Documents</li>
      </ul>
      <article className="flex flex-col gap-3 lg:grid lg:grid-cols-2 lg:gap-6">
        <DashboardCard>
          <div className="flex justify-between">
            <h3 className="font-heading text-lg">Allergies</h3>
            <Button size="sm" variant="secondary" className="gap-2">
              <Plus className="h-3 w-3" />
              Add
            </Button>
          </div>
        </DashboardCard>
        <DashboardCard>
          <div className="flex justify-between">
            <h3 className="font-heading text-lg">Active Prescriptions</h3>
            <Button size="sm" variant="secondary" className="gap-2 underline">
              View all
              <ArrowRight className="h-3 w-3" />
            </Button>
          </div>
        </DashboardCard>
      </article>
      <DashboardCard>
        <AiChatWidget messages={[]}></AiChatWidget>
      </DashboardCard>
    </section>
  );
}
