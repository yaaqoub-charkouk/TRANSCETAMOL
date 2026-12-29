import AdminAvatar from "./AdminAvatar";
import {
  AlertTriangle,
  type LucideIcon,
  Clock3,
  RefreshCw,
  ShieldCheck,
  Users,
} from "lucide-react";
import DashboardCard from "../../components/cards/DashboardCard";
import Button from "../../components/ui/Button";
import { useAuth } from "../../context/AuthContext";
import { useAdminDashboard } from "../../hooks/useAdminDashboard";
import AdminDashboardSection from "./AdminDashboardSection";

import { formatLabel } from "../../utils/formatDisplay";
import { Link } from "react-router";
import { useQueryClient } from "@tanstack/react-query";
import AdminActivity from "./AdminActivity";

function DashboardRow({
  userId,
  name,
  childId,
  childName,
  title,
  subtitle,
  date,
  status,
  icon: Icon,
  to,
}: {
  userId?: string;
  name?: string;
  childId?: string;
  childName?: string;
  to: string;
  title: string;
  subtitle: string;
  date: string | null;
  status: string;
  icon: LucideIcon;
}) {
  const color =
    status === "Approved"
      ? "bg-status-active-bg text-status-active-text"
      : status === "Rejected" || status === "Failed"
        ? "bg-status-severe-bg text-status-severe-text"
        : "bg-status-pending-bg text-status-pending-text";

  return (
    <li>
      <Link
        to={to}
        className="hover:bg-canvas flex flex-wrap items-center gap-3 rounded-xl py-4"
      >
        {userId || name ? (
          <AdminAvatar userId={userId} name={name || title} />
        ) : (
          <span className="bg-primary/10 text-primary rounded-xl p-2.5">
            <Icon aria-hidden="true" className="h-5 w-5" />
          </span>
        )}
        <div className="min-w-0 flex-1 basis-36">
          <p className="text-sm font-semibold">{title}</p>
          <div className="mt-1 text-xs text-gray-500">
            {date && (
              <time dateTime={date}>
                {new Date(date).toLocaleString("en-GB", {
                  dateStyle: "medium",
                  timeStyle: "short",
                })}{" "}
                ·{" "}
              </time>
            )}
            <span className="inline-flex items-center gap-2">
              {childName && (
                <AdminAvatar
                  userId={childId}
                  name={childName}
                  className="h-7 w-7 text-xs"
                />
              )}
              {subtitle}
            </span>
          </div>
        </div>
        <span
          className={`rounded-full px-3 py-1 text-xs font-semibold ${color}`}
        >
          {status}
        </span>
      </Link>
    </li>
  );
}

export default function AdminDashboard() {
  const { isMockAuth } = useAuth();
  const client = useQueryClient();
  const { family, verification } = useAdminDashboard();
  const doctors = verification.isError ? undefined : verification.data;
  const refreshing = family.isFetching || verification.isFetching;
  const stats = [
    {
      to: "/admin/family",
      label: "Family requests",
      description: "Waiting for review",
      icon: Users,
      value: family.data?.pendingRequestsCount,
      query: family,
    },
    {
      to: "/admin/verification",
      label: "Doctor applications",
      description: "Waiting for verification",
      icon: ShieldCheck,
      value: verification.data?.submittedCount,
      query: verification,
    },
    {
      to: "/admin/verification?status=UNDER_REVIEW",
      label: "Under review",
      description: "Doctor applications in progress",
      icon: Clock3,
      value: verification.data?.underReviewCount,
      query: verification,
    },
  ];

  return (
    <section className="space-y-6">
      <header className="flex flex-wrap items-center justify-between gap-4">
        <div className="space-y-2">
          <h2 className="text-ink font-heading text-2xl font-bold sm:text-3xl">
            Administration overview
          </h2>
          <p className="text-sm text-gray-500">
            {new Date().toLocaleDateString("en-GB", { dateStyle: "full" })}
          </p>
        </div>
        <Button
          variant="outline"
          size="sm"
          className="gap-2 self-start sm:self-auto"
          disabled={refreshing}
          onClick={() => {
            void client.invalidateQueries({ queryKey: ["admin-dashboard"] });
          }}
        >
          <RefreshCw
            aria-hidden="true"
            className={`h-4 w-4 ${refreshing ? "animate-spin" : ""}`}
          />
          {refreshing ? "Refreshing..." : "Refresh"}
        </Button>
      </header>
      {isMockAuth && (
        <p className="text-status-active-text bg-status-active-bg rounded-xl px-4 py-3 text-sm">
          Demo mode · Sample data
        </p>
      )}
      <div className="grid gap-6 md:grid-cols-3">
        {stats.map(({ label, description, icon: Icon, value, query, to }) => (
          <Link key={label} to={to} className="rounded-3xl hover:shadow-md">
            <DashboardCard className="h-full space-y-2">
              <div className="flex items-center justify-between gap-3">
                <h3 className="text-ink text-sm font-semibold">{label}</h3>
                <span className="bg-primary/10 text-primary rounded-xl p-3">
                  <Icon aria-hidden="true" className="h-5 w-5" />
                </span>
              </div>
              <div>
                <p
                  className="font-heading text-ink text-3xl font-bold"
                  aria-label={`${label}: ${query.isPending ? "loading" : query.isError ? "unavailable" : (value ?? "unavailable")}`}
                >
                  {query.isPending
                    ? "…"
                    : query.isError
                      ? "—"
                      : (value?.toLocaleString() ?? "—")}
                </p>
                <p className="mt-1 text-xs text-gray-500">
                  {query.isError ? "Currently unavailable" : description}
                </p>
              </div>
            </DashboardCard>
          </Link>
        ))}
      </div>
      {doctors && doctors.accessSyncFailedCount > 0 && (
        <DashboardCard className="space-y-4">
          <div role="alert" className="text-status-severe-text">
            <h3 className="text-lg">
              Doctor access updates failed ({doctors.accessSyncFailedCount})
            </h3>
            <p className="text-sm">
              These accounts may still have their previous access permissions.
            </p>
          </div>
          <ul className="divide-y divide-stone-200">
            {doctors.accessSynchronizationFailures.map((failure) => (
              <DashboardRow
                userId={failure.doctorUserId}
                key={failure.doctorUserId}
                to={`/admin/verification/doctors/${failure.doctorUserId}`}
                icon={AlertTriangle}
                title={failure.doctorName || "Doctor name unavailable"}
                subtitle="Access update failed"
                date={failure.updatedAt}
                status="Failed"
              />
            ))}
          </ul>
        </DashboardCard>
      )}
      <div className="grid gap-6 xl:grid-cols-2">
        <AdminDashboardSection
          title="Recent family requests"
          description="Parent and child · newest requests first."
          loading={family.isPending}
          error={family.isError}
          fetching={family.isFetching}
          onRetry={() => void family.refetch()}
        >
          {!family.data?.recentRequests.length ? (
            <p className="text-sm text-gray-500">No family requests yet.</p>
          ) : (
            <ul className="divide-y divide-stone-200">
              {family.data.recentRequests.map((request) => (
                <DashboardRow
                  userId={request.parentId}
                  name={request.parentName}
                  childId={request.childId}
                  childName={request.childName}
                  key={request.requestId}
                  to={`/admin/family/${request.requestId}?status=${request.status}`}
                  icon={Users}
                  title={`Parent: ${request.parentName || "Name unavailable"}`}
                  subtitle={`Child: ${request.childName || "Name unavailable"} · ${request.type === "ADD_CHILD" ? "Add child" : "Remove access"}`}
                  date={request.submittedAt}
                  status={
                    request.status === "APPROVING"
                      ? "Approval in progress"
                      : formatLabel(request.status)
                  }
                />
              ))}
            </ul>
          )}
        </AdminDashboardSection>
        <AdminDashboardSection
          title="Pending doctor applications"
          description="Start with the oldest application."
          loading={verification.isPending}
          error={verification.isError}
          fetching={verification.isFetching}
          onRetry={() => void verification.refetch()}
        >
          {!doctors?.pendingApplications.length ? (
            <p className="text-sm text-gray-500">
              No applications waiting for review.
            </p>
          ) : (
            <ul className="divide-y divide-stone-200">
              {doctors.pendingApplications.map((application) => (
                <DashboardRow
                  userId={application.doctorUserId}
                  name={application.doctorName}
                  key={application.applicationId}
                  to={`/admin/verification/${application.applicationId}`}
                  icon={ShieldCheck}
                  title={
                    application.doctorName
                      ? `Dr. ${application.doctorName}`
                      : "Doctor name unavailable"
                  }
                  subtitle={formatLabel(application.professionalCategory)}
                  date={application.submittedAt}
                  status="Waiting for review"
                />
              ))}
            </ul>
          )}
        </AdminDashboardSection>
      </div>
      {doctors && (
        <DashboardCard className="space-y-4">
          <div className="flex flex-wrap items-center justify-between gap-3">
            <h3 className="font-heading text-lg">Application outcomes</h3>
            <div className="flex flex-wrap gap-2 text-xs font-medium">
              <span className="bg-status-active-bg text-status-active-text rounded-full px-3 py-1">
                {doctors.approvedCount} approved
              </span>
              <span className="bg-status-pending-bg text-status-pending-text rounded-full px-3 py-1">
                {doctors.changesRequestedCount} changes requested
              </span>
              <span className="bg-status-severe-bg text-status-severe-text rounded-full px-3 py-1">
                {doctors.rejectedCount} rejected
              </span>
            </div>
          </div>
          <Link
            to="/admin/verification?status="
            className="text-status-active-text text-sm font-semibold underline"
          >
            View all applications
          </Link>
        </DashboardCard>
      )}
      <AdminActivity />
    </section>
  );
}
