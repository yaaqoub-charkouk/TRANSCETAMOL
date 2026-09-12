import { ArrowRight, HardDriveUpload, Plus } from "lucide-react";
import DashboardCard from "../../components/ui/DashboardCard";
import Button from "../../components/ui/Button";
import PrescriptionCard from "../../components/ui/patient/PrescriptionCard";
import { getDaysRemaining } from "../../utils/getDaysRemaining";

export function AllSection() {
  return (
    <>
      <article className="flex flex-col gap-3 lg:grid lg:grid-cols-2 lg:gap-6">
        <DashboardCard className="flex flex-col gap-3">
          <div className="flex justify-between">
            <h4 className="font-heading text-lg">Active Prescriptions</h4>
            <Button size="sm" variant="secondary" className="gap-2 underline">
              View all
              <ArrowRight className="h-3 w-3" />
            </Button>
          </div>
          <PrescriptionCard
            title="Amoxicillin 500mg"
            prescription="Twice daily — 10 days"
            status="active"
            date={new Date("2026-08-25")}
            days={getDaysRemaining(new Date(), new Date("2026-09-25"), 10)}
            doctor="Dr. Sarah Smith"
            addStatus={true}
          />
          <PrescriptionCard
            title="Metformin 850mg"
            prescription="Once daily with meals — 30 days"
            status="active"
            date={new Date("2026-08-15")}
            days={14}
            doctor="Dr. Robert Chen"
            addStatus={true}
          />
          <PrescriptionCard
            title="Azithromycin 250mg"
            prescription="Once daily — 5 days"
            status="expired"
            date={new Date("2026-03-18")}
            doctor="Dr. Robert Chen"
            addStatus={true}
          />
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
    </>
  );
}

export function PrescriptionsSection() {
  return (
    <article className="grid gap-6 lg:grid-cols-2">
      <DashboardCard>
        <div className="flex flex-col gap-3">
          <div className="flex justify-between">
            <h3 className="font-heading text-lg">Active Prescriptions</h3>
            <p className="text-sm text-gray-400">Total: 3</p>
          </div>
          <PrescriptionCard
            title="Amoxicillin 500mg"
            prescription="Twice daily — 10 days"
            status="active"
            date={new Date("2026-08-25")}
            days={getDaysRemaining(new Date(), new Date("2026-09-25"), 10)}
            doctor="Dr. Sarah Smith"
          />
          <PrescriptionCard
            title="Metformin 850mg"
            prescription="Once daily with meals — 30 days"
            status="active"
            date={new Date("2026-08-15")}
            days={14}
            doctor="Dr. Robert Chen"
          />
          <PrescriptionCard
            title="Paracetamol 1000mg"
            prescription="Every 6 hours as needed — 7 days"
            status="active"
            date={new Date("2026-08-30")}
            days={3}
            doctor="Dr. Emily Taylor"
          />
        </div>
      </DashboardCard>
      <DashboardCard>
        <div className="flex flex-col gap-3">
          <div className="flex justify-between">
            <h3 className="font-heading text-lg">Expired Prescriptions</h3>
            <p className="text-sm text-gray-400">Total: 3</p>
          </div>
          <PrescriptionCard
            title="Ibuprofen 400mg"
            prescription="Three times daily — 5 days"
            status="expired"
            date={new Date("2026-05-10")}
            doctor="Dr. Sarah Smith"
          />
          <PrescriptionCard
            title="Azithromycin 250mg"
            prescription="Once daily — 5 days"
            status="expired"
            date={new Date("2026-03-18")}
            doctor="Dr. Robert Chen"
          />
          <PrescriptionCard
            title="Omeprazole 20mg"
            prescription="Once daily before breakfast — 14 days"
            status="expired"
            date={new Date("2026-01-05")}
            doctor="Dr. Michael Vance"
          />
        </div>
      </DashboardCard>
    </article>
  );
}

export function AllergiesSection() {
  return (
    <>
      <h1>Allergies Section</h1>
    </>
  );
}

export function DocumentsSection() {
  return (
    <>
      <h1>Document Section</h1>
    </>
  );
}
