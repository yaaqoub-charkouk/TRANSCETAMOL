import { AlertCircle, Paperclip, Trash2, Upload } from "lucide-react";
import { type ChangeEvent, useId, useRef, useState } from "react";
import {
  ALLOWED_VERIFICATION_MIME_TYPES,
  DOCUMENT_TYPE_LABELS,
  type DocumentReviewStatus,
  type VerificationDocument,
  type VerificationDocumentType,
} from "../../../../types/verification";
import Button from "../../../ui/Button";

const MAX_FILE_SIZE_BYTES = 50 * 1024 * 1024;
const ACCEPT_FILE_ATTR = ALLOWED_VERIFICATION_MIME_TYPES.join(",");

const REVIEW_STATUS_META: Record<
  DocumentReviewStatus,
  { label: string; badgeClass: string }
> = {
  PENDING: { label: "Pending", badgeClass: "bg-amber-50 text-amber-700" },
  ACCEPTED: {
    label: "Accepted",
    badgeClass: "bg-status-active-bg text-status-active-text",
  },
  REJECTED: {
    label: "Rejected",
    badgeClass: "bg-status-severe-bg text-status-severe-text",
  },
};

export interface VerificationDocumentRowProps {
  documentType: VerificationDocumentType;
  attachedDocument: VerificationDocument | null;
  showReviewBadge: boolean;
  canUpload: boolean;
  canRemove: boolean;
  uploadProgress: number | null;
  isRemoving: boolean;
  disabled: boolean;
  rowError: string | null;
  onSelectFile: (documentType: VerificationDocumentType, file: File) => void;
  onRemove: (documentId: string) => void;
}

export default function VerificationDocumentRow({
  documentType,
  attachedDocument,
  showReviewBadge,
  canUpload,
  canRemove,
  uploadProgress,
  isRemoving,
  disabled,
  rowError,
  onSelectFile,
  onRemove,
}: VerificationDocumentRowProps) {
  const fileInputId = useId();
  const fileInputRef = useRef<HTMLInputElement>(null);
  const [validationError, setValidationError] = useState<string | null>(null);

  const label = DOCUMENT_TYPE_LABELS[documentType];
  const isUploading = uploadProgress !== null;

  const handleFileChange = (event: ChangeEvent<HTMLInputElement>) => {
    const file = event.target.files?.[0];
    event.target.value = "";
    if (!file) return;

    if (file.size <= 0) {
      setValidationError("Selected file is empty.");
      return;
    }
    if (file.size > MAX_FILE_SIZE_BYTES) {
      setValidationError("File must be 50 MB or smaller.");
      return;
    }
    if (
      !(ALLOWED_VERIFICATION_MIME_TYPES as readonly string[]).includes(
        file.type,
      )
    ) {
      setValidationError("Unsupported format. Use PDF, JPEG, or PNG.");
      return;
    }

    setValidationError(null);
    onSelectFile(documentType, file);
  };

  const displayError = validationError ?? rowError;
  const reviewMeta = attachedDocument
    ? REVIEW_STATUS_META[attachedDocument.reviewStatus]
    : null;

  return (
    <li className="border-border rounded-2xl border p-3.5">
      <article className="space-y-2.5">
        <section className="flex flex-col gap-2.5 sm:flex-row sm:items-center sm:justify-between">
          <span className="text-ink text-sm font-bold">{label}</span>

          <input
            id={fileInputId}
            ref={fileInputRef}
            type="file"
            accept={ACCEPT_FILE_ATTR}
            disabled={!canUpload || disabled}
            onChange={handleFileChange}
            className="sr-only"
          />

          {attachedDocument ? (
            <span className="flex min-w-0 items-center justify-between gap-2 sm:justify-end">
              <span className="flex min-w-0 items-center gap-1.5 text-xs">
                <Paperclip
                  size={14}
                  aria-hidden="true"
                  className="text-primary shrink-0"
                />
                <span className="text-ink truncate font-medium">
                  {attachedDocument.fileName ?? "Attached file"}
                </span>
              </span>

              {(showReviewBadge ||
                attachedDocument.reviewStatus !== "PENDING") &&
                reviewMeta && (
                  <span
                    className={`inline-flex shrink-0 items-center rounded-full px-2 py-0.5 text-xs font-semibold ${reviewMeta.badgeClass}`}
                  >
                    {reviewMeta.label}
                  </span>
                )}

              {canRemove && (
                <Button
                  type="button"
                  variant="ghost"
                  size="xs"
                  disabled={disabled}
                  onClick={() => onRemove(attachedDocument.documentId)}
                  aria-label={`Remove ${label}`}
                  className="text-ink/55 shrink-0 px-1.5 hover:text-red-600"
                >
                  <Trash2 size={15} aria-hidden="true" />
                  {isRemoving && <span className="text-xs">Removing...</span>}
                </Button>
              )}
            </span>
          ) : canUpload ? (
            <Button
              type="button"
              variant="outline"
              size="xs"
              disabled={disabled}
              onClick={() => fileInputRef.current?.click()}
              aria-label={`Upload ${label}`}
              className="text-primary border-primary/40 hover:bg-primary/5 gap-1.5 self-start px-3.5 sm:self-center"
            >
              <Upload size={13} aria-hidden="true" />
              {isUploading ? "Uploading..." : "Upload"}
            </Button>
          ) : (
            <span className="text-ink/45 text-xs font-medium">
              Not attached
            </span>
          )}
        </section>

        {isUploading && (
          <section aria-live="polite" className="space-y-1">
            <p className="text-ink/70 flex items-center justify-between text-xs font-semibold">
              <span>
                {uploadProgress < 100
                  ? "Uploading file..."
                  : "Attaching to application..."}
              </span>
              <output>{uploadProgress}%</output>
            </p>
            <span
              role="progressbar"
              aria-label={`${label} upload progress`}
              aria-valuemin={0}
              aria-valuemax={100}
              aria-valuenow={uploadProgress}
              className="bg-border block h-1.5 w-full overflow-hidden rounded-full"
            >
              <span
                className="bg-primary block h-full rounded-full transition-all duration-150"
                style={{ width: `${uploadProgress}%` }}
              />
            </span>
          </section>
        )}

        {attachedDocument?.reviewComment && (
          <p
            role="note"
            className={`rounded-xl px-3 py-2 text-xs ${
              attachedDocument.reviewStatus === "REJECTED"
                ? "bg-status-severe-bg text-status-severe-text font-medium"
                : "bg-canvas text-ink/75"
            }`}
          >
            Reviewer note
            {attachedDocument.reviewerName
              ? ` (${attachedDocument.reviewerName})`
              : ""}
            : {attachedDocument.reviewComment}
          </p>
        )}

        {displayError && (
          <p
            role="alert"
            className="text-status-severe-text flex items-start gap-1.5 text-xs font-medium"
          >
            <AlertCircle
              size={13}
              aria-hidden="true"
              className="mt-0.5 shrink-0"
            />
            <span>{displayError}</span>
          </p>
        )}
      </article>
    </li>
  );
}
