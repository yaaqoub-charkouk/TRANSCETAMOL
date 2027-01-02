import { ArrowRight, Bot, Plus } from "lucide-react";
import Button from "../../components/ui/Button";
import DashboardCard from "../../components/cards/DashboardCard";
import TreatmentCard from "../../components/cards/TreatmentCard";
import AllergySeverityBadge from "../../components/cards/AllergySeverityBadge";
import Pending from "../../components/ui/Pending";
import { Link, useNavigate } from "react-router";
import { useCurrentUser } from "../../hooks/useUser";
import { useAuth } from "../../context/AuthContext";
import {
  mockAppointments,
  mockQueue,
  mockReminders,
} from "./PatientDashboard.mock";
import { mockAllergyOverview } from "./Allergies.mock";
import { mockTreatmentOverview } from "./Treatments.mock";
import { useMedicalFolderOverview } from "../../hooks/useMedicalFolder";
import QueueCard from "../../components/cards/QueueCard";
import AppointmentsCard from "../../components/cards/AppointmentsCard";
import RemindersCard from "../../components/cards/RemindersCard";

function getGreeting(hour: number) {
  if (hour < 12) return "Good morning";
  if (hour < 18) return "Good afternoon";
  return "Good evening";
}

export default function PatientDashboard() {
  const { isAuthenticated, user: authUser, isMockAuth } = useAuth();
  const { data: user } = useCurrentUser({
    enabled: isAuthenticated && !isMockAuth,
  });
  const overviewQuery = useMedicalFolderOverview(true);
  const navigate = useNavigate();
  const now = new Date();
  const firstName = user?.firstName ?? authUser?.firstName;

  const activeAllergies = isMockAuth
    ? mockAllergyOverview.activeAllergies
    : (overviewQuery.data?.activeAllergies ?? []);
  const activeAllergiesCount = isMockAuth
    ? mockAllergyOverview.activeAllergiesCount
    : (overviewQuery.data?.activeAllergiesCount ?? 0);
  const activeTreatments = isMockAuth
    ? mockTreatmentOverview.activeTreatments
    : (overviewQuery.data?.activeTreatments ?? []);
  const activeTreatmentsCount = isMockAuth
    ? mockTreatmentOverview.activeTreatmentsCount
    : (overviewQuery.data?.activeTreatmentsCount ?? 0);

  const isOverviewLoading = !isMockAuth && overviewQuery.isPending;
  const isOverviewError = !isMockAuth && overviewQuery.isError;

  return (
    <section className="space-y-6">
      <header className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div className="space-y-1">
          <h1 className="font-heading text-ink text-3xl font-bold md:text-4xl">
            {getGreeting(now.getHours())}
            {firstName ? `, ${firstName}` : ""}
          </h1>
          <p className="text-ink/60 text-sm md:text-base">
            {now.toLocaleDateString("en-GB", {
              weekday: "long",
              day: "numeric",
              month: "long",
              year: "numeric",
            })}
          </p>
        </div>
        <Button
          variant="primary"
          size="lg"
          className="gap-2 self-start sm:self-auto"
          onClick={() => navigate("/patient/search")}
        >
          <Plus size={18} /> Find a doctor
        </Button>
      </header>
      {isMockAuth && (
        <>
          <QueueCard section={mockQueue} />
          <div className="grid gap-6 xl:grid-cols-3">
            <div className="min-w-0 xl:col-span-2">
              <AppointmentsCard section={mockAppointments} />
            </div>
            <RemindersCard section={mockReminders} />
          </div>
        </>
      )}
      <div className="grid gap-6 md:grid-cols-2 xl:grid-cols-3">
        <DashboardCard className="border-border flex min-w-0 flex-col gap-4 border">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <h3 className="font-heading text-ink text-lg font-bold">
              Active Treatments
              {!isOverviewLoading && !isOverviewError
                ? ` (${activeTreatmentsCount})`
                : ""}
            </h3>
            <Link
              to="/patient/folder?tab=treatments"
              className="text-primary inline-flex items-center gap-1 text-sm font-semibold hover:underline"
            >
              View all
              <ArrowRight size={14} />
            </Link>
          </div>
          {isOverviewLoading ? (
            <Pending rows={2} label="Loading active treatments" />
          ) : isOverviewError ? (
            <div className="space-y-3">
              <p role="alert" className="text-sm text-gray-500">
                Couldn&apos;t load your active treatments.
              </p>
              <Button
                type="button"
                variant="outline"
                size="sm"
                onClick={() => overviewQuery.refetch()}
                disabled={overviewQuery.isFetching}
              >
                Retry
              </Button>
            </div>
          ) : activeTreatments.length === 0 ? (
            <p className="text-sm text-gray-500">
              No active treatments recorded.
            </p>
          ) : (
            activeTreatments.map(({ id, ...treatment }) => (
              <TreatmentCard key={id} view="compact" {...treatment} />
            ))
          )}
        </DashboardCard>
        <DashboardCard className="border-border flex min-w-0 flex-col gap-4 border">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <h3 className="font-heading text-ink text-lg font-bold">
              Allergies
              {!isOverviewLoading && !isOverviewError
                ? ` (${activeAllergiesCount})`
                : ""}
            </h3>
            <Link
              to="/patient/folder?tab=allergies"
              className="text-primary inline-flex items-center gap-1 text-sm font-semibold hover:underline"
            >
              View all
              <ArrowRight size={14} />
            </Link>
          </div>
          {isOverviewLoading ? (
            <Pending rows={2} label="Loading active allergies" />
          ) : isOverviewError ? (
            <div className="space-y-3">
              <p role="alert" className="text-sm text-gray-500">
                Couldn&apos;t load your active allergies.
              </p>
              <Button
                type="button"
                variant="outline"
                size="sm"
                onClick={() => overviewQuery.refetch()}
                disabled={overviewQuery.isFetching}
              >
                Retry
              </Button>
            </div>
          ) : activeAllergies.length === 0 ? (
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
        <DashboardCard className="border-border flex flex-col items-center justify-center gap-4 border text-center md:col-span-2 xl:col-span-1">
          <div className="bg-primary/10 text-primary rounded-2xl p-3">
            <Bot size={28} />
          </div>
          <div className="space-y-2">
            <h3 className="font-heading text-ink text-xl font-bold">
              Need a quick summary?
            </h3>
            <p className="text-ink/60 text-sm">
              Ask Transcetamol AI about your medical folder, allergies, or
              treatments.
            </p>
          </div>
          <Button
            className="w-full gap-2"
            onClick={() => navigate("/patient/ai")}
          >
            Ask Transcetamol AI <ArrowRight size={16} />
          </Button>
          <Link
            to="/patient/folder"
            className="text-primary inline-flex items-center gap-2 text-sm font-semibold hover:underline"
          >
            Open medical folder <ArrowRight size={14} />
          </Link>
        </DashboardCard>
      </div>
    </section>
  );
}
