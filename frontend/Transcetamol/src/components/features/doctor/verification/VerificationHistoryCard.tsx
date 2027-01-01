import { History, RefreshCw } from "lucide-react";
import type {
  VerificationApplicationPage,
  VerificationApplicationStatus,
} from "../../../../types/verification";
import { formatDashboardDate } from "../../../../utils/formatDisplay";
import DashboardCard from "../../../cards/DashboardCard";
import Button from "../../../ui/Button";
import Pending from "../../../ui/Pending";
import AppointmentPagination from "../../appointments/AppointmentPagination";

const CASE_STATUS_META: Record<
  VerificationApplicationStatus,
  { label: string; badgeClass: string }
> = {
  DRAFT: {
    label: "Draft",
    badgeClass: "bg-gray-100 text-ink/70",
  },
  SUBMITTED: {
    label: "Submitted",
    badgeClass: "bg-amber-50 text-amber-700",
  },
  UNDER_REVIEW: {
    label: "In review",
    badgeClass: "bg-amber-50 text-amber-700",
  },
  CHANGES_REQUESTED: {
    label: "Changes requested",
    badgeClass: "bg-amber-50 text-amber-700",
  },
  APPROVED: {
    label: "Approved",
    badgeClass: "bg-status-active-bg text-status-active-text",
  },
  REJECTED: {
    label: "Rejected",
    badgeClass: "bg-status-severe-bg text-status-severe-text",
  },
  WITHDRAWN: {
    label: "Withdrawn",
    badgeClass: "bg-gray-100 text-ink/60",
  },
};

export interface VerificationHistoryCardProps {
  casesPage: VerificationApplicationPage | undefined;
  isLoading: boolean;
  isError: boolean;
  isFetching: boolean;
  currentApplicationId: string | null;
  onRetry: () => void;
  onPageChange: (nextPage: number) => void;
}

export default function VerificationHistoryCard({
  casesPage,
  isLoading,
  isError,
  isFetching,
  currentApplicationId,
  onRetry,
  onPageChange,
}: VerificationHistoryCardProps) {
  const cases = casesPage?.content ?? [];

  return (
    <DashboardCard className="border-border space-y-4 border">
      <header className="flex items-start gap-3">
        <span className="bg-secondary text-primary inline-flex h-10 w-10 shrink-0 items-center justify-center rounded-2xl">
          <History size={18} aria-hidden="true" />
        </span>
        <hgroup className="space-y-1">
          <h2 className="font-heading text-ink text-lg font-bold">
            Verification cases history
          </h2>
          <p className="text-ink/60 text-xs">
            Track the latest revision and status of each verification case on
            your account.
          </p>
        </hgroup>
      </header>

      {isLoading && !casesPage ? (
        <Pending label="Loading verification cases..." />
      ) : isError && !casesPage ? (
        <section className="border-border bg-canvas flex flex-col items-center gap-3 rounded-2xl border p-6 text-center">
          <p role="alert" className="text-ink/75 text-sm">
            Couldn&apos;t load your verification case history.
          </p>
          <Button
            type="button"
            variant="outline"
            size="sm"
            disabled={isFetching}
            onClick={onRetry}
            className="gap-1.5"
          >
            <RefreshCw size={14} aria-hidden="true" />
            {isFetching ? "Retrying..." : "Retry"}
          </Button>
        </section>
      ) : cases.length === 0 ? (
        <p className="border-border bg-canvas text-ink/60 rounded-2xl border p-5 text-center text-sm">
          No verification cases have been created yet.
        </p>
      ) : (
        <>
          <ul className="divide-border border-border divide-y rounded-2xl border">
            {cases.map((item) => {
              const statusMeta = CASE_STATUS_META[item.status];
              const isCurrent = item.applicationId === currentApplicationId;

              return (
                <li key={item.caseId} className="p-4">
                  <article className="flex flex-col gap-2 sm:flex-row sm:items-center sm:justify-between">
                    <section className="space-y-1">
                      <span className="flex flex-wrap items-center gap-2">
                        <span className="text-ink text-sm font-bold">
                          {item.professionalCategory === "SPECIALIST"
                            ? `Specialist${item.specialtyName ? ` - ${item.specialtyName}` : ""}`
                            : "General Practitioner"}
                        </span>
                        <span className="text-ink/55 text-xs font-medium">
                          Revision {item.revision}
                        </span>
                        {isCurrent && (
                          <span className="bg-primary/10 text-primary inline-flex items-center rounded-full px-2 py-0.5 text-xs font-semibold">
                            Active
                          </span>
                        )}
                      </span>

                      <p className="text-ink/55 text-xs">
                        {item.submittedAt ? (
                          <>
                            Submitted{" "}
                            <time dateTime={item.submittedAt}>
                              {formatDashboardDate(item.submittedAt)}
                            </time>
                          </>
                        ) : (
                          "Draft not submitted"
                        )}
                        {item.decidedAt && (
                          <>
                            {" "}
                            - Decided{" "}
                            <time dateTime={item.decidedAt}>
                              {formatDashboardDate(item.decidedAt)}
                            </time>
                          </>
                        )}
                      </p>
                    </section>

                    <span
                      className={`inline-flex shrink-0 self-start rounded-full px-3 py-1 text-xs font-semibold sm:self-center ${statusMeta.badgeClass}`}
                    >
                      {statusMeta.label}
                    </span>
                  </article>
                </li>
              );
            })}
          </ul>

          {casesPage && casesPage.totalPages > 1 && (
            <AppointmentPagination
              page={casesPage.page}
              size={casesPage.size}
              totalElements={casesPage.totalElements}
              totalPages={casesPage.totalPages}
              itemLabel={{ singular: "case", plural: "cases" }}
              disabled={isFetching}
              onPageChange={onPageChange}
            />
          )}
        </>
      )}
    </DashboardCard>
  );
}
