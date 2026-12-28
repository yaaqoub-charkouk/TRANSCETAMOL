import AdminAvatar from "./AdminAvatar";
import { useState } from "react";
import { useParams, useSearchParams } from "react-router";
import DashboardCard from "../../components/cards/DashboardCard";
import Select from "../../components/ui/Select";
import { formatDate, formatLabel } from "../../utils/formatDisplay";
import {
  Badge,
  Decision,
  Fields,
  ReviewFile,
  ReviewLink,
  ReviewList,
  ReviewPanel,
  ReviewState,
  familyPath,
  useReview,
} from "./ReviewControls";
import type { Candidate, FamilyDetail, FamilyRequest } from "./ReviewTypes";

const route = "/admin/family";
const statuses = ["PENDING", "APPROVING", "APPROVED", "REJECTED"];

function parentName(request: FamilyRequest) {
  return (
    [request.parentFirstName, request.parentLastName]
      .filter(Boolean)
      .join(" ") || "Parent name unavailable"
  );
}

function childName(request: FamilyRequest) {
  return (
    [request.firstName, request.lastName].filter(Boolean).join(" ") ||
    "Child name unavailable"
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
    <div className="space-y-4">
      <h3 className="text-base">Matching child profiles</h3>
      {candidates.data.length === 0 ? (
        <p className="text-sm text-gray-500">
          No matching profile. Check the proof before creating a new profile.
        </p>
      ) : (
        <div className="space-y-2">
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
                name={`${child.firstName} ${child.lastName}`}
              />
              <span className="min-w-0 wrap-break-word">
                {child.firstName} {child.lastName} ·{" "}
                {formatDate(child.dateOfBirth)}
                {candidates.data.length > 1 && (
                  <span className="block text-xs text-gray-500">
                    Profile ending in {child.childId.slice(-6)}
                  </span>
                )}
              </span>
            </label>
          ))}
        </div>
      )}
      <div className="flex flex-wrap gap-2">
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
      </div>
    </div>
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
    <div className="space-y-4">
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
        Remove {parentName(request)}’s access to {childName(request)}? The
        child’s records will be preserved.
      </Decision>
    </div>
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
      <div className="flex flex-wrap items-center justify-between gap-3">
        <h3 className="text-lg">
          {removal ? "Remove family link" : "Add child"}
        </h3>
        <Badge status={request.status} />
      </div>
      {pending && (
        <p className="bg-canvas rounded-xl p-4 text-sm text-gray-700">
          {removal
            ? "Check why access should end and whether another adult will remain responsible."
            : "Compare the proof with the child’s name and birth date. Link a match or create a profile if none fits."}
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
        <div className="border-border flex flex-wrap items-center justify-between gap-3 border-y py-4">
          <div className="min-w-0">
            <h4>Supporting proof</h4>
            <p className="text-sm wrap-break-word text-gray-600">
              {request.proofFileName || "Family proof"}
            </p>
          </div>
          <ReviewFile
            title={request.proofFileName || "Family proof"}
            path={`${path}/proof`}
          />
        </div>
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
        <div className="border-border border-t pt-4">
          <Decision
            label="Reject request"
            danger
            field="reason"
            path={`${path}/reject`}
          >
            Explain why the request was rejected.
          </Decision>
        </div>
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
          <Select
            label="Status"
            isProfileSettingForm
            value={status}
            onChange={(e) => setParams({ status: e.target.value })}
          >
            {statuses.map((value) => (
              <option key={value} value={value}>
                {value === "APPROVING"
                  ? "Approval in progress"
                  : formatLabel(value)}
              </option>
            ))}
          </Select>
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
              subtitle={`Child: ${childName(request)} · ${request.type === "ADD_CHILD" ? "Add child" : "Remove link"} · ${formatDate(request.submittedAt)}`}
              status={request.status}
            />
          ))
        )}
      </ReviewList>
    </ReviewPanel>
  );
}
