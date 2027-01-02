import AdminAvatar from "./AdminAvatar";
import DashboardCard from "../../components/cards/DashboardCard";
import { formatDate, formatLabel } from "../../utils/formatDisplay";
import {
  Badge,
  Decision,
  Fields,
  ReviewFile,
  ReviewState,
} from "./ReviewControls";
import { doctorName, useReview, verificationPath } from "./adminReviewApi";
import type { ApplicationDetail, Evidence } from "./ReviewTypes";
import DoctorAccess from "./DoctorAccess";

function DocumentRow({
  document,
  path,
  canReview,
  required,
}: {
  document: Evidence;
  path: string;
  canReview: boolean;
  required: boolean;
}) {
  const base = `${path}/documents/${document.documentId}`;
  const title = formatLabel(document.documentType);
  return (
    <li className="border-border space-y-3 rounded-xl border p-4">
      <header className="flex flex-wrap items-center justify-between gap-2">
        <h4 className="text-ink text-sm font-semibold">
          {title}{" "}
          {required && (
            <span className="font-normal text-gray-500">(Required)</span>
          )}
        </h4>
        <Badge status={document.reviewStatus} />
      </header>
      <p className="text-xs wrap-break-word text-gray-500">
        {document.fileName}
      </p>
      <Fields
        people={{ Reviewer: document.reviewedByUserId }}
        fields={{
          Number: document.documentNumber,
          Authority: document.issuingAuthority,
          Country: document.issuingCountry,
          Issued: document.issuedOn && formatDate(document.issuedOn),
          Expires: document.expiresOn && formatDate(document.expiresOn),
          Comment: document.reviewComment,
          Reviewer: document.reviewerName,
          Reviewed: document.reviewedAt && formatDate(document.reviewedAt),
        }}
      />
      <footer className="flex flex-wrap gap-2">
        <ReviewFile
          title={document.fileName || title}
          path={`${base}/content`}
        />
        {canReview && document.reviewStatus !== "ACCEPTED" && (
          <Decision
            patch
            label="Accept document"
            path={`${base}/review`}
            body={{ status: "ACCEPTED" }}
            field="comment"
            minimum={0}
          >
            Accept this {title.toLowerCase()}?
          </Decision>
        )}
        {canReview && document.reviewStatus !== "REJECTED" && (
          <Decision
            patch
            label="Reject document"
            danger
            path={`${base}/review`}
            body={{ status: "REJECTED" }}
            field="comment"
          >
            Explain what is wrong with this document.
          </Decision>
        )}
      </footer>
    </li>
  );
}

export default function ApplicationReview({ id }: { id: string }) {
  const path = `${verificationPath}/applications/${id}`;
  const query = useReview<ApplicationDetail>(path);
  if (!query.data || query.isError)
    return (
      <DashboardCard>
        <ReviewState query={query} />
      </DashboardCard>
    );
  const {
    summary,
    reviewerName,
    professionalSnapshot: license,
    documents,
    allowedActions,
    finalReview,
    applicantNote,
  } = query.data;
  const required = ["IDENTITY_DOCUMENT", "MEDICAL_DEGREE", "MEDICAL_LICENSE"];
  if (summary.professionalCategory === "SPECIALIST")
    required.push("SPECIALTY_CERTIFICATE");
  const missing = required.filter(
    (type) =>
      !documents.some(
        (doc) => doc.documentType === type && doc.reviewStatus === "ACCEPTED",
      ),
  );
  const can = (action: string) => allowedActions.includes(action);

  return (
    <section className="min-w-0 space-y-6">
      <DashboardCard className="space-y-5">
        <header className="flex flex-wrap items-center justify-between gap-2">
          <h2 className="font-heading text-ink flex items-center gap-3 text-lg font-bold wrap-break-word">
            <AdminAvatar
              userId={summary.doctorUserId}
              name={doctorName(summary)}
            />
            {doctorName(summary)}
          </h2>
          <Badge status={summary.status} />
        </header>
        <Fields
          people={{ "Assigned reviewer": summary.assignedReviewerUserId }}
          fields={{
            Category: formatLabel(summary.professionalCategory),
            Specialty: summary.specialtyName,
            Revision: String(summary.revision),
            Submitted: summary.submittedAt && formatDate(summary.submittedAt),
            "Assigned reviewer": reviewerName,
            "License number": license.licenceNumber,
            Authority: license.licenseIssuingAuthority,
            Country: license.licenseIssuingCountry,
            Issued:
              license.licenseIssuedOn && formatDate(license.licenseIssuedOn),
            Expires:
              license.licenseExpiresOn && formatDate(license.licenseExpiresOn),
            "Applicant note": applicantNote,
          }}
        />
        {can("START_REVIEW") && (
          <p className="text-sm text-gray-600">
            Start a review to check the documents and record a decision.
          </p>
        )}
        {can("START_REVIEW") && (
          <Decision label="Start review" path={`${path}/start-review`}>
            Assign this application to you for review?
          </Decision>
        )}
        {can("FORCE_RELEASE_REVIEW") && (
          <section className="space-y-3">
            <p className="text-sm text-gray-500">
              Another reviewer holds this application.
            </p>
            <Decision
              label="Release another reviewer's claim"
              danger
              path={`${path}/force-release-review`}
              field="reason"
              minimum={10}
              limit={1000}
            >
              Return this application to the queue and remove its current
              reviewer.
            </Decision>
          </section>
        )}
        <section className="border-border border-t pt-4">
          <h3 className="font-heading text-ink mb-3 text-base font-bold">
            Documents ({required.length - missing.length} of {required.length}{" "}
            required accepted)
          </h3>
          {can("REVIEW_DOCUMENTS") && (
            <p className="bg-canvas mb-4 rounded-xl p-4 text-sm">
              Open each file and compare it with the doctor&apos;s details.
              Accept valid documents or explain why a document needs correction.
            </p>
          )}
          {documents.length === 0 && (
            <p className="text-sm text-gray-500">No documents attached.</p>
          )}
          <ul className="space-y-3">
            {documents.map((doc) => (
              <DocumentRow
                key={doc.documentId}
                document={doc}
                path={path}
                canReview={can("REVIEW_DOCUMENTS")}
                required={required.includes(doc.documentType)}
              />
            ))}
          </ul>
        </section>
        {finalReview && (
          <section className="border-border space-y-3 border-t pt-4">
            <h3 className="font-heading text-ink text-base font-bold">
              Final review
            </h3>
            <Fields
              people={{ Reviewer: finalReview.reviewedByUserId }}
              fields={{
                Decision:
                  finalReview.decision === "APPROVE"
                    ? "Approved"
                    : finalReview.decision === "REJECT"
                      ? "Rejected"
                      : "Changes requested",
                Reason: finalReview.reason,
                Reviewer: finalReview.reviewerName || "Name unavailable",
                Reviewed: formatDate(finalReview.reviewedAt),
              }}
            />
          </section>
        )}
        {can("APPROVE") && missing.length === 0 && (
          <p className="bg-status-active-bg text-status-active-text rounded-xl p-3 text-sm">
            All required documents are accepted. Review the application before
            approving access.
          </p>
        )}
        {can("APPROVE") && missing.length > 0 && (
          <p className="bg-status-pending-bg text-status-pending-text rounded-xl p-3 text-sm">
            Approval requires acceptance of:{" "}
            {missing.map(formatLabel).join(", ")}.
          </p>
        )}
        <footer className="flex flex-wrap gap-2">
          {can("RELEASE_REVIEW") && (
            <Decision label="Release review" path={`${path}/release-review`}>
              Return this application to the queue. Document reviews will be
              kept.
            </Decision>
          )}
          {can("REQUEST_CHANGES") && (
            <Decision
              label="Request changes"
              path={`${path}/request-changes`}
              field="reason"
              minimum={10}
            >
              Explain what the doctor needs to correct in the next revision.
            </Decision>
          )}
          {can("REJECT") && (
            <Decision
              label="Reject application"
              danger
              path={`${path}/reject`}
              field="reason"
              minimum={10}
            >
              Record the reason for refusing this application.
            </Decision>
          )}
          {can("APPROVE") && (
            <Decision
              label="Approve doctor"
              path={`${path}/approve`}
              disabled={missing.length > 0}
              field="comment"
              minimum={0}
              limit={1000}
            >
              Approve this application and request doctor access for{" "}
              {doctorName(summary)}?
            </Decision>
          )}
        </footer>
      </DashboardCard>
      <DoctorAccess doctorId={summary.doctorUserId} />
    </section>
  );
}
