import AdminAvatar from "./AdminAvatar";
import { useInfiniteQuery } from "@tanstack/react-query";
import { useState } from "react";
import { History } from "lucide-react";
import { Link } from "react-router";
import DashboardCard from "../../components/cards/DashboardCard";
import Button from "../../components/ui/Button";
import Pending from "../../components/ui/Pending";
import { useAuth } from "../../context/AuthContext";
import { secureFetch } from "../../services/api";
import { demoActivity } from "./Review.mock";
import type { Activity } from "./AdminDashboardTypes";

const actions: Record<string, string> = {
  CREATE: "Created a child profile and linked the parent",
  LINK: "Linked an existing child to the parent",
  REVOKE: "Removed the parent’s access",
  REJECT: "Rejected the family request",
  APPROVE: "Approved the doctor’s application",
  REQUEST_CHANGES: "Requested changes to the application",
  REVIEW_STARTED: "Started reviewing the application",
  REVIEW_RELEASED: "Returned the application to the queue",
  REVIEW_FORCE_RELEASED: "Released another reviewer’s application",
  DOCUMENT_ACCEPTED: "Accepted a document",
  DOCUMENT_REJECTED: "Rejected a document",
  DOCUMENT_REVIEWED: "Reviewed a document",
  SUSPENDED: "Suspended doctor access",
  REINSTATED: "Restored doctor access",
  REVOKED: "Revoked doctor verification",
};

function useActivity(section: "family" | "verification") {
  const { user, isMockAuth } = useAuth();
  const path =
    section === "family"
      ? "/administration/family/admin"
      : "/doctor-verifications/admin";
  return useInfiniteQuery({
    queryKey: ["admin-dashboard", user?.id, isMockAuth, "activity", section],
    initialPageParam: 0,
    queryFn: async ({
      pageParam,
      signal,
    }): Promise<{ content: Activity[]; last: boolean }> =>
      isMockAuth
        ? { content: demoActivity(section), last: true }
        : secureFetch(`${path}/activity?page=${pageParam}`, { signal }),
    getNextPageParam: (page, pages) => (page.last ? undefined : pages.length),
  });
}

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
        ? "Rejected the doctor’s application"
        : actions[entry.action] || "Updated the review";
  return (
    <li className="py-4">
      <Link
        to={target}
        className="hover:bg-canvas grid gap-2 rounded-xl p-2 sm:grid-cols-[1fr_2fr_auto]"
      >
        <div className="min-w-0">
          <div className="mb-2">
            <AdminAvatar
              userId={entry.reviewerId}
              name={entry.reviewer}
              className="h-8 w-8 text-xs"
            />
          </div>
          <p className="text-sm font-semibold wrap-break-word">
            {entry.reviewer || "Admin name unavailable"}
          </p>
          <p className="text-xs text-gray-500">
            {family ? "Family request" : "Doctor verification"}
          </p>
        </div>
        <div className="min-w-0 text-sm wrap-break-word">
          <p className="font-semibold">{action}</p>
          {family ? (
            <div className="space-y-2 text-gray-600">
              {(entry.subject || "Name unavailable")
                .split(" · ")
                .map((name, index) => (
                  <div key={index} className="flex items-center gap-2">
                    <AdminAvatar
                      userId={index === 0 ? entry.parentId : entry.childId}
                      name={name.replace(/^(Parent|Child):\s*/, "")}
                      className="h-7 w-7 text-xs"
                    />
                    {name}
                  </div>
                ))}
            </div>
          ) : (
            <div className="flex items-center gap-2 text-gray-600">
              <AdminAvatar
                userId={entry.doctorUserId}
                name={entry.subject}
                className="h-7 w-7 text-xs"
              />
              {entry.subject || "Name unavailable"}
            </div>
          )}
          {entry.fileName && <p className="text-gray-500">{entry.fileName}</p>}
          {entry.reason && (
            <p className="mt-1 text-gray-600">Reason: {entry.reason}</p>
          )}
        </div>
        <time dateTime={entry.at} className="text-xs text-gray-500">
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
  const family = useActivity("family");
  const doctors = useActivity("verification");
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
    // Each source must cover the next page before the two lists are merged.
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
      <h3 className="flex items-center gap-2 text-lg">
        <History className="text-primary h-5 w-5" />
        Admin activity
      </h3>
      <p className="text-sm text-gray-500">
        Select a decision to open its details.
      </p>
      {sources.map(
        (source, index) =>
          source.isError && (
            <div
              key={index}
              role="alert"
              className="flex items-center gap-3 text-sm"
            >
              Couldn’t load {index === 0 ? "family" : "doctor"} activity.
              <Button
                size="sm"
                variant="outline"
                onClick={() => source.refetch()}
              >
                Retry
              </Button>
            </div>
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
