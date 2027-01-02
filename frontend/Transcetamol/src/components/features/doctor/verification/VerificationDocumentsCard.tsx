import { AlertCircle } from "lucide-react";
import { useId, useState } from "react";
import {
  getVerificationErrorMessage,
  useAddVerificationDocument,
  useRemoveVerificationDocument,
  useSubmitVerificationApplication,
} from "../../../../hooks/useDoctorVerification";
import {
  getRequiredDocumentTypes,
  type MyDoctorVerificationResponse,
  type ProfessionalCategory,
  type VerificationApplicationDetail,
  type VerificationDocument,
  type VerificationDocumentType,
} from "../../../../types/verification";
import DashboardCard from "../../../cards/DashboardCard";
import Button from "../../../ui/Button";
import VerificationDocumentRow from "./VerificationDocumentRow";

export interface VerificationDocumentsCardProps {
  verification: MyDoctorVerificationResponse;
  application: VerificationApplicationDetail | null;
  professionalCategory: ProfessionalCategory;
  isProfessionalInfoValid: boolean;
  isSavingDraft: boolean;
  onEnsureSavedDraft: () => Promise<string | null>;
}

export default function VerificationDocumentsCard({
  verification,
  application,
  professionalCategory,
  isProfessionalInfoValid,
  isSavingDraft,
  onEnsureSavedDraft,
}: VerificationDocumentsCardProps) {
  const declarationId = useId();
  const addDocument = useAddVerificationDocument();
  const removeDocument = useRemoveVerificationDocument();
  const submitApplication = useSubmitVerificationApplication();

  const [activeUpload, setActiveUpload] = useState<{
    type: VerificationDocumentType;
    progress: number;
  } | null>(null);
  const [removingId, setRemovingId] = useState<string | null>(null);
  const [actionError, setActionError] = useState<{
    type?: VerificationDocumentType;
    message: string;
  } | null>(null);
  const [declarationAccepted, setDeclarationAccepted] = useState(false);

  const documents = application?.documents ?? [];
  const hasDraft = Boolean(verification.currentApplicationId);
  const allowedActions = new Set(
    application?.allowedActions ?? verification.allowedActions,
  );
  const canUpload =
    allowedActions.has("ADD_DOCUMENT") ||
    allowedActions.has("CREATE_APPLICATION");
  const canRemove = allowedActions.has("REMOVE_DOCUMENT");
  const showSubmitSection =
    verification.currentApplicationStatus === "DRAFT" ||
    allowedActions.has("CREATE_APPLICATION");
  const showReviewBadges =
    verification.currentApplicationStatus !== null &&
    verification.currentApplicationStatus !== "DRAFT";

  const requiredTypes = getRequiredDocumentTypes(professionalCategory);
  const requiredSet = new Set(requiredTypes);
  const documentsByType = new Map<
    VerificationDocumentType,
    VerificationDocument
  >();
  for (const doc of documents) {
    if (!documentsByType.has(doc.documentType)) {
      documentsByType.set(doc.documentType, doc);
    }
  }

  const missingSet = new Set(
    hasDraft && verification.missingDocumentTypes.length > 0
      ? verification.missingDocumentTypes
      : requiredTypes.filter((docType) => !documentsByType.has(docType)),
  );
  const attachedRequiredCount = requiredTypes.filter(
    (docType) => documentsByType.has(docType) && !missingSet.has(docType),
  ).length;
  const completionPercent = Math.round(
    (attachedRequiredCount / requiredTypes.length) * 100,
  );
  const allRequiredAttached = attachedRequiredCount === requiredTypes.length;
  const extraDocuments = documents.filter(
    (doc) => !requiredSet.has(doc.documentType),
  );

  const isBusy =
    activeUpload !== null ||
    removingId !== null ||
    isSavingDraft ||
    submitApplication.isPending;

  const canClickSubmit =
    allowedActions.has("SUBMIT") &&
    isProfessionalInfoValid &&
    allRequiredAttached &&
    declarationAccepted &&
    !isBusy;

  const handleUploadFile = async (
    documentType: VerificationDocumentType,
    file: File,
  ) => {
    setActionError(null);
    const applicationId = await onEnsureSavedDraft();
    if (!applicationId) {
      setActionError({
        type: documentType,
        message:
          "Complete valid professional information on the left before uploading documents.",
      });
      return;
    }

    setActiveUpload({ type: documentType, progress: 0 });
    try {
      await addDocument.mutateAsync({
        applicationId,
        file,
        documentType,
        onUploadProgress: (progress) =>
          setActiveUpload({ type: documentType, progress }),
      });
    } catch (error) {
      setActionError({
        type: documentType,
        message: getVerificationErrorMessage(
          error,
          "Couldn't upload this document. Please try again.",
        ),
      });
    } finally {
      setActiveUpload(null);
    }
  };

  const handleRemoveDocument = async (documentId: string) => {
    const applicationId = verification.currentApplicationId;
    if (!applicationId) return;
    setActionError(null);
    setRemovingId(documentId);
    try {
      await removeDocument.mutateAsync({ applicationId, documentId });
    } catch (error) {
      setActionError({
        message: getVerificationErrorMessage(
          error,
          "Couldn't remove this document. Please try again.",
        ),
      });
    } finally {
      setRemovingId(null);
    }
  };

  const handleSubmitApplication = async () => {
    setActionError(null);
    const applicationId = await onEnsureSavedDraft();
    if (!applicationId) return;

    try {
      await submitApplication.mutateAsync({
        applicationId,
        declarationAccepted: true,
      });
      setDeclarationAccepted(false);
    } catch (error) {
      setActionError({
        message: getVerificationErrorMessage(
          error,
          "Couldn't submit your verification application. Please try again.",
        ),
      });
    }
  };

  const cardLevelError =
    actionError && !actionError.type ? actionError.message : null;

  return (
    <DashboardCard className="border-border space-y-5 border">
      <header className="space-y-1">
        <h2 className="font-heading text-ink text-lg font-bold">
          Supporting documents
        </h2>
        <p className="text-ink/60 text-xs">PDF, JPG or PNG</p>
      </header>

      <section
        aria-label="Required documents progress"
        className="flex items-center gap-3"
      >
        <span
          role="progressbar"
          aria-label="Required documents attached"
          aria-valuemin={0}
          aria-valuemax={requiredTypes.length}
          aria-valuenow={attachedRequiredCount}
          className="bg-border block h-2 flex-1 overflow-hidden rounded-full"
        >
          <span
            className="bg-primary block h-full rounded-full transition-all duration-300"
            style={{ width: `${completionPercent}%` }}
          />
        </span>
        <output className="text-ink/75 shrink-0 text-xs font-semibold">
          {attachedRequiredCount} of {requiredTypes.length} attached
        </output>
      </section>

      {!hasDraft && showSubmitSection && (
        <p className="bg-canvas text-ink/65 rounded-xl px-3.5 py-2.5 text-xs">
          Fill in your professional information on the left, then upload each
          required document below (or click Save draft first).
        </p>
      )}

      {cardLevelError && (
        <p
          role="alert"
          className="bg-status-severe-bg text-status-severe-text flex items-start gap-2 rounded-xl px-3.5 py-2.5 text-xs font-medium"
        >
          <AlertCircle
            size={15}
            aria-hidden="true"
            className="mt-0.5 shrink-0"
          />
          <span>{cardLevelError}</span>
        </p>
      )}

      <ul className="space-y-2.5">
        {requiredTypes.map((docType) => {
          const attached = documentsByType.get(docType) ?? null;
          return (
            <VerificationDocumentRow
              key={docType}
              documentType={docType}
              attachedDocument={attached}
              showReviewBadge={showReviewBadges}
              canUpload={canUpload}
              canRemove={canRemove}
              uploadProgress={
                activeUpload?.type === docType ? activeUpload.progress : null
              }
              isRemoving={removingId === (attached?.documentId ?? "")}
              disabled={isBusy}
              rowError={
                actionError?.type === docType ? actionError.message : null
              }
              onSelectFile={(type, file) => void handleUploadFile(type, file)}
              onRemove={(docId) => void handleRemoveDocument(docId)}
            />
          );
        })}

        {extraDocuments.map((doc) => (
          <VerificationDocumentRow
            key={doc.documentId}
            documentType={doc.documentType}
            attachedDocument={doc}
            showReviewBadge={showReviewBadges}
            canUpload={false}
            canRemove={canRemove}
            uploadProgress={null}
            isRemoving={removingId === doc.documentId}
            disabled={isBusy}
            rowError={null}
            onSelectFile={(type, file) => void handleUploadFile(type, file)}
            onRemove={(docId) => void handleRemoveDocument(docId)}
          />
        ))}
      </ul>

      {showSubmitSection && (
        <footer className="border-border space-y-4 border-t pt-4">
          <label
            htmlFor={declarationId}
            className="text-ink/80 flex cursor-pointer items-start gap-2.5 text-xs font-medium"
          >
            <input
              id={declarationId}
              type="checkbox"
              checked={declarationAccepted}
              disabled={isBusy || !hasDraft}
              onChange={(event) => setDeclarationAccepted(event.target.checked)}
              className="accent-primary mt-0.5 h-4 w-4 shrink-0 rounded"
            />
            <span>
              I confirm that the information and documents provided are
              accurate.
            </span>
          </label>

          <Button
            type="button"
            variant="primary"
            size="md"
            disabled={!canClickSubmit}
            onClick={() => void handleSubmitApplication()}
            className="w-full justify-center"
          >
            {submitApplication.isPending
              ? "Submitting application..."
              : "Submit application"}
          </Button>
        </footer>
      )}
    </DashboardCard>
  );
}
