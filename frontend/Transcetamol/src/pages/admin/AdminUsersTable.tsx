import clsx from "clsx";
import { ArrowRight } from "lucide-react";
import { Link } from "react-router";
import DashboardCard from "../../components/cards/DashboardCard";
import AppointmentPagination from "../../components/features/appointments/AppointmentPagination";
import type { User } from "../../types";
import { formatFullName } from "../../utils/formatDisplay";
import AdminAvatar from "./AdminAvatar";
import { Badge } from "./ReviewControls";

export interface AdminUsersTableProps {
  users: User[];
  detailSearch: string;
  isBusy: boolean;
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  onPageChange: (nextPage: number) => void;
}

function formatLocation(user: User) {
  return [user.city, user.country].filter(Boolean).join(", ") || "-";
}

function formatAccountSummary(user: User) {
  const emailLabel = user.emailVerified ? "Verified email" : "Unverified";
  const profileLabel = user.profileCompleted ? "Complete" : "Incomplete";
  return `${emailLabel}, ${profileLabel}`;
}

export default function AdminUsersTable({
  users,
  detailSearch,
  isBusy,
  page,
  size,
  totalElements,
  totalPages,
  onPageChange,
}: AdminUsersTableProps) {
  const suffix = detailSearch ? `?${detailSearch}` : "";

  return (
    <section aria-label="Users list" className="space-y-4">
      <p className="text-sm text-gray-500">
        {totalElements} {totalElements === 1 ? "user" : "users"}
      </p>

      {users.length === 0 ? (
        <DashboardCard>
          <p className="text-sm text-gray-500">No users match these filters.</p>
        </DashboardCard>
      ) : (
        <>
          <DashboardCard
            className={clsx(
              "border-border hidden overflow-x-auto border p-0 lg:block",
              isBusy && "opacity-70",
            )}
          >
            <table className="w-full border-collapse text-left">
              <thead>
                <tr className="border-border bg-canvas/60 text-ink/60 border-b text-xs font-semibold">
                  <th className="rounded-tl-3xl px-6 py-3.5">User</th>
                  <th className="px-4 py-3.5">Contact</th>
                  <th className="px-4 py-3.5">Location</th>
                  <th className="px-4 py-3.5">Account</th>
                  <th className="px-4 py-3.5">Status</th>
                  <th className="rounded-tr-3xl px-6 py-3.5 text-right">
                    Actions
                  </th>
                </tr>
              </thead>
              <tbody className="divide-border divide-y">
                {users.map((item) => {
                  const fullName = formatFullName(
                    item.firstName,
                    item.lastName,
                    "Name unavailable",
                  );

                  return (
                    <tr
                      key={item.id}
                      className="hover:bg-canvas/40 transition-colors"
                    >
                      <td className="px-6 py-4">
                        <span className="flex items-center gap-3">
                          <AdminAvatar
                            userId={item.id}
                            name={formatFullName(
                              item.firstName,
                              item.lastName,
                              "",
                            )}
                          />
                          <span className="font-heading text-ink text-sm font-bold">
                            {fullName}
                          </span>
                        </span>
                      </td>
                      <td className="px-4 py-4 text-sm">
                        <span className="text-ink block">
                          {item.email || "Dependent profile"}
                        </span>
                        {item.phoneNumber && (
                          <span className="block text-xs text-gray-500">
                            {item.phoneNumber}
                          </span>
                        )}
                      </td>
                      <td className="text-ink/80 px-4 py-4 text-sm">
                        {formatLocation(item)}
                      </td>
                      <td className="text-ink/75 px-4 py-4 text-xs">
                        {formatAccountSummary(item)}
                      </td>
                      <td className="px-4 py-4 whitespace-nowrap">
                        <Badge status={item.registrationStatus || "PENDING"} />
                      </td>
                      <td className="px-6 py-4 text-right whitespace-nowrap">
                        <Link
                          to={`/admin/users/${item.id}${suffix}`}
                          className="text-primary inline-flex items-center gap-1 text-sm font-semibold hover:underline"
                        >
                          View details
                          <ArrowRight size={14} aria-hidden="true" />
                        </Link>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </DashboardCard>

          <ul className={clsx("space-y-3 lg:hidden", isBusy && "opacity-70")}>
            {users.map((item) => {
              const fullName = formatFullName(
                item.firstName,
                item.lastName,
                "Name unavailable",
              );

              return (
                <li key={item.id}>
                  <DashboardCard className="border-border space-y-4 border p-4">
                    <header className="flex items-start justify-between gap-3">
                      <span className="flex min-w-0 items-center gap-3">
                        <AdminAvatar
                          userId={item.id}
                          name={formatFullName(
                            item.firstName,
                            item.lastName,
                            "",
                          )}
                        />
                        <span className="min-w-0">
                          <span className="font-heading text-ink block truncate text-sm font-bold">
                            {fullName}
                          </span>
                          <span className="block truncate text-xs text-gray-500">
                            {item.email || "Dependent profile"}
                          </span>
                        </span>
                      </span>
                      <Badge status={item.registrationStatus || "PENDING"} />
                    </header>

                    <dl className="grid grid-cols-2 gap-3 text-xs">
                      <span>
                        <dt className="text-ink/50 font-medium">Location</dt>
                        <dd className="text-ink mt-0.5 font-semibold">
                          {formatLocation(item)}
                        </dd>
                      </span>
                      <span>
                        <dt className="text-ink/50 font-medium">Account</dt>
                        <dd className="text-ink/80 mt-0.5 font-medium">
                          {formatAccountSummary(item)}
                        </dd>
                      </span>
                      {item.phoneNumber && (
                        <span className="col-span-2">
                          <dt className="text-ink/50 font-medium">Phone</dt>
                          <dd className="text-ink/80 mt-0.5 font-medium">
                            {item.phoneNumber}
                          </dd>
                        </span>
                      )}
                    </dl>

                    <footer className="border-border flex justify-end border-t pt-3">
                      <Link
                        to={`/admin/users/${item.id}${suffix}`}
                        className="text-primary inline-flex items-center gap-1 text-sm font-semibold hover:underline"
                      >
                        View details
                        <ArrowRight size={14} aria-hidden="true" />
                      </Link>
                    </footer>
                  </DashboardCard>
                </li>
              );
            })}
          </ul>
        </>
      )}

      <AppointmentPagination
        page={page}
        size={size}
        totalElements={totalElements}
        totalPages={totalPages}
        itemLabel={{ singular: "user", plural: "users" }}
        disabled={isBusy}
        onPageChange={onPageChange}
      />
    </section>
  );
}
