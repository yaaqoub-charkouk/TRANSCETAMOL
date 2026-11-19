import { ArrowRight, Plus } from "lucide-react";
import Button from "../../components/ui/Button";
import DashboardCard from "../../components/cards/DashboardCard";
import AiChatWidget from "../../components/features/AiChatWidget";
import PrescriptionCard from "../../components/cards/PrescriptionCard";
import { getDaysRemaining } from "../../utils/getDaysRemaining";
import { useCurrentUser } from "../../hooks/useUser";
import { useAuth } from "../../context/AuthContext";
import { mockAppointments, mockQueue, mockReminders } from "./PatientDashboard.mock";
import QueueCard from "../../components/cards/QueueCard";
import AppointmentsCard from "../../components/cards/AppointmentsCard";
import RemindersCard from "../../components/cards/RemindersCard";

export default function PatientDashboard() {
  const { isAuthenticated, user: authUser, isMockAuth } = useAuth();
  const { data: user } = useCurrentUser({
    enabled: isAuthenticated && !isMockAuth,
  });
  console.log("User fields: ", user);
  console.log("auth User fields: ", authUser);

  return (
    <section className="space-y-6">
      <article className="flex flex-col gap-3 lg:flex-row lg:items-center lg:justify-between">
        <div className="flex flex-col gap-3">
          <h2 className="text-ink font-heading text-3xl font-bold">
            Good morning, {authUser?.firstName}
          </h2>
          <span className="text-sm text-gray-400">
            {new Date()
              .toLocaleString("en-GB", {
                dateStyle: "full",
                timeStyle: "short",
              })
              .substring(0, 26)}
          </span>
        </div>
        <Button variant="primary" size="lg" className="gap-2">
          <Plus className="h-5 w-5" />
          Book an appointment
        </Button>
      </article>
      {isMockAuth && <QueueCard section={mockQueue} />}
      {isMockAuth && <AppointmentsCard section={mockAppointments} />}
      {isMockAuth && <RemindersCard section={mockReminders} />}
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
        <DashboardCard className="flex flex-col gap-3">
          <div className="flex items-center justify-between">
            <h3 className="font-heading text-lg">Active Prescriptions</h3>
            <Button
              size="sm"
              variant="secondary"
              className="gap-2 px-0 underline"
            >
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
      </article>
      <DashboardCard>
        <AiChatWidget messages={[]}></AiChatWidget>
      </DashboardCard>
    </section>
  );
}
