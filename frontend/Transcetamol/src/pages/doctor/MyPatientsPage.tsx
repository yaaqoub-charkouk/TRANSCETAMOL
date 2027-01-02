import clsx from "clsx";
import {
  Activity,
  AlertCircle,
  Bot,
  CheckCircle2,
  FolderOpen,
  MessageSquare,
  Stethoscope,
  Users,
} from "lucide-react";
import { useState } from "react";
import { useNavigate, useSearchParams } from "react-router";
import DashboardCard from "../../components/cards/DashboardCard";
import DoctorFriendRequestsTab from "../../components/features/doctor/DoctorFriendRequestsTab";
import DoctorFriendsTab from "../../components/features/doctor/DoctorFriendsTab";
import Avatar from "../../components/ui/Avatar";
import Button from "../../components/ui/Button";
import Pending from "../../components/ui/Pending";
import { SearchBar } from "../../components/ui/SearchBar";
import { useDebouncedValue } from "../../hooks/useDebouncedValue";
import {
  useDoctorFriends,
  useDoctorPatients,
} from "../../hooks/useDoctorPatients";
import { useOpenConversation } from "../../hooks/useOpenConversation";
import { useProfilePicture } from "../../hooks/useProfilePicture";
import type { DoctorPatientResponse } from "../../types/medical";
import {
  formatDashboardDate,
  formatFullName,
  formatLabel,
} from "../../utils/formatDisplay";

type PageTab = "patients" | "friends" | "requests";
type StatusFilter = "ALL" | DoctorPatientResponse["status"];

const PAGE_SIZE = 10;

const statusOptions: { value: StatusFilter; label: string }[] = [
  { value: "ALL", label: "All" },
  { value: "ACTIVE", label: "Active" },
  { value: "REFERRED", label: "Referred" },
  { value: "ENDED", label: "Past Patients" },
];

const statusStyles: Record<
  DoctorPatientResponse["status"],
  { label: string; pillClass: string; dotClass: string }
> = {
  ACTIVE: {
    label: "Active",
    pillClass: "bg-status-active-bg text-status-active-text",
    dotClass: "bg-primary",
  },
  REFERRED: {
    label: "Referred",
    pillClass: "bg-status-pending-bg text-status-pending-text",
    dotClass: "bg-amber-500",
  },
  ENDED: {
    label: "Past",
    pillClass: "bg-stone-100 text-ink/55",
    dotClass: "bg-ink/35",
  },
};

function formatPatientMeta(patient: DoctorPatientResponse): string | null {
  const parts: string[] = [];
  if (patient.patientGender) {
    parts.push(formatLabel(patient.patientGender));
  }
  if (patient.patientAge !== null && patient.patientAge !== undefined) {
    parts.push(`${patient.patientAge} yrs`);
  }
  return parts.length > 0 ? parts.join(", ") : null;
}

function PatientAvatar({
  patient,
  alt,
  className,
}: {
  patient: DoctorPatientResponse;
  alt: string;
  className: string;
}) {
  const { data: pictureSrc } = useProfilePicture(
    patient.patientProfilePictureId,
  );
  return (
    <Avatar
      src={pictureSrc}
      firstName={patient.patientFirstName ?? ""}
      lastName={patient.patientLastName ?? ""}
      alt={alt}
      className={className}
    />
  );
}

function StatusPill({ status }: { status: DoctorPatientResponse["status"] }) {
  const style = statusStyles[status];
  return (
    <span
      className={clsx(
        "inline-flex items-center gap-1.5 rounded-full px-2.5 py-0.5 text-xs font-semibold",
        style.pillClass,
      )}
    >
      <span
        aria-hidden="true"
        className={clsx("h-1.5 w-1.5 rounded-full", style.dotClass)}
      />
      {style.label}
    </span>
  );
}

export default function MyPatientsPage() {
  const navigate = useNavigate();
  const [searchParams, setSearchParams] = useSearchParams();
  const tabParam = searchParams.get("tab");
  const activeTab: PageTab =
    tabParam === "friends" || tabParam === "requests" ? tabParam : "patients";
  const urlSearch = searchParams.get("search") ?? "";

  const [prevUrlSearch, setPrevUrlSearch] = useState(urlSearch);
  const [searchQuery, setSearchQuery] = useState(urlSearch);
  const [statusFilter, setStatusFilter] = useState<StatusFilter>("ACTIVE");
  const [primaryOnly, setPrimaryOnly] = useState(false);
  const [page, setPage] = useState(0);

  if (urlSearch !== prevUrlSearch) {
    setPrevUrlSearch(urlSearch);
    setSearchQuery(urlSearch);
    setPage(0);
  }

  const debouncedSearch = useDebouncedValue(searchQuery.trim(), 300);

  const patientsQuery = useDoctorPatients({
    search: debouncedSearch,
    status: statusFilter === "ALL" ? undefined : statusFilter,
    primaryDoctor: primaryOnly || undefined,
    page,
    size: PAGE_SIZE,
  });
  const totalCountQuery = useDoctorPatients({ page: 0, size: 1 });
  const activeCountQuery = useDoctorPatients({
    status: "ACTIVE",
    page: 0,
    size: 1,
  });
  const primaryCountQuery = useDoctorPatients({
    status: "ACTIVE",
    primaryDoctor: true,
    page: 0,
    size: 1,
  });

  const acceptedFriendsQuery = useDoctorFriends("ACCEPTED");
  const pendingRequestsQuery = useDoctorFriends("PENDING");
  const openConversation = useOpenConversation();

  const patients = patientsQuery.data?.content ?? [];
  const currentPage = patientsQuery.data?.number ?? page;
  const totalPages = patientsQuery.data?.totalPages ?? 0;

  const totalCount = totalCountQuery.data?.totalElements;
  const activeCount = activeCountQuery.data?.totalElements;
  const primaryCount = primaryCountQuery.data?.totalElements;

  const acceptedFriendIds = new Set(
    (acceptedFriendsQuery.data ?? []).map((friend) => friend.userId),
  );
  const pendingRequestsCount = pendingRequestsQuery.data?.length ?? 0;

  const hasActiveFilters =
    searchQuery.trim().length > 0 || statusFilter !== "ALL" || primaryOnly;

  const setActiveTab = (tab: PageTab) => {
    setSearchParams({ tab });
  };

  const handleClearFilters = () => {
    setSearchQuery("");
    setStatusFilter("ALL");
    setPrimaryOnly(false);
    setPage(0);
    if (searchParams.has("search")) {
      setSearchParams(activeTab === "patients" ? {} : { tab: activeTab });
    }
  };

  const handleOpenChat = (patientId: string) => {
    openConversation.mutate(patientId, {
      onSuccess: (conversation) => {
        navigate("/doctor/chat", {
          state: { conversationId: conversation.id },
        });
      },
    });
  };

  const handleAskAi = (patientId: string) => {
    navigate("/doctor/ai", { state: { patientId } });
  };

  const kpiCards = [
    { label: "Total patients", value: totalCount, icon: Users },
    { label: "Active", value: activeCount, icon: Activity },
    { label: "Primary doctor for", value: primaryCount, icon: Stethoscope },
  ];

  return (
    <section className="space-y-6">
      <header className="flex flex-wrap items-center justify-between gap-4">
        <div className="flex items-center gap-3">
          <div className="bg-primary/10 text-primary flex h-11 w-11 shrink-0 items-center justify-center rounded-2xl">
            <Users size={22} aria-hidden="true" />
          </div>
          <div>
            <h1 className="font-heading text-ink text-2xl font-extrabold tracking-tight">
              My Patients
            </h1>
            <p className="text-ink/60 text-sm">
              Manage the patients under your care and your patient connections.
            </p>
          </div>
        </div>
      </header>

      <div
        role="tablist"
        aria-label="My Patients sections"
        className="border-border flex items-center gap-6 overflow-x-auto border-b"
      >
        <button
          id="doctor-patients-tab-patients"
          type="button"
          role="tab"
          aria-selected={activeTab === "patients"}
          aria-controls="doctor-patients-panel-patients"
          onClick={() => setActiveTab("patients")}
          className={clsx(
            "-mb-px inline-flex shrink-0 cursor-pointer items-center gap-2 border-b-2 pb-3 text-sm font-semibold transition-colors",
            activeTab === "patients"
              ? "border-primary text-primary"
              : "text-ink/60 hover:text-ink border-transparent",
          )}
        >
          <span>Patients</span>
          {totalCount !== undefined && (
            <span className="bg-canvas text-ink/70 rounded-full px-2 py-0.5 text-xs font-semibold">
              {totalCount}
            </span>
          )}
        </button>

        <button
          id="doctor-patients-tab-friends"
          type="button"
          role="tab"
          aria-selected={activeTab === "friends"}
          aria-controls="doctor-patients-panel-friends"
          onClick={() => setActiveTab("friends")}
          className={clsx(
            "-mb-px inline-flex shrink-0 cursor-pointer items-center gap-2 border-b-2 pb-3 text-sm font-semibold transition-colors",
            activeTab === "friends"
              ? "border-primary text-primary"
              : "text-ink/60 hover:text-ink border-transparent",
          )}
        >
          <span>Friends</span>
          {acceptedFriendsQuery.isSuccess && (
            <span className="bg-canvas text-ink/70 rounded-full px-2 py-0.5 text-xs font-semibold">
              {acceptedFriendsQuery.data.length}
            </span>
          )}
        </button>

        <button
          id="doctor-patients-tab-requests"
          type="button"
          role="tab"
          aria-selected={activeTab === "requests"}
          aria-controls="doctor-patients-panel-requests"
          onClick={() => setActiveTab("requests")}
          className={clsx(
            "-mb-px inline-flex shrink-0 cursor-pointer items-center gap-2 border-b-2 pb-3 text-sm font-semibold transition-colors",
            activeTab === "requests"
              ? "border-primary text-primary"
              : "text-ink/60 hover:text-ink border-transparent",
          )}
        >
          <span>Friend Requests</span>
          {pendingRequestsCount > 0 && (
            <span className="bg-primary/10 text-primary rounded-full px-2 py-0.5 text-xs font-semibold">
              {pendingRequestsCount}
            </span>
          )}
        </button>
      </div>

      {openConversation.isError && (
        <div
          role="alert"
          className="bg-status-severe-bg text-status-severe-text flex items-center gap-2 rounded-2xl px-4 py-3 text-xs font-medium"
        >
          <AlertCircle size={15} aria-hidden="true" className="shrink-0" />
          <span>Couldn&apos;t open the conversation. Please try again.</span>
        </div>
      )}

      {activeTab === "patients" && (
        <div
          id="doctor-patients-panel-patients"
          role="tabpanel"
          aria-labelledby="doctor-patients-tab-patients"
          className="space-y-6"
        >
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
            {kpiCards.map(({ label, value, icon: Icon }) => (
              <DashboardCard
                key={label}
                className="border-border flex items-center gap-4 border p-5"
              >
                <div className="bg-primary/10 text-primary flex h-11 w-11 shrink-0 items-center justify-center rounded-2xl">
                  <Icon size={20} aria-hidden="true" />
                </div>
                <div>
                  <p className="text-ink/55 text-xs font-medium">{label}</p>
                  <p className="font-heading text-ink text-2xl font-extrabold">
                    {value !== undefined ? value : "-"}
                  </p>
                </div>
              </DashboardCard>
            ))}
          </div>

          <DashboardCard className="border-border flex flex-col gap-3 border p-4 lg:flex-row lg:items-center lg:justify-between">
            <div className="w-full lg:max-w-sm">
              <SearchBar
                value={searchQuery}
                onChange={(e) => {
                  setSearchQuery(e.target.value);
                  setPage(0);
                }}
                placeholder="Search patients by name..."
              />
            </div>

            <div className="flex flex-wrap items-center gap-2.5">
              <div
                role="group"
                aria-label="Filter by status"
                className="border-border bg-canvas inline-flex flex-wrap rounded-full border p-1"
              >
                {statusOptions.map((option) => (
                  <button
                    key={option.value}
                    type="button"
                    aria-pressed={statusFilter === option.value}
                    onClick={() => {
                      setStatusFilter(option.value);
                      setPage(0);
                    }}
                    className={clsx(
                      "cursor-pointer rounded-full px-3.5 py-1.5 text-xs font-semibold transition-colors",
                      statusFilter === option.value
                        ? "text-primary bg-white shadow-xs"
                        : "text-ink/60 hover:text-ink",
                    )}
                  >
                    {option.label}
                  </button>
                ))}
              </div>

              <button
                type="button"
                aria-pressed={primaryOnly}
                onClick={() => {
                  setPrimaryOnly((prev) => !prev);
                  setPage(0);
                }}
                className={clsx(
                  "inline-flex cursor-pointer items-center gap-1.5 rounded-full border px-3.5 py-2 text-xs font-semibold transition-colors",
                  primaryOnly
                    ? "border-primary bg-primary/10 text-primary"
                    : "border-border text-ink/70 hover:border-primary/40 hover:text-ink bg-white",
                )}
              >
                <CheckCircle2 size={14} aria-hidden="true" />
                Primary only
              </button>
            </div>
          </DashboardCard>

          {patientsQuery.isPending ? (
            <DashboardCard className="border-border border">
              <Pending rows={4} label="Loading your patients" className="p-0" />
            </DashboardCard>
          ) : patientsQuery.isError ? (
            <DashboardCard className="border-border flex flex-col items-center justify-center gap-3 border py-12 text-center">
              <div className="bg-status-severe-bg text-status-severe-text flex h-11 w-11 items-center justify-center rounded-2xl">
                <AlertCircle size={20} aria-hidden="true" />
              </div>
              <p
                role="alert"
                className="font-heading text-ink text-sm font-bold"
              >
                Couldn&apos;t load your patients.
              </p>
              <Button
                type="button"
                size="sm"
                disabled={patientsQuery.isFetching}
                onClick={() => void patientsQuery.refetch()}
              >
                {patientsQuery.isFetching ? "Loading..." : "Retry"}
              </Button>
            </DashboardCard>
          ) : patients.length === 0 ? (
            totalCount === 0 && !hasActiveFilters ? (
              <DashboardCard className="border-border flex flex-col items-center justify-center gap-3 border py-14 text-center">
                <div className="bg-primary/10 text-primary flex h-12 w-12 items-center justify-center rounded-2xl">
                  <Users size={22} aria-hidden="true" />
                </div>
                <h2 className="font-heading text-ink text-base font-bold">
                  No patients yet
                </h2>
                <p className="text-ink/60 max-w-sm text-sm">
                  Patients under your care will appear here once they are linked
                  to your practice.
                </p>
              </DashboardCard>
            ) : (
              <DashboardCard className="border-border flex flex-col items-center justify-center gap-3 border py-12 text-center">
                <p className="font-heading text-ink text-sm font-bold">
                  No patients match your filters
                </p>
                <p className="text-ink/60 text-xs">
                  Try adjusting your search query or status filters.
                </p>
                {hasActiveFilters && (
                  <Button
                    type="button"
                    variant="outline"
                    size="sm"
                    onClick={handleClearFilters}
                  >
                    Clear filters
                  </Button>
                )}
              </DashboardCard>
            )
          ) : (
            <div className="space-y-4">
              <DashboardCard
                className={clsx(
                  "border-border hidden overflow-visible border p-0 transition-opacity lg:block",
                  patientsQuery.isPlaceholderData && "opacity-60",
                )}
              >
                <table className="w-full border-collapse text-left">
                  <thead>
                    <tr className="border-border bg-canvas/60 text-ink/60 border-b text-xs font-semibold">
                      <th className="rounded-tl-3xl px-6 py-3.5">Patient</th>
                      <th className="px-4 py-3.5">Relationship</th>
                      <th className="px-4 py-3.5">Status</th>
                      <th className="px-4 py-3.5">Assigned since</th>
                      <th className="rounded-tr-3xl px-6 py-3.5 text-right">
                        Actions
                      </th>
                    </tr>
                  </thead>
                  <tbody className="divide-border divide-y">
                    {patients.map((patient) => {
                      const name = formatFullName(
                        patient.patientFirstName,
                        patient.patientLastName,
                        "Unnamed patient",
                      );
                      const meta = formatPatientMeta(patient);
                      const isActive = patient.status === "ACTIVE";
                      const canChat =
                        isActive || acceptedFriendIds.has(patient.patientId);
                      const isChatPending =
                        openConversation.isPending &&
                        openConversation.variables === patient.patientId;

                      return (
                        <tr
                          key={patient.patientId}
                          className={clsx(
                            "transition-colors",
                            isActive ? "hover:bg-canvas/40" : "opacity-75",
                          )}
                        >
                          <td className="px-6 py-4">
                            <div className="flex items-center gap-3">
                              <PatientAvatar
                                patient={patient}
                                alt={name}
                                className="h-9 w-9 text-xs"
                              />
                              <div className="min-w-0">
                                <p className="font-heading text-ink truncate text-sm font-bold">
                                  {name}
                                </p>
                                {meta && (
                                  <p className="text-ink/55 text-xs">{meta}</p>
                                )}
                              </div>
                            </div>
                          </td>

                          <td className="px-4 py-4">
                            {patient.primaryDoctor ? (
                              <span className="bg-primary/10 text-primary rounded-full px-2.5 py-0.5 text-xs font-semibold">
                                Primary doctor
                              </span>
                            ) : (
                              <span className="text-ink/40 text-sm">-</span>
                            )}
                          </td>

                          <td className="px-4 py-4">
                            <StatusPill status={patient.status} />
                          </td>

                          <td className="text-ink/70 px-4 py-4 text-sm">
                            {formatDashboardDate(patient.assignedAt)}
                          </td>

                          <td className="px-6 py-4">
                            <div className="flex items-center justify-end gap-2">
                              <Button
                                type="button"
                                variant="outline"
                                size="sm"
                                disabled={!isActive}
                                onClick={() =>
                                  navigate(
                                    `/doctor/patients/${patient.patientId}/folder`,
                                  )
                                }
                                className="gap-1.5"
                              >
                                <FolderOpen size={14} aria-hidden="true" />
                                Folder
                              </Button>

                              <Button
                                type="button"
                                variant="outline"
                                size="sm"
                                disabled={!isActive}
                                onClick={() =>
                                  navigate(
                                    `/doctor/patients/${patient.patientId}/folder?tab=consultations`,
                                  )
                                }
                                className="gap-1.5"
                              >
                                <Stethoscope size={14} aria-hidden="true" />
                                Consultations
                              </Button>

                              <Button
                                type="button"
                                variant="outline"
                                size="sm"
                                disabled={!canChat || isChatPending}
                                onClick={() =>
                                  handleOpenChat(patient.patientId)
                                }
                                className="gap-1.5"
                              >
                                <MessageSquare size={14} aria-hidden="true" />
                                {isChatPending ? "Opening..." : "Chat"}
                              </Button>

                              {isActive && (
                                <Button
                                  type="button"
                                  variant="primary"
                                  size="sm"
                                  onClick={() => handleAskAi(patient.patientId)}
                                  className="gap-1.5"
                                >
                                  <Bot size={14} aria-hidden="true" />
                                  Ask AI
                                </Button>
                              )}
                            </div>
                          </td>
                        </tr>
                      );
                    })}
                  </tbody>
                </table>
              </DashboardCard>

              <div
                className={clsx(
                  "space-y-3 transition-opacity lg:hidden",
                  patientsQuery.isPlaceholderData && "opacity-60",
                )}
              >
                {patients.map((patient) => {
                  const name = formatFullName(
                    patient.patientFirstName,
                    patient.patientLastName,
                    "Unnamed patient",
                  );
                  const meta = formatPatientMeta(patient);
                  const isActive = patient.status === "ACTIVE";
                  const canChat =
                    isActive || acceptedFriendIds.has(patient.patientId);
                  const isChatPending =
                    openConversation.isPending &&
                    openConversation.variables === patient.patientId;

                  return (
                    <DashboardCard
                      key={patient.patientId}
                      className={clsx(
                        "border-border space-y-4 border p-4",
                        !isActive && "opacity-75",
                      )}
                    >
                      <div className="flex min-w-0 items-center gap-3">
                        <PatientAvatar
                          patient={patient}
                          alt={name}
                          className="h-10 w-10 text-sm"
                        />
                        <div className="min-w-0 space-y-1">
                          <h2 className="font-heading text-ink truncate text-sm font-bold">
                            {name}
                          </h2>
                          {meta && (
                            <p className="text-ink/55 text-xs">{meta}</p>
                          )}
                          <div className="flex flex-wrap items-center gap-1.5">
                            <StatusPill status={patient.status} />
                            {patient.primaryDoctor && (
                              <span className="bg-primary/10 text-primary rounded-full px-2.5 py-0.5 text-xs font-semibold">
                                Primary doctor
                              </span>
                            )}
                          </div>
                        </div>
                      </div>

                      <p className="text-ink/55 text-xs">
                        Assigned since {formatDashboardDate(patient.assignedAt)}
                      </p>

                      <div className="grid grid-cols-2 gap-2">
                        <Button
                          type="button"
                          variant="outline"
                          size="sm"
                          disabled={!isActive}
                          onClick={() =>
                            navigate(
                              `/doctor/patients/${patient.patientId}/folder`,
                            )
                          }
                          className="gap-1.5"
                        >
                          <FolderOpen size={14} aria-hidden="true" />
                          Folder
                        </Button>
                        <Button
                          type="button"
                          variant="outline"
                          size="sm"
                          disabled={!isActive}
                          onClick={() =>
                            navigate(
                              `/doctor/patients/${patient.patientId}/folder?tab=consultations`,
                            )
                          }
                          className="gap-1.5"
                        >
                          <Stethoscope size={14} aria-hidden="true" />
                          Consultations
                        </Button>
                        <Button
                          type="button"
                          variant="outline"
                          size="sm"
                          disabled={!canChat || isChatPending}
                          onClick={() => handleOpenChat(patient.patientId)}
                          className="gap-1.5"
                        >
                          <MessageSquare size={14} aria-hidden="true" />
                          {isChatPending ? "Opening..." : "Chat"}
                        </Button>
                        {isActive && (
                          <Button
                            type="button"
                            variant="primary"
                            size="sm"
                            onClick={() => handleAskAi(patient.patientId)}
                            className="gap-1.5"
                          >
                            <Bot size={14} aria-hidden="true" />
                            Ask AI
                          </Button>
                        )}
                      </div>
                    </DashboardCard>
                  );
                })}
              </div>

              {totalPages > 1 && (
                <nav
                  aria-label="Patients pages"
                  className="flex flex-wrap items-center justify-between gap-2 pt-1"
                >
                  <Button
                    type="button"
                    size="sm"
                    variant="outline"
                    disabled={
                      currentPage === 0 || patientsQuery.isPlaceholderData
                    }
                    onClick={() => setPage((prev) => Math.max(0, prev - 1))}
                  >
                    Previous
                  </Button>
                  <span aria-live="polite" className="text-ink/60 text-sm">
                    Page {currentPage + 1} of {totalPages}
                  </span>
                  <Button
                    type="button"
                    size="sm"
                    variant="outline"
                    disabled={
                      currentPage + 1 >= totalPages ||
                      patientsQuery.isPlaceholderData
                    }
                    onClick={() => setPage((prev) => prev + 1)}
                  >
                    Next
                  </Button>
                </nav>
              )}
            </div>
          )}
        </div>
      )}

      {activeTab === "friends" && (
        <div
          id="doctor-patients-panel-friends"
          role="tabpanel"
          aria-labelledby="doctor-patients-tab-friends"
        >
          <DoctorFriendsTab
            onOpenChat={handleOpenChat}
            pendingChatPatientId={
              openConversation.isPending ? openConversation.variables : null
            }
          />
        </div>
      )}

      {activeTab === "requests" && (
        <div
          id="doctor-patients-panel-requests"
          role="tabpanel"
          aria-labelledby="doctor-patients-tab-requests"
        >
          <DoctorFriendRequestsTab />
        </div>
      )}
    </section>
  );
}
