import { CheckCircle2, Plus, RefreshCw, UserMinus, X } from "lucide-react";
import { useMemo, useState } from "react";
import { useDoctorSecretaries } from "../../../../hooks/useDoctorSecretaries";
import {
  formatSecretaryName,
  type DoctorSecretaryAssignment,
} from "../../../../types/secretary";
import { formatDashboardDate } from "../../../../utils/formatDisplay";
import DashboardCard from "../../../cards/DashboardCard";
import Avatar from "../../../ui/Avatar";
import Button from "../../../ui/Button";
import Pending from "../../../ui/Pending";
import AssignSecretaryDialog from "./AssignSecretaryDialog";
import RemoveSecretaryDialog from "./RemoveSecretaryDialog";

export default function SecretaryManagementTab() {
  const secretariesQuery = useDoctorSecretaries();
  const [assignOpen, setAssignOpen] = useState(false);
  const [removingAssignment, setRemovingAssignment] =
    useState<DoctorSecretaryAssignment | null>(null);
  const [statusMessage, setStatusMessage] = useState<string | null>(null);

  const assignments = useMemo(
    () => secretariesQuery.data ?? [],
    [secretariesQuery.data],
  );
  const activeSecretaryIds = useMemo(
    () =>
      new Set(
        assignments
          .filter((item) => item.status === "ACTIVE")
          .map((item) => item.secretaryId),
      ),
    [assignments],
  );

  return (
    <section className="space-y-4">
      {statusMessage && (
        <p
          role="status"
          className="bg-status-active-bg text-status-active-text flex items-center justify-between gap-3 rounded-2xl px-4 py-3 text-sm font-semibold"
        >
          <span className="flex items-center gap-2">
            <CheckCircle2 size={16} aria-hidden="true" className="shrink-0" />
            <span>{statusMessage}</span>
          </span>
          <Button
            type="button"
            variant="ghost"
            size="xs"
            aria-label="Dismiss notification"
            onClick={() => setStatusMessage(null)}
            className="text-status-active-text px-1"
          >
            <X size={14} aria-hidden="true" />
          </Button>
        </p>
      )}

      <DashboardCard className="border-border space-y-5 border">
        <header className="flex flex-wrap items-center justify-between gap-3">
          <h2 className="font-heading text-ink text-lg font-bold">
            Secretary assignments
          </h2>
          <Button
            type="button"
            variant="primary"
            size="sm"
            onClick={() => {
              setStatusMessage(null);
              setAssignOpen(true);
            }}
            className="gap-1.5"
          >
            <Plus size={15} aria-hidden="true" />
            Assign secretary
          </Button>
        </header>

        {secretariesQuery.isPending && !secretariesQuery.data ? (
          <Pending rows={3} label="Loading secretary assignments" />
        ) : secretariesQuery.isError && !secretariesQuery.data ? (
          <section className="border-border bg-canvas flex flex-col items-center gap-3 rounded-2xl border p-6 text-center">
            <p role="alert" className="text-ink/75 text-sm">
              Couldn&apos;t load your secretary assignments.
            </p>
            <Button
              type="button"
              variant="outline"
              size="sm"
              disabled={secretariesQuery.isFetching}
              onClick={() => void secretariesQuery.refetch()}
              className="gap-1.5 bg-white"
            >
              <RefreshCw size={14} aria-hidden="true" />
              {secretariesQuery.isFetching ? "Retrying..." : "Retry"}
            </Button>
          </section>
        ) : assignments.length === 0 ? (
          <section className="border-border bg-canvas flex flex-col items-center gap-3 rounded-2xl border p-8 text-center">
            <p className="text-ink text-sm font-semibold">
              No secretaries assigned yet
            </p>
            <p className="text-ink/60 max-w-md text-xs">
              Assign a secretary to help manage appointments and patient
              coordination in your workspace.
            </p>
            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={() => setAssignOpen(true)}
              className="gap-1.5 bg-white"
            >
              <Plus size={14} aria-hidden="true" />
              Assign secretary
            </Button>
          </section>
        ) : (
          <section className="overflow-x-auto">
            <table className="w-full border-collapse text-left text-sm">
              <thead>
                <tr className="border-border text-ink/60 border-b text-xs font-semibold">
                  <th scope="col" className="py-3 pr-4">
                    Secretary
                  </th>
                  <th scope="col" className="px-4 py-3">
                    Assigned on
                  </th>
                  <th scope="col" className="px-4 py-3">
                    Status
                  </th>
                  <th scope="col" className="py-3 pl-4 text-right">
                    Actions
                  </th>
                </tr>
              </thead>
              <tbody className="divide-border divide-y">
                {assignments.map((assignment) => {
                  const fullName = formatSecretaryName(
                    assignment.secretaryFirstname,
                    assignment.secretaryLastname,
                  );
                  const isActive = assignment.status === "ACTIVE";

                  return (
                    <tr
                      key={`${assignment.secretaryId}-${assignment.assignedAt}`}
                    >
                      <td className="py-3.5 pr-4">
                        <span className="flex items-center gap-3">
                          <Avatar
                            firstName={assignment.secretaryFirstname ?? ""}
                            lastName={assignment.secretaryLastname ?? ""}
                            alt={fullName}
                            className="h-9 w-9 text-xs"
                          />
                          <span className="text-ink font-semibold">
                            {fullName}
                          </span>
                        </span>
                      </td>
                      <td className="text-ink/75 px-4 py-3.5 whitespace-nowrap">
                        <time dateTime={assignment.assignedAt}>
                          {formatDashboardDate(assignment.assignedAt)}
                        </time>
                      </td>
                      <td className="px-4 py-3.5">
                        <span
                          className={`inline-flex items-center rounded-full px-3 py-0.5 text-xs font-semibold ${
                            isActive
                              ? "bg-status-active-bg text-status-active-text"
                              : "text-ink/60 bg-gray-100"
                          }`}
                        >
                          {isActive ? "Active" : "Ended"}
                        </span>
                      </td>
                      <td className="py-3.5 pl-4 text-right">
                        {isActive ? (
                          <Button
                            type="button"
                            variant="ghost"
                            size="xs"
                            onClick={() => {
                              setStatusMessage(null);
                              setRemovingAssignment(assignment);
                            }}
                            className="gap-1.5 text-red-600 hover:bg-red-50 hover:text-red-700"
                          >
                            <UserMinus size={14} aria-hidden="true" />
                            Remove
                          </Button>
                        ) : (
                          <span
                            className="text-ink/40 text-sm font-medium"
                            aria-label="No actions available"
                          >
                            -
                          </span>
                        )}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </section>
        )}
      </DashboardCard>

      <AssignSecretaryDialog
        open={assignOpen}
        activeSecretaryIds={activeSecretaryIds}
        onClose={() => setAssignOpen(false)}
        onAssigned={(name) =>
          setStatusMessage(`${name} has been assigned to your workspace.`)
        }
      />

      <RemoveSecretaryDialog
        assignment={removingAssignment}
        onClose={() => setRemovingAssignment(null)}
        onRemoved={(name) =>
          setStatusMessage(`${name} has been removed from your workspace.`)
        }
      />
    </section>
  );
}
