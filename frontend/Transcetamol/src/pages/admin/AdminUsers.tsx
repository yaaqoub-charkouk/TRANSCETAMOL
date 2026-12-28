import { useState } from "react";
import { Link, useParams, useSearchParams } from "react-router";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { toast } from "react-toastify";
import DashboardCard from "../../components/cards/DashboardCard";
import Input from "../../components/ui/Input";
import Select from "../../components/ui/Select";
import Button from "../../components/ui/Button";
import AdminAvatar from "./AdminAvatar";
import { secureFetch } from "../../services/api";
import { useAuth } from "../../context/AuthContext";
import type { User } from "../../types";
import { Fields, ReviewPanel, ReviewState, Badge } from "./ReviewControls";
import { formatDate } from "../../utils/formatDisplay";

const path = "/user/admin/users";
const roles = ["PATIENT", "DOCTOR", "SECRETARY", "RESPONSIBLE", "ADMIN"];
const contactFields = {
  phoneNumber: "Phone number",
  addressLine: "Address",
  city: "City",
  postalCode: "Postal code",
  country: "Country",
  timezone: "Timezone",
};
const limits = {
  phoneNumber: 30,
  addressLine: 255,
  city: 100,
  postalCode: 30,
  country: 100,
  timezone: 50,
};

function ContactForm({ user }: { user: User }) {
  const [values, setValues] = useState({
    phoneNumber: user.phoneNumber || "",
    addressLine: user.addressLine || "",
    city: user.city || "",
    postalCode: user.postalCode || "",
    country: user.country || "",
    timezone: user.timezone || "",
  });
  const client = useQueryClient();
  const mutation = useMutation({
    mutationFn: () =>
      secureFetch(`${path}/${user.id}/contact`, {
        method: "PATCH",
        body: JSON.stringify(values),
      }),
    onSuccess: () => {
      toast.success("Contact details updated");
      void client.invalidateQueries({ queryKey: ["admin-users"] });
    },
  });
  return (
    <form
      onSubmit={(event) => {
        event.preventDefault();
        if (!mutation.isPending) mutation.mutate();
      }}
      className="space-y-5"
    >
      <h3 className="text-lg">Contact details</h3>
      <div className="grid gap-5 sm:grid-cols-2">
        {(Object.keys(contactFields) as (keyof typeof contactFields)[]).map(
          (key) => (
            <Input
              key={key}
              label={contactFields[key]}
              value={values[key]}
              maxLength={limits[key]}
              isProfileSettingForm
              onChange={(event) =>
                setValues({ ...values, [key]: event.target.value })
              }
            />
          ),
        )}
      </div>
      {mutation.isError && (
        <p role="alert" className="text-status-severe-text text-sm">
          Couldn’t save the contact details. Please try again.
        </p>
      )}
      <Button size="sm" disabled={mutation.isPending}>
        {mutation.isPending ? "Saving..." : "Save contact details"}
      </Button>
    </form>
  );
}

function UserDetail({ id }: { id: string }) {
  const { user: admin, isMockAuth } = useAuth();
  const query = useQuery<User>({
    queryKey: ["admin-users", admin?.id, id],
    queryFn: ({ signal }) => secureFetch(`${path}/${id}`, { signal }),
    enabled: !isMockAuth,
  });
  if (!query.data || query.isError)
    return (
      <DashboardCard>
        <ReviewState query={query} />
      </DashboardCard>
    );
  const user = query.data;
  return (
    <div className="space-y-6">
      <DashboardCard className="space-y-5">
        <div className="flex items-center gap-4">
          <AdminAvatar
            userId={user.id}
            name={[user.firstName, user.lastName].filter(Boolean).join(" ")}
            className="h-12 w-12 text-sm"
          />
          <div>
            <h3 className="text-xl">
              {user.firstName} {user.lastName}
            </h3>
            <p className="text-sm text-gray-500">
              {user.email || "Dependent profile · no login email"}
            </p>
          </div>
        </div>
        <Fields
          fields={{
            "Profile status": user.registrationStatus,
            Gender: user.gender,
            "Date of birth":
              user.dateOfBirth && formatDate(String(user.dateOfBirth)),
            "Email verified": user.emailVerified ? "Yes" : "No",
            "Phone verified": user.phoneVerified ? "Yes" : "No",
            "Profile completed": user.profileCompleted ? "Yes" : "No",
            Created: user.createdAt && formatDate(user.createdAt),
            Updated: user.updatedAt && formatDate(user.updatedAt),
          }}
        />
      </DashboardCard>
      <DashboardCard>
        <ContactForm key={user.id} user={user} />
      </DashboardCard>
      <DashboardCard className="space-y-3">
        <h3 className="text-lg">Account access</h3>
        <p className="text-sm text-gray-500">
          Login controls are waiting for the Registration Service Admin API.
        </p>
        <div className="flex flex-wrap gap-2">
          <Button size="sm" variant="outline" disabled>
            Disable login
          </Button>
          <Button size="sm" variant="outline" disabled>
            Restore login
          </Button>
        </div>
      </DashboardCard>
    </div>
  );
}

export default function AdminUsers() {
  const { id } = useParams();
  const { user, isMockAuth } = useAuth();
  const [params, setParams] = useSearchParams();
  const page = Math.max(0, Number(params.get("page")) || 0);
  const query = useQuery<{
    content: User[];
    totalPages: number;
    totalElements: number;
  }>({
    queryKey: ["admin-users", user?.id, params.toString()],
    queryFn: ({ signal }) => secureFetch(`${path}?${params}`, { signal }),
    enabled: !isMockAuth && !id,
  });
  function change(key: string, value: string) {
    const next = new URLSearchParams(params);
    next.delete("page");
    if (value) next.set(key, value);
    else next.delete(key);
    setParams(next);
  }
  function move(nextPage: number) {
    const next = new URLSearchParams(params);
    next.set("page", String(nextPage));
    setParams(next);
  }
  return (
    <ReviewPanel title="Users" back={id ? `/admin/users?${params}` : undefined}>
      {isMockAuth ? (
        <DashboardCard>
          Sign in with a real Admin account to manage platform users.
        </DashboardCard>
      ) : id ? (
        <UserDetail id={id} />
      ) : (
        <>
          <DashboardCard className="space-y-5">
            <div className="flex flex-wrap items-center justify-between gap-3">
              <h3>Find a user</h3>
              <Button
                size="sm"
                variant="outline"
                disabled
                title="Waiting for the Registration Service Admin API"
              >
                Create user
              </Button>
            </div>
            <form
              className="flex flex-wrap gap-3"
              onSubmit={(event) => {
                event.preventDefault();
                change(
                  "q",
                  String(
                    new FormData(event.currentTarget).get("q") || "",
                  ).trim(),
                );
              }}
            >
              <div className="min-w-48 flex-1">
                <Input
                  key={params.get("q") || ""}
                  label="Name, email or phone"
                  name="q"
                  defaultValue={params.get("q") || ""}
                  isProfileSettingForm
                />
              </div>
              <Button size="sm">Search</Button>
            </form>
            <div className="grid gap-5 sm:grid-cols-2 xl:grid-cols-4">
              <Select
                label="Role"
                value={params.get("role") || ""}
                isProfileSettingForm
                onChange={(e) => change("role", e.target.value)}
              >
                <option value="">All roles</option>
                {roles.map((role) => (
                  <option key={role}>{role}</option>
                ))}
              </Select>
              <Select
                label="Profile status"
                value={params.get("status") || ""}
                isProfileSettingForm
                onChange={(e) => change("status", e.target.value)}
              >
                <option value="">All statuses</option>
                {["PENDING", "ACTIVE", "SUSPENDED"].map((status) => (
                  <option key={status}>{status}</option>
                ))}
              </Select>
              <Select
                label="Gender"
                value={params.get("gender") || ""}
                isProfileSettingForm
                onChange={(e) => change("gender", e.target.value)}
              >
                <option value="">All genders</option>
                <option value="FEMALE">Female</option>
                <option value="MALE">Male</option>
              </Select>
              <Select
                label="Email verified"
                value={params.get("emailVerified") || ""}
                isProfileSettingForm
                onChange={(e) => change("emailVerified", e.target.value)}
              >
                <option value="">Any</option>
                <option value="true">Yes</option>
                <option value="false">No</option>
              </Select>
              <Select
                label="Profile completed"
                value={params.get("profileCompleted") || ""}
                isProfileSettingForm
                onChange={(e) => change("profileCompleted", e.target.value)}
              >
                <option value="">Any</option>
                <option value="true">Yes</option>
                <option value="false">No</option>
              </Select>
              {["city", "country"].map((key) => (
                <form
                  key={key}
                  onSubmit={(event) => {
                    event.preventDefault();
                    change(
                      key,
                      String(
                        new FormData(event.currentTarget).get(key) || "",
                      ).trim(),
                    );
                  }}
                  className="flex gap-2"
                >
                  <Input
                    label={key === "city" ? "City" : "Country"}
                    key={params.get(key) || ""}
                    name={key}
                    defaultValue={params.get(key) || ""}
                    isProfileSettingForm
                  />
                  <Button size="sm" variant="outline">
                    Apply
                  </Button>
                </form>
              ))}
              <Button size="sm" variant="ghost" onClick={() => setParams({})}>
                Clear filters
              </Button>
            </div>
          </DashboardCard>
          <DashboardCard className="space-y-4">
            {!query.data || query.isError ? (
              <ReviewState query={query} />
            ) : (
              <>
                <p className="text-sm text-gray-500">
                  {query.data.totalElements} users
                </p>
                {query.data.content.length === 0 && (
                  <p>No users match these filters.</p>
                )}
                <ul className="divide-y divide-stone-200">
                  {query.data.content.map((item) => (
                    <li key={item.id}>
                      <Link
                        to={`/admin/users/${item.id}?${params}`}
                        className="hover:bg-canvas flex flex-wrap items-center justify-between gap-3 rounded-xl py-4"
                      >
                        <AdminAvatar
                          userId={item.id}
                          name={[item.firstName, item.lastName]
                            .filter(Boolean)
                            .join(" ")}
                        />
                        <div className="min-w-0 flex-1">
                          <p className="font-semibold">
                            {[item.firstName, item.lastName]
                              .filter(Boolean)
                              .join(" ") || "Name unavailable"}
                          </p>
                          <p className="text-sm text-gray-500">
                            {item.email || "Dependent profile"}
                            {item.city && ` · ${item.city}`}
                          </p>
                        </div>
                        <div className="flex items-center gap-3">
                          <Badge
                            status={item.registrationStatus || "PENDING"}
                          />
                          <span className="text-primary text-sm">
                            View details →
                          </span>
                        </div>
                      </Link>
                    </li>
                  ))}
                </ul>
                <nav
                  className="flex items-center justify-between gap-3"
                  aria-label="User pages"
                >
                  <Button
                    size="sm"
                    variant="outline"
                    disabled={!page || query.isFetching}
                    onClick={() => move(page - 1)}
                  >
                    Previous
                  </Button>
                  <span className="text-sm">
                    Page {page + 1} of {Math.max(1, query.data.totalPages)}
                  </span>
                  <Button
                    size="sm"
                    variant="outline"
                    disabled={
                      page + 1 >= query.data.totalPages || query.isFetching
                    }
                    onClick={() => move(page + 1)}
                  >
                    Next
                  </Button>
                </nav>
              </>
            )}
          </DashboardCard>
        </>
      )}
    </ReviewPanel>
  );
}
