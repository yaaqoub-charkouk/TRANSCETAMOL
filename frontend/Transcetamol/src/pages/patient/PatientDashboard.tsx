import { ArrowRight, Plus } from "lucide-react";
import Button from "../../components/ui/Button";
import DashboardCard from "../../components/cards/DashboardCard";
import AiChatWidget from "../../components/features/AiChatWidget";
import TreatmentCard from "../../components/cards/TreatmentCard";
import AllergySeverityBadge from "../../components/cards/AllergySeverityBadge";
import Pending from "../../components/ui/Pending";
import { Link } from "react-router";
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
      <article className="flex flex-col gap-3 lg:flex-row lg:items-center lg:justify-between">
        <div className="flex flex-col gap-3">
          <h2 className="text-ink font-heading text-3xl font-bold">
            {getGreeting(now.getHours())}
            {firstName ? `, ${firstName}` : ""}
          </h2>
          <span className="text-sm text-gray-400">
            {now
              .toLocaleString("en-GB", {
                dateStyle: "full",
                timeStyle: "short",
              })
              .substring(0, 24)}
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
        <DashboardCard className="flex flex-col gap-3">
          <div className="flex items-center justify-between gap-3">
            <h3 className="font-heading text-lg">
              Allergies
              {!isOverviewLoading && !isOverviewError
                ? ` (${activeAllergiesCount})`
                : ""}
            </h3>
            <Link
              to="/patient/folder?tab=allergies"
              className="text-primary inline-flex items-center gap-2 underline"
            >
              View all
              <ArrowRight className="h-3 w-3" />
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
        <DashboardCard className="flex flex-col gap-3">
          <div className="flex items-center justify-between">
            <h3 className="font-heading text-lg">
              Active Treatments
              {!isOverviewLoading && !isOverviewError
                ? ` (${activeTreatmentsCount})`
                : ""}
            </h3>
            <Link
              to="/patient/folder?tab=treatments"
              className="text-primary inline-flex items-center gap-2 underline"
            >
              View all
              <ArrowRight className="h-3 w-3" />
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
      </article>
      <DashboardCard>
        <AiChatWidget messages={[]}></AiChatWidget>
      </DashboardCard>
    </section>
  );
}
