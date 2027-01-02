import clsx from "clsx";
import { AlertCircle, Plus, Users } from "lucide-react";
import { useState } from "react";
import { useSearchParams } from "react-router";
import DashboardCard from "../../components/cards/DashboardCard";
import AddChildDialog from "../../components/features/family/AddChildDialog";
import ChildRow from "../../components/features/family/ChildRow";
import FamilyRequestTimeline from "../../components/features/family/FamilyRequestTimeline";
import PendingChildCard from "../../components/features/family/PendingChildCard";
import RequestRemovalDialog from "../../components/features/family/RequestRemovalDialog";
import Button from "../../components/ui/Button";
import Pending from "../../components/ui/Pending";
import { useFamilyRequests, useMyChildren } from "../../hooks/useFamily";
import type { ResponsibleChild } from "../../types/family";

type FamilyTab = "children" | "requests";

export default function FamilyPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const [isAddDialogOpen, setIsAddDialogOpen] = useState(false);
  const [removalTarget, setRemovalTarget] = useState<ResponsibleChild | null>(
    null,
  );
  const activeTab: FamilyTab =
    searchParams.get("tab") === "requests" ? "requests" : "children";

  const childrenQuery = useMyChildren();
  const requestsQuery = useFamilyRequests();

  const children = childrenQuery.data ?? [];
  const requests = requestsQuery.data ?? [];
  const childrenCount = children.length;
  const pendingRequests = requests.filter(
    (request) => request.status === "PENDING" || request.status === "APPROVING",
  );
  const pendingRequestsCount = pendingRequests.length;
  const pendingAddRequests = pendingRequests.filter(
    (request) => request.type === "ADD_CHILD",
  );
  const pendingRemovalByChildId = new Map(
    pendingRequests
      .filter((request) => request.type === "REMOVE_LINK" && request.childId)
      .map((request) => [request.childId!, request]),
  );

  const setActiveTab = (tab: FamilyTab) => {
    setSearchParams({ tab });
  };

  return (
    <section className="space-y-6">
      <header className="flex flex-wrap items-center justify-between gap-4">
        <div className="flex items-center gap-3">
          <div className="bg-primary/10 text-primary flex h-11 w-11 shrink-0 items-center justify-center rounded-2xl">
            <Users size={22} aria-hidden="true" />
          </div>
          <div>
            <h1 className="font-heading text-ink text-2xl font-extrabold tracking-tight">
              My Family
            </h1>
            <p className="text-ink/60 text-sm">
              Manage the children you care for and follow your requests.
            </p>
          </div>
        </div>

        <Button
          type="button"
          variant="primary"
          size="md"
          onClick={() => setIsAddDialogOpen(true)}
          className="gap-2"
        >
          <Plus size={18} aria-hidden="true" />
          Add a child
        </Button>
      </header>

      <div
        role="tablist"
        aria-label="My Family sections"
        className="border-border flex items-center gap-6 border-b"
      >
        <button
          id="family-tab-children"
          type="button"
          role="tab"
          aria-selected={activeTab === "children"}
          aria-controls="family-panel-children"
          onClick={() => setActiveTab("children")}
          className={clsx(
            "-mb-px inline-flex cursor-pointer items-center gap-2 border-b-2 pb-3 text-sm font-semibold transition-colors",
            activeTab === "children"
              ? "border-primary text-primary"
              : "text-ink/60 hover:text-ink border-transparent",
          )}
        >
          <span>Children</span>
          {childrenQuery.isSuccess && (
            <span className="bg-canvas text-ink/70 rounded-full px-2 py-0.5 text-xs font-semibold">
              {childrenCount}
            </span>
          )}
        </button>

        <button
          id="family-tab-requests"
          type="button"
          role="tab"
          aria-selected={activeTab === "requests"}
          aria-controls="family-panel-requests"
          onClick={() => setActiveTab("requests")}
          className={clsx(
            "-mb-px inline-flex cursor-pointer items-center gap-2 border-b-2 pb-3 text-sm font-semibold transition-colors",
            activeTab === "requests"
              ? "border-primary text-primary"
              : "text-ink/60 hover:text-ink border-transparent",
          )}
        >
          <span>Requests</span>
          {pendingRequestsCount > 0 && (
            <span className="bg-status-pending-bg text-status-pending-text rounded-full px-2 py-0.5 text-xs font-semibold">
              {pendingRequestsCount}
            </span>
          )}
        </button>
      </div>

      {activeTab === "children" ? (
        <div
          id="family-panel-children"
          role="tabpanel"
          aria-labelledby="family-tab-children"
        >
          {childrenQuery.isPending ? (
            <DashboardCard>
              <Pending rows={3} label="Loading your children" className="p-0" />
            </DashboardCard>
          ) : childrenQuery.isError ? (
            <DashboardCard className="flex flex-col items-center justify-center gap-3 py-10 text-center">
              <div className="bg-status-severe-bg text-status-severe-text flex h-11 w-11 items-center justify-center rounded-2xl">
                <AlertCircle size={20} aria-hidden="true" />
              </div>
              <p
                role="alert"
                className="font-heading text-ink text-sm font-bold"
              >
                Couldn&apos;t load your children.
              </p>
              <Button
                type="button"
                size="sm"
                disabled={childrenQuery.isFetching}
                onClick={() => void childrenQuery.refetch()}
              >
                {childrenQuery.isFetching ? "Loading..." : "Retry"}
              </Button>
            </DashboardCard>
          ) : children.length === 0 && pendingAddRequests.length === 0 ? (
            <DashboardCard className="flex flex-col items-center justify-center gap-3 py-14 text-center">
              <div className="bg-primary/10 text-primary flex h-12 w-12 items-center justify-center rounded-2xl">
                <Users size={22} aria-hidden="true" />
              </div>
              <h2 className="font-heading text-ink text-base font-bold">
                No linked children yet
              </h2>
              <p className="text-ink/60 max-w-sm text-sm">
                Add a child to manage their medical folder and appointments once
                an administrator reviews your proof.
              </p>
              <Button
                type="button"
                variant="primary"
                size="sm"
                onClick={() => setIsAddDialogOpen(true)}
                className="mt-1 gap-2"
              >
                <Plus size={16} aria-hidden="true" />
                Add a child
              </Button>
            </DashboardCard>
          ) : (
            <div className="space-y-4">
              {children.map((child) => (
                <ChildRow
                  key={child.patientId}
                  child={child}
                  pendingRemoval={pendingRemovalByChildId.get(child.patientId)}
                  onRequestRemoval={setRemovalTarget}
                />
              ))}
              {pendingAddRequests.map((request) => (
                <PendingChildCard key={request.id} request={request} />
              ))}
            </div>
          )}
        </div>
      ) : (
        <div
          id="family-panel-requests"
          role="tabpanel"
          aria-labelledby="family-tab-requests"
        >
          {requestsQuery.isPending ? (
            <DashboardCard>
              <Pending rows={3} label="Loading your requests" className="p-0" />
            </DashboardCard>
          ) : requestsQuery.isError ? (
            <DashboardCard className="flex flex-col items-center justify-center gap-3 py-10 text-center">
              <div className="bg-status-severe-bg text-status-severe-text flex h-11 w-11 items-center justify-center rounded-2xl">
                <AlertCircle size={20} aria-hidden="true" />
              </div>
              <p
                role="alert"
                className="font-heading text-ink text-sm font-bold"
              >
                Couldn&apos;t load your requests.
              </p>
              <Button
                type="button"
                size="sm"
                disabled={requestsQuery.isFetching}
                onClick={() => void requestsQuery.refetch()}
              >
                {requestsQuery.isFetching ? "Loading..." : "Retry"}
              </Button>
            </DashboardCard>
          ) : (
            <FamilyRequestTimeline
              requests={requests}
              childrenList={children}
              onAddChild={() => setIsAddDialogOpen(true)}
            />
          )}
        </div>
      )}

      <AddChildDialog
        open={isAddDialogOpen}
        onClose={() => setIsAddDialogOpen(false)}
        onSuccess={() => setActiveTab("requests")}
      />

      <RequestRemovalDialog
        child={removalTarget}
        onClose={() => setRemovalTarget(null)}
      />
    </section>
  );
}
