import { useMutation } from "@tanstack/react-query";
import { AlertCircle, RefreshCw } from "lucide-react";
import { useCallback, useEffect, useRef, useState } from "react";
import { useNavigate } from "react-router";
import DashboardCard from "../../components/cards/DashboardCard";
import VerificationDocumentsCard from "../../components/features/doctor/verification/VerificationDocumentsCard";
import VerificationDraftForm, {
  type DraftFormStateSnapshot,
} from "../../components/features/doctor/verification/VerificationDraftForm";
import VerificationHistoryCard from "../../components/features/doctor/verification/VerificationHistoryCard";
import VerificationStatusBanner from "../../components/features/doctor/verification/VerificationStatusBanner";
import WithdrawVerificationDialog from "../../components/features/doctor/verification/WithdrawVerificationDialog";
import Button from "../../components/ui/Button";
import Dialog from "../../components/ui/Dialog";
import Pending from "../../components/ui/Pending";
import { useAuth } from "../../context/AuthContext";
import {
  getVerificationErrorMessage,
  useApplicantDoctorProfile,
  useCreateVerificationApplication,
  useMyDoctorVerification,
  useMyVerificationCases,
  useUpdateVerificationDraft,
  useVerificationApplication,
} from "../../hooks/useDoctorVerification";
import { useUnsavedChangesGuard } from "../../hooks/useUnsavedChangesGuard";
import { ROLES } from "../../types";
import type {
  CreateVerificationApplicationPayload,
  VerificationApplicationStatus,
} from "../../types/verification";

const DRAFT_FORM_ID = "doctor-verification-draft-form";

const HEADER_STATUS_LABELS: Record<VerificationApplicationStatus, string> = {
  DRAFT: "Draft",
  SUBMITTED: "Submitted",
  UNDER_REVIEW: "In review",
  CHANGES_REQUESTED: "Changes requested",
  APPROVED: "Approved",
  REJECTED: "Rejected",
  WITHDRAWN: "Withdrawn",
};

export default function DoctorVerifyPage() {
  const navigate = useNavigate();
  const { logout, refreshSession } = useAuth();

  const [casesPageIndex, setCasesPageIndex] = useState(0);
  const [withdrawOpen, setWithdrawOpen] = useState(false);
  const hasAutoActivatedRef = useRef(false);
  const [draftFeedback, setDraftFeedback] = useState<{
    type: "saved" | "error";
    message: string;
  } | null>(null);
  const [formState, setFormState] = useState<DraftFormStateSnapshot>({
    isDirty: false,
    isReadyForSubmit: false,
    category: "GENERAL_PRACTITIONER",
    draftPayload: null,
  });

  const statusQuery = useMyDoctorVerification();
  const profileQuery = useApplicantDoctorProfile();
  const currentApplicationId = statusQuery.data?.currentApplicationId ?? null;
  const applicationQuery = useVerificationApplication(currentApplicationId);
  const casesQuery = useMyVerificationCases(casesPageIndex, 10);

  const createDraft = useCreateVerificationApplication();
  const updateDraft = useUpdateVerificationDraft();

  const verification = statusQuery.data;
  const application = applicationQuery.data ?? null;
  const allowedActions = new Set(
    application?.allowedActions ?? verification?.allowedActions ?? [],
  );

  const canCreateDraft = allowedActions.has("CREATE_APPLICATION");
  const canEditDraft = allowedActions.has("EDIT_DRAFT");
  const isDraftEditable = canCreateDraft || canEditDraft;
  const canWithdraw =
    allowedActions.has("WITHDRAW") && Boolean(currentApplicationId);
  const isSavingDraft = createDraft.isPending || updateDraft.isPending;

  const blocker = useUnsavedChangesGuard(isDraftEditable && formState.isDirty);

  const activateSession = useMutation({
    mutationFn: async () => {
      if (!refreshSession) {
        return null;
      }
      return refreshSession();
    },
    onSuccess: (nextRole) => {
      if (nextRole === ROLES.DOCTOR) {
        navigate("/doctor/dashboard", { replace: true });
      }
    },
  });
  const { mutate: triggerSessionRefresh } = activateSession;
  const isReadyForWorkspace =
    verification?.verificationStatus === "VERIFIED" &&
    (verification.accessSyncStatus === "SYNCED" ||
      verification.canUseDoctorFeatures);

  useEffect(() => {
    if (
      !isReadyForWorkspace ||
      !refreshSession ||
      hasAutoActivatedRef.current
    ) {
      return;
    }
    hasAutoActivatedRef.current = true;
    triggerSessionRefresh();
  }, [isReadyForWorkspace, refreshSession, triggerSessionRefresh]);

  const activationError = activateSession.isPending
    ? null
    : activateSession.isError ||
        (activateSession.isSuccess && activateSession.data === null)
      ? "Couldn't refresh your session automatically. Try again, or sign out and sign back in to enter the Doctor Workspace."
      : activateSession.isSuccess && activateSession.data !== ROLES.DOCTOR
        ? "Your new doctor role isn't in your session token yet. Wait a moment and try again, or sign out and sign back in."
        : null;

  const handleFormStateChange = useCallback(
    (snapshot: DraftFormStateSnapshot) => {
      setFormState(snapshot);
      if (snapshot.isDirty) {
        setDraftFeedback((prev) => (prev?.type === "saved" ? null : prev));
      }
    },
    [],
  );

  const handleSaveDraft = async (
    payload: CreateVerificationApplicationPayload,
  ): Promise<string | null> => {
    setDraftFeedback(null);
    try {
      if (currentApplicationId && canEditDraft) {
        await updateDraft.mutateAsync({
          applicationId: currentApplicationId,
          payload,
        });
        setDraftFeedback({
          type: "saved",
          message: "Draft saved.",
        });
        return currentApplicationId;
      }

      if (!currentApplicationId && canCreateDraft) {
        const createdId = await createDraft.mutateAsync(payload);
        setDraftFeedback({
          type: "saved",
          message: "Draft application created.",
        });
        return createdId;
      }

      return currentApplicationId;
    } catch (error) {
      setDraftFeedback({
        type: "error",
        message: getVerificationErrorMessage(
          error,
          "Couldn't save your draft. Please check your details and try again.",
        ),
      });
      return null;
    }
  };

  const handleEnsureSavedDraft = async (): Promise<string | null> => {
    if (!currentApplicationId) {
      if (!formState.isReadyForSubmit || !formState.draftPayload) {
        return null;
      }
      return handleSaveDraft(formState.draftPayload);
    }

    if (formState.isDirty && canEditDraft) {
      if (!formState.isReadyForSubmit || !formState.draftPayload) {
        return null;
      }
      return handleSaveDraft(formState.draftPayload);
    }

    return currentApplicationId;
  };

  const handleActivateAccess = () => {
    if (!refreshSession) {
      logout();
      return;
    }
    if (activateSession.isPending) return;
    activateSession.mutate();
  };

  if (!verification && statusQuery.isLoading) {
    return (
      <DashboardCard className="border-border border">
        <Pending label="Loading your verification workspace..." />
      </DashboardCard>
    );
  }

  if (!verification && statusQuery.isError) {
    return (
      <DashboardCard className="border-border flex flex-col items-center gap-4 border p-8 text-center">
        <p role="alert" className="text-ink/80 text-sm font-medium">
          Couldn&apos;t load your verification status. Please try again.
        </p>
        <Button
          type="button"
          variant="primary"
          size="sm"
          disabled={statusQuery.isFetching}
          onClick={() => void statusQuery.refetch()}
          className="gap-1.5"
        >
          <RefreshCw size={14} aria-hidden="true" />
          {statusQuery.isFetching ? "Retrying..." : "Retry"}
        </Button>
      </DashboardCard>
    );
  }

  if (!verification) return null;

  const isLockedAccount =
    verification.verificationStatus === "SUSPENDED" ||
    verification.verificationStatus === "REVOKED" ||
    verification.verificationStatus === "VERIFIED";

  const showWorkspaceGrid =
    !isLockedAccount && (isDraftEditable || Boolean(currentApplicationId));

  const headerBadgeLabel = verification.currentApplicationStatus
    ? HEADER_STATUS_LABELS[verification.currentApplicationStatus]
    : isDraftEditable
      ? "Draft"
      : null;

  const hasRefreshError = statusQuery.isError || applicationQuery.isError;

  return (
    <section className="space-y-6">
      <header className="flex flex-wrap items-center justify-between gap-4">
        <span className="flex flex-wrap items-center gap-3">
          <h1 className="font-heading text-ink text-2xl font-bold sm:text-3xl">
            Verify Account
          </h1>
          {headerBadgeLabel && (
            <span className="border-border text-ink/75 inline-flex items-center rounded-full border bg-white px-3 py-1 text-xs font-semibold">
              {headerBadgeLabel}
            </span>
          )}
        </span>

        {isDraftEditable && !isLockedAccount && (
          <Button
            type="submit"
            form={DRAFT_FORM_ID}
            variant="outline"
            size="sm"
            disabled={
              isSavingDraft ||
              (Boolean(currentApplicationId) && !formState.isDirty)
            }
            className="border-primary text-primary hover:bg-primary/5 bg-white"
          >
            {isSavingDraft ? "Saving draft..." : "Save draft"}
          </Button>
        )}
      </header>

      {hasRefreshError && (
        <article
          role="alert"
          className="bg-status-severe-bg text-status-severe-text flex flex-wrap items-center justify-between gap-3 rounded-2xl px-4 py-3 text-xs font-medium"
        >
          <span className="flex items-center gap-2">
            <AlertCircle size={15} aria-hidden="true" className="shrink-0" />
            <span>
              Background refresh failed. Your unsaved edits are still preserved.
            </span>
          </span>
          <Button
            type="button"
            variant="outline"
            size="xs"
            disabled={statusQuery.isFetching || applicationQuery.isFetching}
            onClick={() => {
              void statusQuery.refetch();
              if (currentApplicationId) {
                void applicationQuery.refetch();
              }
            }}
            className="bg-white"
          >
            Retry
          </Button>
        </article>
      )}

      <VerificationStatusBanner
        verification={verification}
        application={application}
        activeCategory={
          isDraftEditable
            ? formState.category
            : (application?.summary.professionalCategory ??
              "GENERAL_PRACTITIONER")
        }
        canWithdraw={canWithdraw}
        isActivatingAccess={activateSession.isPending}
        isRefreshingStatus={statusQuery.isFetching}
        activationError={activationError}
        onWithdraw={() => setWithdrawOpen(true)}
        onActivateAccess={handleActivateAccess}
        onRefreshStatus={() => void statusQuery.refetch()}
        onSignOut={() => logout()}
      />

      {currentApplicationId && !application && applicationQuery.isLoading ? (
        <DashboardCard className="border-border border">
          <Pending label="Loading application details..." />
        </DashboardCard>
      ) : (
        showWorkspaceGrid && (
          <section className="grid grid-cols-1 items-start gap-6 lg:grid-cols-2">
            <VerificationDraftForm
              formId={DRAFT_FORM_ID}
              application={application}
              doctorProfile={profileQuery.data ?? null}
              readOnly={!isDraftEditable}
              isSubmitting={isSavingDraft}
              errorMessage={
                draftFeedback?.type === "error" ? draftFeedback.message : null
              }
              savedMessage={
                draftFeedback?.type === "saved" ? draftFeedback.message : null
              }
              onSubmitDraft={(payload) => void handleSaveDraft(payload)}
              onFormStateChange={handleFormStateChange}
            />

            <VerificationDocumentsCard
              verification={verification}
              application={application}
              professionalCategory={
                isDraftEditable
                  ? formState.category
                  : (application?.summary.professionalCategory ??
                    "GENERAL_PRACTITIONER")
              }
              isProfessionalInfoValid={formState.isReadyForSubmit}
              isSavingDraft={isSavingDraft}
              onEnsureSavedDraft={handleEnsureSavedDraft}
            />
          </section>
        )
      )}

      <VerificationHistoryCard
        casesPage={casesQuery.data}
        isLoading={casesQuery.isLoading}
        isError={casesQuery.isError}
        isFetching={casesQuery.isFetching}
        currentApplicationId={currentApplicationId}
        onRetry={() => void casesQuery.refetch()}
        onPageChange={setCasesPageIndex}
      />

      <WithdrawVerificationDialog
        open={withdrawOpen}
        applicationId={currentApplicationId}
        onClose={() => setWithdrawOpen(false)}
      />

      <Dialog
        open={blocker.state === "blocked"}
        onClose={() => blocker.reset?.()}
        title="Unsaved draft changes"
        description="You have unsaved professional information changes. Save your draft before leaving, or discard your changes."
        size="md"
      >
        <footer className="flex items-center justify-end gap-3">
          <Button
            type="button"
            variant="outline"
            size="sm"
            onClick={() => blocker.reset?.()}
          >
            Stay on page
          </Button>
          <Button
            type="button"
            variant="danger"
            size="sm"
            onClick={() => blocker.proceed?.()}
          >
            Discard and leave
          </Button>
        </footer>
      </Dialog>
    </section>
  );
}
