import {
  AlertCircle,
  CheckCircle2,
  Clock,
  FilePenLine,
  LogOut,
  RefreshCw,
  ShieldAlert,
  ShieldCheck,
} from "lucide-react";
import {
  getRequiredDocumentTypes,
  type DoctorVerificationStatus,
  type MyDoctorVerificationResponse,
  type ProfessionalCategory,
  type VerificationApplicationDetail,
  type VerificationApplicationStatus,
} from "../../../../types/verification";
import { formatDashboardDate } from "../../../../utils/formatDisplay";
import DashboardCard from "../../../cards/DashboardCard";
import Button from "../../../ui/Button";

const VERIFICATION_STATUS_META: Record<
  DoctorVerificationStatus,
  { label: string; badgeClass: string; summary: string }
> = {
  NOT_SUBMITTED: {
    label: "Not submitted",
    badgeClass: "bg-gray-100 text-ink/70",
    summary:
      "Complete your professional details and upload the required supporting documents to submit your account for review.",
  },
  PENDING: {
    label: "Under review",
    badgeClass: "bg-amber-50 text-amber-700",
    summary:
      "Your verification application has been submitted and is waiting for an administrator review.",
  },
  VERIFIED: {
    label: "Verified",
    badgeClass: "bg-status-active-bg text-status-active-text",
    summary: "Your medical credentials have been verified by an administrator.",
  },
  REJECTED: {
    label: "Rejected",
    badgeClass: "bg-status-severe-bg text-status-severe-text",
    summary:
      "Your last verification request was rejected. Review the feedback below before starting a new application.",
  },
  SUSPENDED: {
    label: "Suspended",
    badgeClass: "bg-status-severe-bg text-status-severe-text",
    summary:
      "Your doctor verification is currently suspended. Contact an administrator for assistance.",
  },
  REVOKED: {
    label: "Revoked",
    badgeClass: "bg-status-severe-bg text-status-severe-text",
    summary:
      "Your doctor verification has been revoked. New verification applications are not permitted.",
  },
};

const APPLICATION_STATUS_LABELS: Record<VerificationApplicationStatus, string> =
  {
    DRAFT: "Draft",
    SUBMITTED: "Submitted",
    UNDER_REVIEW: "In review",
    CHANGES_REQUESTED: "Changes requested",
    APPROVED: "Approved",
    REJECTED: "Rejected",
    WITHDRAWN: "Withdrawn",
  };

const PROGRESS_STEPS = [
  "License details",
  "Supporting documents",
  "Admin review",
  "Verified",
] as const;

function getStatusIcon(status: DoctorVerificationStatus) {
  if (status === "VERIFIED") {
    return <CheckCircle2 size={20} aria-hidden="true" />;
  }
  if (status === "PENDING") {
    return <Clock size={20} aria-hidden="true" />;
  }
  if (status === "NOT_SUBMITTED") {
    return <FilePenLine size={20} aria-hidden="true" />;
  }
  return <ShieldAlert size={20} aria-hidden="true" />;
}

function getProgressState(
  verification: MyDoctorVerificationResponse,
  application: VerificationApplicationDetail | null,
  activeCategory: ProfessionalCategory,
): { percent: number; currentStep: number; summaryLabel: string } | null {
  if (
    verification.verificationStatus === "SUSPENDED" ||
    verification.verificationStatus === "REVOKED"
  ) {
    return null;
  }

  if (verification.verificationStatus === "VERIFIED") {
    return {
      percent: 100,
      currentStep: 4,
      summaryLabel: "Step 4 of 4 - Account verified",
    };
  }

  const appStatus = verification.currentApplicationStatus;
  if (
    appStatus === "SUBMITTED" ||
    appStatus === "UNDER_REVIEW" ||
    verification.verificationStatus === "PENDING"
  ) {
    return {
      percent: 85,
      currentStep: 3,
      summaryLabel: "Step 3 of 4 - Under administrator review",
    };
  }

  if (appStatus === "DRAFT" && application) {
    const requiredTypes = getRequiredDocumentTypes(activeCategory);
    const uploadedTypes = new Set(
      application.documents.map((doc) => doc.documentType),
    );
    const attachedCount = requiredTypes.filter((docType) =>
      uploadedTypes.has(docType),
    ).length;

    if (attachedCount >= requiredTypes.length) {
      return {
        percent: 75,
        currentStep: 3,
        summaryLabel: "Step 3 of 4 - Ready to submit application",
      };
    }

    return {
      percent: Math.round(25 + (attachedCount / requiredTypes.length) * 50),
      currentStep: 2,
      summaryLabel: `Step 2 of 4 - Supporting documents (${attachedCount} of ${requiredTypes.length} attached)`,
    };
  }

  return {
    percent: 0,
    currentStep: 1,
    summaryLabel: "Step 1 of 4 - Complete professional information",
  };
}

export interface VerificationStatusBannerProps {
  verification: MyDoctorVerificationResponse;
  application: VerificationApplicationDetail | null;
  activeCategory: ProfessionalCategory;
  canWithdraw: boolean;
  isActivatingAccess?: boolean;
  isRefreshingStatus?: boolean;
  activationError?: string | null;
  onWithdraw: () => void;
  onActivateAccess: () => void;
  onRefreshStatus: () => void;
  onSignOut: () => void;
}

export default function VerificationStatusBanner({
  verification,
  application,
  activeCategory,
  canWithdraw,
  isActivatingAccess = false,
  isRefreshingStatus = false,
  activationError = null,
  onWithdraw,
  onActivateAccess,
  onRefreshStatus,
  onSignOut,
}: VerificationStatusBannerProps) {
  const statusMeta = VERIFICATION_STATUS_META[verification.verificationStatus];
  const appStatus = verification.currentApplicationStatus;
  const revision = application?.summary.revision ?? null;
  const isChangesRevision =
    appStatus === "DRAFT" && revision !== null && revision > 1;
  const finalReview = application?.finalReview ?? null;
  const statusReason = !finalReview?.reason
    ? (verification.reason ?? null)
    : null;
  const progress = getProgressState(verification, application, activeCategory);

  return (
    <DashboardCard className="border-border space-y-4 border">
      <header className="flex flex-col gap-4 sm:flex-row sm:items-start sm:justify-between">
        <section className="flex items-start gap-3">
          <span className="bg-secondary text-primary inline-flex h-11 w-11 shrink-0 items-center justify-center rounded-2xl">
            {getStatusIcon(verification.verificationStatus)}
          </span>
          <hgroup className="space-y-1">
            <span className="flex flex-wrap items-center gap-2">
              <h2 className="font-heading text-ink text-lg font-bold">
                Verification status
              </h2>
              <span
                className={`inline-flex items-center rounded-full px-3 py-0.5 text-xs font-semibold ${statusMeta.badgeClass}`}
              >
                {statusMeta.label}
              </span>
              {appStatus && (
                <span className="bg-canvas text-ink/70 border-border inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-medium">
                  {APPLICATION_STATUS_LABELS[appStatus]}
                  {revision ? ` (Revision ${revision})` : ""}
                </span>
              )}
            </span>
            <p className="text-ink/65 text-sm">
              {isChangesRevision
                ? "An administrator requested corrections on your previous submission. Update this new draft revision and attach all required documents before resubmitting."
                : statusMeta.summary}
            </p>
            {verification.currentStatusSince &&
              (verification.verificationStatus === "SUSPENDED" ||
                verification.verificationStatus === "REVOKED") && (
                <p className="text-ink/50 text-xs">
                  Effective since{" "}
                  <time dateTime={verification.currentStatusSince}>
                    {formatDashboardDate(verification.currentStatusSince)}
                  </time>
                </p>
              )}
          </hgroup>
        </section>

        {canWithdraw && (
          <Button
            type="button"
            variant="dangerOutline"
            size="sm"
            onClick={onWithdraw}
            className="shrink-0"
          >
            Withdraw application
          </Button>
        )}
      </header>

      {progress && (
        <section
          aria-label="Verification progress"
          className="border-border bg-canvas/60 space-y-3 rounded-2xl border p-4"
        >
          <p className="flex items-center justify-between gap-2 text-xs font-semibold">
            <span className="text-ink">{progress.summaryLabel}</span>
            <output className="text-primary">{progress.percent}%</output>
          </p>

          <span
            role="progressbar"
            aria-label="Verification completion progress"
            aria-valuemin={0}
            aria-valuemax={100}
            aria-valuenow={progress.percent}
            className="bg-border block h-2 w-full overflow-hidden rounded-full"
          >
            <span
              className="bg-primary block h-full rounded-full transition-all duration-300"
              style={{ width: `${progress.percent}%` }}
            />
          </span>

          <ol className="grid grid-cols-2 gap-2 text-xs sm:grid-cols-4">
            {PROGRESS_STEPS.map((stepLabel, index) => {
              const stepNumber = index + 1;
              const isDone =
                progress.percent === 100 || stepNumber < progress.currentStep;
              const isCurrent =
                progress.percent < 100 && stepNumber === progress.currentStep;

              return (
                <li
                  key={stepLabel}
                  className={`flex items-center gap-1.5 font-medium ${
                    isDone
                      ? "text-status-active-text"
                      : isCurrent
                        ? "text-ink font-semibold"
                        : "text-ink/45"
                  }`}
                >
                  {isDone ? (
                    <CheckCircle2
                      size={14}
                      aria-hidden="true"
                      className="shrink-0"
                    />
                  ) : (
                    <span
                      className={`inline-flex h-4 w-4 shrink-0 items-center justify-center rounded-full text-xs ${
                        isCurrent
                          ? "bg-primary text-white"
                          : "bg-border text-ink/55"
                      }`}
                    >
                      {stepNumber}
                    </span>
                  )}
                  <span>{stepLabel}</span>
                </li>
              );
            })}
          </ol>
        </section>
      )}

      {verification.verificationStatus === "VERIFIED" && (
        <section className="space-y-2">
          <article className="bg-status-active-bg/70 text-status-active-text flex flex-col gap-3 rounded-2xl p-4 sm:flex-row sm:items-center sm:justify-between">
            <span className="flex items-start gap-2.5 text-sm">
              <ShieldCheck
                size={18}
                aria-hidden="true"
                className="mt-0.5 shrink-0"
              />
              <span>
                {isActivatingAccess
                  ? "Refreshing your session to open the Doctor Workspace..."
                  : verification.accessSyncStatus === "SYNCED" ||
                      verification.canUseDoctorFeatures
                    ? "Your clinical access is synchronized. Refresh your session token to enter the Doctor Workspace."
                    : verification.accessSyncStatus === "FAILED"
                      ? "Your account is verified, but clinical role synchronization failed. Refresh your status or contact an administrator."
                      : verification.accessSyncStatus === "PENDING"
                        ? "Account approved. Synchronizing your clinical access automatically..."
                        : "Your credentials are verified. Clinical access remains restricted until activation is confirmed."}
              </span>
            </span>

            <menu className="flex shrink-0 flex-wrap items-center gap-2">
              {(verification.accessSyncStatus === "SYNCED" ||
                verification.canUseDoctorFeatures) && (
                <>
                  <li>
                    <Button
                      type="button"
                      variant="primary"
                      size="sm"
                      disabled={isActivatingAccess}
                      onClick={onActivateAccess}
                      className="gap-1.5"
                    >
                      <RefreshCw size={14} aria-hidden="true" />
                      {isActivatingAccess
                        ? "Refreshing access..."
                        : "Continue to Doctor Workspace"}
                    </Button>
                  </li>
                  <li>
                    <Button
                      type="button"
                      variant="outline"
                      size="sm"
                      onClick={onSignOut}
                      className="gap-1.5 bg-white"
                    >
                      <LogOut size={14} aria-hidden="true" />
                      Sign out
                    </Button>
                  </li>
                </>
              )}
              {verification.accessSyncStatus === "FAILED" && (
                <li>
                  <Button
                    type="button"
                    variant="outline"
                    size="sm"
                    disabled={isRefreshingStatus}
                    onClick={onRefreshStatus}
                    className="gap-1.5 bg-white"
                  >
                    <RefreshCw size={14} aria-hidden="true" />
                    {isRefreshingStatus ? "Refreshing..." : "Refresh status"}
                  </Button>
                </li>
              )}
            </menu>
          </article>

          {activationError && (
            <p
              role="alert"
              className="bg-status-severe-bg text-status-severe-text flex items-center gap-2 rounded-xl px-3 py-2 text-xs font-medium"
            >
              <AlertCircle size={14} aria-hidden="true" className="shrink-0" />
              <span>{activationError}</span>
            </p>
          )}
        </section>
      )}

      {(finalReview?.reason || statusReason) && (
        <article
          role="note"
          className="border-border bg-canvas flex items-start gap-2.5 rounded-2xl border p-4 text-sm"
        >
          <AlertCircle
            size={18}
            aria-hidden="true"
            className="text-primary mt-0.5 shrink-0"
          />
          <section className="space-y-1">
            <p className="text-ink font-semibold">
              {finalReview?.reason
                ? `Reviewer feedback${finalReview.reviewerName ? ` (${finalReview.reviewerName})` : ""}`
                : "Administrator reason"}
            </p>
            <p className="text-ink/75">{finalReview?.reason ?? statusReason}</p>
            {finalReview?.reviewedAt && (
              <p className="text-ink/50 text-xs">
                Reviewed on{" "}
                <time dateTime={finalReview.reviewedAt}>
                  {formatDashboardDate(finalReview.reviewedAt)}
                </time>
              </p>
            )}
          </section>
        </article>
      )}

      {application && (
        <dl className="border-border grid grid-cols-1 gap-3 border-t pt-4 text-xs sm:grid-cols-3">
          <span>
            <dt className="text-ink/50 font-medium">Category</dt>
            <dd className="text-ink mt-0.5 font-semibold">
              {application.summary.professionalCategory === "SPECIALIST"
                ? "Specialist"
                : "General Practitioner"}
            </dd>
          </span>
          <span>
            <dt className="text-ink/50 font-medium">Submitted</dt>
            <dd className="text-ink mt-0.5 font-semibold">
              {application.summary.submittedAt ? (
                <time dateTime={application.summary.submittedAt}>
                  {formatDashboardDate(application.summary.submittedAt)}
                </time>
              ) : (
                "Not submitted yet"
              )}
            </dd>
          </span>
          <span>
            <dt className="text-ink/50 font-medium">Assigned reviewer</dt>
            <dd className="text-ink mt-0.5 font-semibold">
              {application.reviewerName ?? "Unassigned"}
            </dd>
          </span>
        </dl>
      )}
    </DashboardCard>
  );
}
