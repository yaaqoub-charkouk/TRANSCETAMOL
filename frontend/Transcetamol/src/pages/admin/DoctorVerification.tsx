import { useParams, useSearchParams } from "react-router";
import AppointmentPagination from "../../components/features/appointments/AppointmentPagination";
import Button from "../../components/ui/Button";
import Select from "../../components/ui/Select";
import { formatDate, formatLabel } from "../../utils/formatDisplay";
import {
  ReviewLink,
  ReviewList,
  ReviewPanel,
  ReviewState,
} from "./ReviewControls";
import { doctorName, useReview, verificationPath } from "./adminReviewApi";
import ApplicationReview from "./ApplicationReview";
import DoctorAccess from "./DoctorAccess";
import type { ApplicationPage } from "./ReviewTypes";

const route = "/admin/verification";
const statuses = [
  "SUBMITTED",
  "UNDER_REVIEW",
  "CHANGES_REQUESTED",
  "APPROVED",
  "REJECTED",
  "WITHDRAWN",
  "DRAFT",
];
const sorting = {
  oldest: "Oldest first",
  newest: "Newest first",
  revision: "Highest revision first",
};

export default function DoctorVerification() {
  const { id, doctorId } = useParams();
  const [params, setParams] = useSearchParams();
  const status = params.get("status") ?? "SUBMITTED";
  const category = params.get("category") || "";
  const order = params.get("order") || "oldest";
  const page = Math.max(0, Number(params.get("page")) || 0);
  const filters = new URLSearchParams({
    page: String(page),
    size: "10",
    sort: order === "revision" ? "revisionNumber" : "submittedAt",
    dir: order === "oldest" ? "asc" : "desc",
  });
  if (status) filters.set("status", status);
  if (category) filters.set("category", category);
  const query = useReview<ApplicationPage>(
    `${verificationPath}/applications?${filters}`,
    !doctorId,
  );

  function change(key: string, value: string) {
    const next = new URLSearchParams(params);
    if (key !== "page") next.delete("page");
    next.set(key, value);
    setParams(next);
  }

  const search = params.size ? `?${params}` : "";
  const back = `${route}${search}`;
  const data = query.data;
  const hasCustomFilters =
    status !== "SUBMITTED" || Boolean(category) || order !== "oldest";

  return (
    <ReviewPanel
      title="Doctor verification"
      back={id || doctorId ? back : undefined}
    >
      {doctorId ? (
        <DoctorAccess key={doctorId} doctorId={doctorId} />
      ) : (
        <ReviewList
          detail={id && <ApplicationReview key={id} id={id} />}
          filters={
            <>
              {hasCustomFilters && (
                <header className="flex justify-end">
                  <Button
                    type="button"
                    size="xs"
                    variant="ghost"
                    onClick={() => setParams({})}
                  >
                    Clear filters
                  </Button>
                </header>
              )}
              <Select
                label="Status"
                isProfileSettingForm
                value={status}
                onChange={(e) => change("status", e.target.value)}
              >
                <option value="">All statuses</option>
                {statuses.map((value) => (
                  <option key={value} value={value}>
                    {value === "SUBMITTED"
                      ? "Waiting for review"
                      : formatLabel(value)}
                  </option>
                ))}
              </Select>
              <section className="grid gap-4 sm:grid-cols-2 xl:grid-cols-1 2xl:grid-cols-2">
                <Select
                  label="Category"
                  isProfileSettingForm
                  value={category}
                  onChange={(e) => change("category", e.target.value)}
                >
                  <option value="">All categories</option>
                  <option value="GENERAL_PRACTITIONER">
                    General practitioner
                  </option>
                  <option value="SPECIALIST">Specialist</option>
                </Select>
                <Select
                  label="Sort by"
                  isProfileSettingForm
                  value={order}
                  onChange={(e) => change("order", e.target.value)}
                >
                  {Object.entries(sorting).map(([key, label]) => (
                    <option key={key} value={key}>
                      {label}
                    </option>
                  ))}
                </Select>
              </section>
            </>
          }
        >
          {!data || query.isError ? (
            <ReviewState query={query} />
          ) : (
            <>
              <p className="pb-2 text-sm text-gray-500">
                {data.totalElements}{" "}
                {data.totalElements === 1 ? "application" : "applications"}
              </p>
              {data.content.length === 0 && (
                <p className="text-sm text-gray-500">
                  No applications match these filters.
                </p>
              )}
              {data.content.map((item) => (
                <ReviewLink
                  key={item.applicationId}
                  selected={item.applicationId === id}
                  userId={item.doctorUserId}
                  title={doctorName(item)}
                  status={item.status}
                  to={`${route}/${item.applicationId}${search}`}
                  subtitle={[
                    item.specialtyName ||
                      formatLabel(item.professionalCategory),
                    `Revision ${item.revision}`,
                    item.submittedAt && formatDate(item.submittedAt),
                  ]
                    .filter(Boolean)
                    .join(", ")}
                />
              ))}
              <AppointmentPagination
                page={data.page ?? page}
                size={data.size ?? 10}
                totalElements={data.totalElements}
                totalPages={data.totalPages}
                itemLabel={{
                  singular: "application",
                  plural: "applications",
                }}
                disabled={query.isFetching}
                onPageChange={(nextPage) => change("page", String(nextPage))}
              />
            </>
          )}
        </ReviewList>
      )}
    </ReviewPanel>
  );
}
