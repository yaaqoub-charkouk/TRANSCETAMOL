import { useQuery } from "@tanstack/react-query";
import DashboardCard from "../../components/cards/DashboardCard";
import { useAuth } from "../../context/AuthContext";
import { secureFetch } from "../../services/api";
import { ROLES, type User } from "../../types";
import {
  formatDate,
  formatFullName,
  formatLabel,
} from "../../utils/formatDisplay";
import AdminAvatar from "./AdminAvatar";
import AdminUserContactForm from "./AdminUserContactForm";
import { Badge, Fields, ReviewState } from "./ReviewControls";

const usersPath = "/user/admin/users";

export default function AdminUserDetail({ id }: { id: string }) {
  const { user: admin, isAuthenticated, role } = useAuth();
  const query = useQuery<User>({
    queryKey: ["admin-users", admin?.id, id],
    queryFn: ({ signal }) => secureFetch(`${usersPath}/${id}`, { signal }),
    enabled: isAuthenticated && role === ROLES.ADMIN && Boolean(admin?.id),
  });

  if (!query.data || query.isError) {
    return (
      <DashboardCard>
        <ReviewState query={query} />
      </DashboardCard>
    );
  }

  const user = query.data;
  const fullName = formatFullName(
    user.firstName,
    user.lastName,
    "Name unavailable",
  );

  return (
    <section className="space-y-6">
      <DashboardCard className="space-y-5">
        <header className="flex flex-wrap items-start justify-between gap-4">
          <span className="flex min-w-0 items-center gap-4">
            <AdminAvatar
              userId={user.id}
              name={formatFullName(user.firstName, user.lastName, "")}
              className="h-12 w-12 text-sm"
            />
            <hgroup className="min-w-0">
              <h2 className="font-heading text-ink text-xl font-bold">
                {fullName}
              </h2>
              <p className="text-sm wrap-break-word text-gray-500">
                {user.email || "Dependent profile (no login email)"}
              </p>
            </hgroup>
          </span>
          <ul
            aria-label="Account status"
            className="flex flex-wrap items-center gap-2"
          >
            <li>
              <Badge status={user.registrationStatus || "PENDING"} />
            </li>
            <li
              className={`rounded-full px-3 py-1 text-xs font-semibold ${
                user.emailVerified
                  ? "bg-status-active-bg text-status-active-text"
                  : "bg-canvas text-ink/70"
              }`}
            >
              {user.emailVerified ? "Email verified" : "Email unverified"}
            </li>
            <li
              className={`rounded-full px-3 py-1 text-xs font-semibold ${
                user.profileCompleted
                  ? "bg-status-active-bg text-status-active-text"
                  : "bg-canvas text-ink/70"
              }`}
            >
              {user.profileCompleted
                ? "Profile completed"
                : "Profile incomplete"}
            </li>
          </ul>
        </header>
        <Fields
          fields={{
            Gender: user.gender && formatLabel(user.gender),
            "Date of birth":
              user.dateOfBirth && formatDate(String(user.dateOfBirth)),
            "Phone verified": user.phoneVerified ? "Yes" : "No",
            Created: user.createdAt && formatDate(user.createdAt),
            Updated: user.updatedAt && formatDate(user.updatedAt),
          }}
        />
      </DashboardCard>
      <DashboardCard>
        <AdminUserContactForm
          key={`${user.id}-${user.updatedAt ?? ""}`}
          user={user}
        />
      </DashboardCard>
    </section>
  );
}
