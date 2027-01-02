import { History } from "lucide-react";
import { useState } from "react";
import { Link } from "react-router";
import DashboardCard from "../../components/cards/DashboardCard";
import Button from "../../components/ui/Button";
import Pending from "../../components/ui/Pending";
import { useAdminActivity } from "../../hooks/useAdminDashboard";
import AdminAvatar from "./AdminAvatar";
import type { Activity } from "./AdminDashboardTypes";

const actions: Record<string, string> = {
  CREATE: "Created a child profile and linked the parent",
  LINK: "Linked an existing child to the parent",
  REVOKE: "Removed the parent's access",
  REJECT: "Rejected the family request",
  APPROVE: "Approved the doctor's application",
  REQUEST_CHANGES: "Requested changes to the application",
  REVIEW_STARTED: "Started reviewing the application",
  REVIEW_RELEASED: "Returned the application to the queue",
  REVIEW_FORCE_RELEASED: "Released another reviewer's application",
  DOCUMENT_ACCEPTED: "Accepted a document",
  DOCUMENT_REJECTED: "Rejected a document",
  DOCUMENT_REVIEWED: "Reviewed a document",
  SUSPENDED: "Suspended doctor access",
  REINSTATED: "Restored doctor access",
  REVOKED: "Revoked doctor verification",
};

function ActivityRow({ entry }: { entry: Activity }) {
  const family = !!entry.status;
  const target = family
    ? `/admin/family/${entry.id}?status=${entry.status}`
    : entry.applicationId
      ? `/admin/verification/${entry.applicationId}?status=`
      : `/admin/verification/doctors/${entry.doctorUserId}`;
  const action =
    entry.status === "APPROVING"
      ? "Approval awaiting completion"
      : !family && entry.action === "REJECT"
        ? "Rejected the doctor's application"
        : actions[entry.action] || "Updated the review";
  const familyParts = (entry.subject || "Name unavailable").split(
    /\s*\u00b7\s*/,
  );

  return (
    <li className="py-4">
      <Link
        to={target}
        className="hover:bg-canvas flex flex-col gap-3 rounded-xl p-2 sm:flex-row sm:items-start sm:justify-between"
      >
        <section className="min-w-0 sm:w-52 sm:shrink-0">
          <span className="mb-2 block">
            <AdminAvatar
              userId={entry.reviewerId}
              name={entry.reviewer ?? ""}
              className="h-8 w-8 text-xs"
            />
          </span>
          <p className="text-sm font-semibold wrap-break-word">
            {entry.reviewer || "Admin name unavailable"}
          </p>
          <p className="text-xs text-gray-500">
            {family ? "Family request" : "Doctor verification"}
          </p>
        </section>
        <section className="min-w-0 flex-1 space-y-1 text-sm wrap-break-word">
          <p className="font-semibold">{action}</p>
          {family ? (
            <ul className="space-y-2 text-gray-600">
              {familyParts.map((name, index) => (
                <li key={index} className="flex items-center gap-2">
                  <AdminAvatar
                    userId={index === 0 ? entry.parentId : entry.childId}
                    name={name.replace(/^(Parent|Child):\s*/, "")}
                    className="h-7 w-7 text-xs"
                  />
                  <span>{name}</span>
                </li>
              ))}
            </ul>
          ) : (
            <p className="flex items-center gap-2 text-gray-600">
              <AdminAvatar
                userId={entry.doctorUserId}
                name={entry.subject ?? ""}
                className="h-7 w-7 text-xs"
              />
              <span>{entry.subject || "Name unavailable"}</span>
            </p>
          )}
          {entry.fileName && <p className="text-gray-500">{entry.fileName}</p>}
          {entry.reason && (
            <p className="mt-1 text-gray-600">Reason: {entry.reason}</p>
          )}
        </section>
        <time dateTime={entry.at} className="shrink-0 text-xs text-gray-500">
          {new Date(entry.at).toLocaleString("en-GB", {
            dateStyle: "medium",
            timeStyle: "short",
          })}
        </time>
      </Link>
    </li>
  );
}

const PAGE_SIZE = 5;

export default function AdminActivity() {
  const [page, setPage] = useState(0);
  const family = useAdminActivity("family");
  const doctors = useAdminActivity("verification");
  const sources = [family, doctors];
  const items = sources
    .flatMap(
      (source) => source.data?.pages.flatMap((page) => page.content) ?? [],
    )
    .sort((a, b) => Date.parse(b.at) - Date.parse(a.at));
  const loading = sources.some((source) => source.isFetching);
  const hasMore = sources.some((source) => source.hasNextPage);
  const current = Math.min(
    page,
    Math.max(0, Math.ceil(items.length / PAGE_SIZE) - 1),
  );
  const end = (current + 1) * PAGE_SIZE;
  const canAdvance = items.length > end || hasMore;

  async function nextPage() {
    const pending = sources.filter(
      (source) =>
        source.hasNextPage &&
        source.data &&
        source.data.pages.flatMap((batch) => batch.content).length <
          end + PAGE_SIZE,
    );
    const results = await Promise.all(
      pending.map((source) => source.fetchNextPage()),
    );
    if (results.every((result) => !result.isError)) setPage(current + 1);
  }

  return (
    <DashboardCard className="space-y-3">
      <header className="space-y-1">
        <h2 className="font-heading text-ink flex items-center gap-2 text-lg font-bold">
          <History className="text-primary h-5 w-5" aria-hidden="true" />
          Admin activity
        </h2>
        <p className="text-sm text-gray-500">
          Select a decision to open its details.
        </p>
      </header>
      {sources.map(
        (source, index) =>
          source.isError && (
            <p
              key={index}
              role="alert"
              className="flex items-center gap-3 text-sm"
            >
              <span>
                Couldn&apos;t load {index === 0 ? "family" : "doctor"} activity.
              </span>
              <Button
                type="button"
                size="sm"
                variant="outline"
                onClick={() => source.refetch()}
              >
                Retry
              </Button>
            </p>
          ),
      )}
      {items.length === 0 && loading && <Pending rows={2} />}
      {items.length === 0 && sources.every((source) => source.isSuccess) && (
        <p className="text-sm text-gray-500">No admin actions yet.</p>
      )}
      <ul className="divide-y divide-stone-200">
        {items.slice(end - PAGE_SIZE, end).map((entry) => (
          <ActivityRow key={entry.id} entry={entry} />
        ))}
      </ul>
      {items.length > 0 && (
        <nav
          aria-label="Admin activity pages"
          className="flex items-center justify-between gap-2"
        >
          <Button
            type="button"
            size="sm"
            variant="outline"
            disabled={loading || current === 0}
            onClick={() => setPage(current - 1)}
          >
            Previous
          </Button>
          <span aria-live="polite" className="text-sm text-gray-500">
            Page {current + 1}
          </span>
          <Button
            type="button"
            size="sm"
            variant="outline"
            disabled={loading || !canAdvance}
            onClick={nextPage}
          >
            Next
          </Button>
        </nav>
      )}
    </DashboardCard>
  );
}
