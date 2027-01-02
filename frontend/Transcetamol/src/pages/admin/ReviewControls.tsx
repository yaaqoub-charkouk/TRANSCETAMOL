import { ArrowLeft } from "lucide-react";
import type { ReactNode } from "react";
import { Link } from "react-router";
import DashboardCard from "../../components/cards/DashboardCard";
import Button from "../../components/ui/Button";
import Pending from "../../components/ui/Pending";
import { formatLabel } from "../../utils/formatDisplay";
import AdminAvatar from "./AdminAvatar";

export { ReviewFile } from "./ReviewFileDialog";
export { Decision } from "./ReviewDecisionDialog";

export function ReviewPanel({
  title,
  back,
  children,
}: {
  title: string;
  back?: string;
  children: ReactNode;
}) {
  return (
    <section className="space-y-6">
      <header className="flex flex-wrap items-center justify-between gap-3">
        <h1 className="font-heading text-ink text-2xl font-bold sm:text-3xl">
          {title}
        </h1>
        {back && (
          <Link
            to={back}
            className="text-status-active-text flex items-center gap-2 text-sm font-semibold"
          >
            <ArrowLeft size={16} aria-hidden="true" />
            Back to list
          </Link>
        )}
      </header>
      {children}
    </section>
  );
}

export function ReviewState({
  query,
}: {
  query: {
    isError: boolean;
    isFetching: boolean;
    refetch: () => unknown;
  };
}) {
  return query.isError ? (
    <section className="space-y-3">
      <p role="alert" className="text-sm text-gray-600">
        Couldn&apos;t load this information.
      </p>
      <Button
        type="button"
        variant="outline"
        size="sm"
        disabled={query.isFetching}
        onClick={() => query.refetch()}
      >
        Retry
      </Button>
    </section>
  ) : (
    <Pending rows={3} />
  );
}

export function Badge({ status }: { status: string }) {
  const color = [
    "ACTIVE",
    "APPROVED",
    "ACCEPTED",
    "VERIFIED",
    "SYNCED",
  ].includes(status)
    ? "bg-status-active-bg text-status-active-text"
    : ["REJECTED", "REVOKED", "SUSPENDED", "FAILED"].includes(status)
      ? "bg-status-severe-bg text-status-severe-text"
      : "bg-status-pending-bg text-status-pending-text";
  return (
    <span className={`rounded-full px-3 py-1 text-xs font-semibold ${color}`}>
      {status === "APPROVING"
        ? "Approval in progress"
        : status === "SUBMITTED"
          ? "Waiting for review"
          : formatLabel(status)}
    </span>
  );
}

export function Fields({
  fields,
  people = {},
}: {
  fields: Record<string, string | undefined | null>;
  people?: Record<string, string | undefined>;
}) {
  return (
    <dl className="grid gap-4 text-sm sm:grid-cols-2">
      {Object.entries(fields).map(
        ([label, value]) =>
          value && (
            <span key={label} className="block min-w-0">
              <dt className="text-xs text-gray-500">{label}</dt>
              <dd className="mt-1 flex items-center gap-2 font-semibold wrap-break-word whitespace-pre-wrap">
                {label in people && (
                  <AdminAvatar
                    userId={people[label]}
                    name={value}
                    className="h-8 w-8 text-xs"
                  />
                )}
                {value}
              </dd>
            </span>
          ),
      )}
    </dl>
  );
}

export function ReviewList({
  children,
  detail,
  filters,
}: {
  children: ReactNode;
  detail: ReactNode;
  filters: ReactNode;
}) {
  return (
    <section className="grid items-start gap-6 xl:grid-cols-5">
      <DashboardCard
        className={detail ? "hidden xl:col-span-2 xl:block" : "xl:col-span-5"}
      >
        <section className="mb-5 space-y-4">{filters}</section>
        <section className="space-y-2">{children}</section>
      </DashboardCard>
      {detail && <section className="min-w-0 xl:col-span-3">{detail}</section>}
    </section>
  );
}

export function ReviewLink({
  userId,
  name,
  childId,
  childName,
  to,
  selected,
  title,
  subtitle,
  status,
}: {
  userId?: string;
  name?: string;
  childId?: string;
  childName?: string;
  to: string;
  selected: boolean;
  title: string;
  subtitle: string;
  status: string;
}) {
  return (
    <Link
      to={to}
      aria-current={selected ? "page" : undefined}
      className={`block rounded-xl border p-4 transition-colors ${selected ? "border-primary bg-primary/10" : "border-border hover:bg-canvas"}`}
    >
      <header className="flex flex-wrap items-center justify-between gap-2">
        <span className="flex min-w-0 items-center gap-3 font-semibold wrap-break-word">
          <AdminAvatar userId={userId} name={name || title} />
          {title}
        </span>
        <Badge status={status} />
      </header>
      <p className="mt-2 flex items-center gap-2 text-xs text-gray-500">
        {childName && (
          <AdminAvatar
            userId={childId}
            name={childName}
            className="h-7 w-7 text-xs"
          />
        )}
        <span>{subtitle}</span>
      </p>
    </Link>
  );
}
