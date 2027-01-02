import clsx from "clsx";
import AdminAvatar from "./AdminAvatar";
import { useState } from "react";
import { useParams, useSearchParams } from "react-router";
import DashboardCard from "../../components/cards/DashboardCard";
import Button from "../../components/ui/Button";
import {
  formatDate,
  formatFullName,
  formatLabel,
} from "../../utils/formatDisplay";
import {
  Badge,
  Decision,
  Fields,
  ReviewFile,
  ReviewLink,
  ReviewList,
  ReviewPanel,
  ReviewState,
} from "./ReviewControls";
import { familyPath, useReview } from "./adminReviewApi";
import type { Candidate, FamilyDetail, FamilyRequest } from "./ReviewTypes";

const route = "/admin/family";
const statusTabs = [
  { value: "PENDING", label: "Pending" },
  { value: "APPROVING", label: "In progress" },
  { value: "APPROVED", label: "Approved" },
  { value: "REJECTED", label: "Rejected" },
];

function parentName(request: FamilyRequest) {
  return formatFullName(
    request.parentFirstName,
    request.parentLastName,
    "Parent name unavailable",
  );
}

function childName(request: FamilyRequest) {
  return formatFullName(
    request.firstName,
    request.lastName,
    "Child name unavailable",
  );
}

function ChildDecision({ request }: { request: FamilyRequest }) {
  const [childId, setChildId] = useState("");
  const candidates = useReview<Candidate[]>(
    `${familyPath}/${request.id}/candidates`,
  );
  const approve = `${familyPath}/${request.id}/approve`;
  if (!candidates.data || candidates.isError)
    return <ReviewState query={candidates} />;

  return (
    <section className="space-y-4">
      <h3 className="font-heading text-ink text-base font-bold">
        Matching child profiles
      </h3>
      {candidates.data.length === 0 ? (
        <p className="text-sm text-gray-500">
          No matching profile. Check the proof before creating a new profile.
        </p>
      ) : (
        <fieldset className="space-y-2">
          <legend className="sr-only">Select a matching child profile</legend>
          {candidates.data.map((child) => (
            <label
              key={child.childId}
              className="border-border flex cursor-pointer items-start gap-3 rounded-xl border p-3 text-sm"
            >
              <input
                type="radio"
                name="child"
                className="accent-primary mt-1"
                checked={childId === child.childId}
                onChange={() => setChildId(child.childId)}
              />
              <AdminAvatar
                userId={child.childId}
                name={formatFullName(child.firstName, child.lastName, "")}
              />
              <span className="min-w-0 wrap-break-word">
                {formatFullName(child.firstName, child.lastName)} -{" "}
                {formatDate(child.dateOfBirth)}
                {candidates.data.length > 1 && (
                  <span className="block text-xs text-gray-500">
                    Profile ending in {child.childId.slice(-6)}
                  </span>
                )}
              </span>
            </label>
          ))}
        </fieldset>
      )}
      <footer className="flex flex-wrap gap-2">
        {candidates.data.length > 0 && (
          <Decision
            label="Approve link"
            path={approve}
            body={{ action: "LINK", childId }}
            disabled={
              !candidates.data.some((child) => child.childId === childId)
            }
          >
            Link {childName(request)} to {parentName(request)}? Confirm the
            proof matches this profile.
          </Decision>
        )}
        <Decision
          label="Create child profile"
          path={approve}
          body={{ action: "CREATE" }}
        >
          Create a new profile for {request.firstName} {request.lastName} and
          link it to {parentName(request)}?
          {candidates.data.length > 0 &&
            " Confirm that none of the matching profiles belong to this child."}
        </Decision>
      </footer>
    </section>
  );
}

function RemovalDecision({ detail }: { detail: FamilyDetail }) {
  const [confirmed, setConfirmed] = useState(false);
  const { request, currentLink, lastResponsibleReviewRequired } = detail;
  const retry = request.status === "APPROVING";
  if (!currentLink?.approved && !retry)
    return (
      <p role="alert" className="text-status-severe-text text-sm">
        This link is no longer active.
      </p>
    );
  return (
    <section className="space-y-4">
      {lastResponsibleReviewRequired && (
        <label className="bg-status-pending-bg text-status-pending-text flex items-start gap-3 rounded-xl p-4 text-sm">
          <input
            type="checkbox"
            checked={confirmed}
            onChange={(event) => setConfirmed(event.target.checked)}
            className="mt-1"
          />
          I confirm that removing this link will leave the child without a
          responsible adult.
        </label>
      )}
      <Decision
        label={retry ? "Retry removal" : "Approve removal"}
        danger
        disabled={lastResponsibleReviewRequired && !confirmed}
        path={`${familyPath}/${request.id}/approve`}
        body={{
          action: "REVOKE",
          confirmLastResponsible: confirmed || request.confirmLastResponsible,
        }}
      >
        Remove {parentName(request)}&apos;s access to {childName(request)}? The
        child&apos;s records will be preserved.
      </Decision>
    </section>
  );
}

function RequestDetail({ id }: { id: string }) {
  const path = `${familyPath}/${id}`;
  const query = useReview<FamilyDetail>(path);
  if (!query.data || query.isError)
    return (
      <DashboardCard>
        <ReviewState query={query} />
      </DashboardCard>
    );
  const { request, currentLink } = query.data;
  const pending = request.status === "PENDING";
  const retry = request.status === "APPROVING";
  const removal = request.type === "REMOVE_LINK";

  return (
    <DashboardCard className="space-y-5">
      <header className="flex flex-wrap items-center justify-between gap-3">
        <h2 className="font-heading text-ink text-lg font-bold">
          {removal ? "Remove family link" : "Add child"}
        </h2>
        <Badge status={request.status} />
      </header>
      {pending && (
        <p className="bg-canvas rounded-xl p-4 text-sm text-gray-700">
          {removal
            ? "Check why access should end and whether another adult will remain responsible."
            : "Compare the proof with the child's name and birth date. Link a match or create a profile if none fits."}
        </p>
      )}
      <Fields
        people={{ Parent: request.parentId, Child: request.childId }}
        fields={{
          Parent: parentName(request),
          Submitted: formatDate(request.submittedAt),
          Child: childName(request),
          "Date of birth":
            request.dateOfBirth && formatDate(request.dateOfBirth),
          Relationship:
            request.relationship && formatLabel(request.relationship),
          "Removal reason": request.reason,
          "Current link":
            currentLink && (currentLink.approved ? "Active" : "Inactive"),
          "Other responsible adult": currentLink?.approved
            ? currentLink.anotherResponsibleRemains
              ? "Yes"
              : "No"
            : undefined,
        }}
      />
      {request.proofFileId && (
        <section className="border-border flex flex-wrap items-center justify-between gap-3 border-y py-4">
          <hgroup className="min-w-0">
            <h3 className="font-heading text-ink text-sm font-bold">
              Supporting proof
            </h3>
            <p className="text-sm wrap-break-word text-gray-600">
              {request.proofFileName || "Family proof"}
            </p>
          </hgroup>
          <ReviewFile
            title={request.proofFileName || "Family proof"}
            path={`${path}/proof`}
          />
        </section>
      )}
      {request.decidedAt && (
        <Fields
          people={{ Reviewer: request.adminId }}
          fields={{
            Decision: retry
              ? "Approval awaiting completion"
              : request.status === "REJECTED"
                ? "Rejected"
                : request.decision === "REVOKE"
                  ? "Parent access removed"
                  : request.decision === "LINK"
                    ? "Existing child linked"
                    : "New child profile created",
            Reviewer: request.reviewerName || "Name unavailable",
            "Decision date": formatDate(request.decidedAt),
            "Rejection reason": request.rejectionReason,
          }}
        />
      )}
      {removal && (pending || retry) && <RemovalDecision detail={query.data} />}
      {!removal && pending && <ChildDecision request={request} />}
      {!removal && retry && request.decision && (
        <Decision
          label="Retry approval"
          path={`${path}/approve`}
          body={{
            action: request.decision,
            childId: request.decision === "LINK" ? request.childId : undefined,
          }}
        >
          Retry the original decision for this request.
        </Decision>
      )}
      {pending && (
        <footer className="border-border border-t pt-4">
          <Decision
            label="Reject request"
            danger
            field="reason"
            path={`${path}/reject`}
          >
            Explain why the request was rejected.
          </Decision>
        </footer>
      )}
    </DashboardCard>
  );
}

export default function FamilyRequests() {
  const { id } = useParams();
  const [params, setParams] = useSearchParams();
  const status = params.get("status") || "PENDING";
  const query = useReview<FamilyRequest[]>(`${familyPath}?status=${status}`);
  const back = `${route}?status=${status}`;
  return (
    <ReviewPanel title="Family requests" back={id ? back : undefined}>
      <ReviewList
        detail={id && <RequestDetail key={id} id={id} />}
        filters={
          <nav
            role="tablist"
            aria-label="Family request status"
            className="border-border flex flex-wrap items-center gap-x-4 gap-y-1 border-b"
          >
            {statusTabs.map((tab) => {
              const isSelected = status === tab.value;
              return (
                <Button
                  key={tab.value}
                  type="button"
                  role="tab"
                  variant="ghost"
                  size="sm"
                  aria-selected={isSelected}
                  onClick={() => setParams({ status: tab.value })}
                  className={clsx(
                    "-mb-px rounded-none border-b-2 px-1 pt-0 pb-2.5 text-sm font-semibold hover:bg-transparent",
                    isSelected
                      ? "border-primary text-primary"
                      : "text-ink/60 hover:text-ink border-transparent",
                  )}
                >
                  {tab.label}
                </Button>
              );
            })}
          </nav>
        }
      >
        {!query.data || query.isError ? (
          <ReviewState query={query} />
        ) : query.data.length === 0 ? (
          <p className="text-sm text-gray-500">No requests with this status.</p>
        ) : (
          query.data.map((request) => (
            <ReviewLink
              key={request.id}
              selected={request.id === id}
              to={`${route}/${request.id}?status=${status}`}
              userId={request.parentId}
              name={parentName(request)}
              childId={request.childId}
              childName={childName(request)}
              title={`Parent: ${parentName(request)}`}
              subtitle={`Child: ${childName(request)} - ${request.type === "ADD_CHILD" ? "Add child" : "Remove link"} (${formatDate(request.submittedAt)})`}
              status={request.status}
            />
          ))
        )}
      </ReviewList>
    </ReviewPanel>
  );
}
