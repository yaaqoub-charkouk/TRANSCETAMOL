import clsx from "clsx";
import { Globe } from "lucide-react";
import { useEffect, useState } from "react";
import { useSearchParams } from "react-router";
import DoctorAppointmentsTab from "../../components/features/doctor/appointments/DoctorAppointmentsTab";
import DoctorHistoryTab from "../../components/features/doctor/appointments/DoctorHistoryTab";
import DoctorRequestsTab from "../../components/features/doctor/appointments/DoctorRequestsTab";
import { SearchBar } from "../../components/ui/SearchBar";
import { useDoctorPendingRequestsCount } from "../../hooks/useDoctorAppointments";
import { useDoctorSchedule } from "../../hooks/useDoctorSchedule";
import { resolveSafeTimeZone } from "../../utils/appointmentTime";

type AppointmentsTab = "appointments" | "requests" | "history";

function parseTab(value: string | null): AppointmentsTab {
  if (value === "requests" || value === "history") return value;
  return "appointments";
}

export default function DoctorAppointmentsPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const activeTab = parseTab(searchParams.get("tab"));

  const [searchInput, setSearchInput] = useState("");
  const [debouncedSearch, setDebouncedSearch] = useState("");
  const [page, setPage] = useState(0);
  const [nowMs, setNowMs] = useState(() => Date.now());

  useEffect(() => {
    const timer = window.setTimeout(() => {
      setDebouncedSearch(searchInput.trim());
    }, 300);
    return () => window.clearTimeout(timer);
  }, [searchInput]);

  useEffect(() => {
    const interval = window.setInterval(() => {
      setNowMs(Date.now());
    }, 60_000);
    return () => window.clearInterval(interval);
  }, []);

  const scheduleQuery = useDoctorSchedule();
  const timeZone = resolveSafeTimeZone(scheduleQuery.data?.policy.timeZone);
  const pendingCount = useDoctorPendingRequestsCount().data ?? 0;

  const handleTabChange = (nextTab: AppointmentsTab) => {
    setSearchParams({ tab: nextTab });
    setPage(0);
    setNowMs(Date.now());
  };

  const handleSearchChange = (value: string) => {
    setSearchInput(value);
    setPage(0);
  };

  return (
    <section className="space-y-6">
      <header className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <hgroup>
          <h1 className="font-heading text-ink text-2xl font-extrabold tracking-tight sm:text-3xl">
            Appointments
          </h1>
          <p className="text-ink/55 mt-1 flex items-center gap-1.5 text-xs font-medium">
            <Globe size={13} aria-hidden="true" />
            Times shown in {timeZone}
          </p>
        </hgroup>

        <search className="w-full sm:max-w-xs">
          <SearchBar
            value={searchInput}
            onChange={(event) => handleSearchChange(event.target.value)}
            placeholder="Search by patient name"
            className="border-border rounded-2xl bg-white"
          />
        </search>
      </header>

      <nav
        role="tablist"
        aria-label="Appointment sections"
        className="border-border flex items-center gap-6 border-b"
      >
        <button
          id="appointments-tab-appointments"
          type="button"
          role="tab"
          aria-selected={activeTab === "appointments"}
          aria-controls="appointments-panel-appointments"
          onClick={() => handleTabChange("appointments")}
          className={clsx(
            "-mb-px inline-flex cursor-pointer items-center gap-2 border-b-2 pb-3 text-sm font-semibold transition-colors",
            activeTab === "appointments"
              ? "border-primary text-primary"
              : "text-ink/60 hover:text-ink border-transparent",
          )}
        >
          Appointments
        </button>

        <button
          id="appointments-tab-requests"
          type="button"
          role="tab"
          aria-selected={activeTab === "requests"}
          aria-controls="appointments-panel-requests"
          onClick={() => handleTabChange("requests")}
          className={clsx(
            "-mb-px inline-flex cursor-pointer items-center gap-2 border-b-2 pb-3 text-sm font-semibold transition-colors",
            activeTab === "requests"
              ? "border-primary text-primary"
              : "text-ink/60 hover:text-ink border-transparent",
          )}
        >
          <span>Requests</span>
          {pendingCount > 0 && (
            <span className="bg-status-active-bg text-status-active-text rounded-full px-2 py-0.5 text-xs font-bold">
              {pendingCount}
            </span>
          )}
        </button>

        <button
          id="appointments-tab-history"
          type="button"
          role="tab"
          aria-selected={activeTab === "history"}
          aria-controls="appointments-panel-history"
          onClick={() => handleTabChange("history")}
          className={clsx(
            "-mb-px inline-flex cursor-pointer items-center gap-2 border-b-2 pb-3 text-sm font-semibold transition-colors",
            activeTab === "history"
              ? "border-primary text-primary"
              : "text-ink/60 hover:text-ink border-transparent",
          )}
        >
          History
        </button>
      </nav>

      {activeTab === "appointments" && (
        <DoctorAppointmentsTab
          search={debouncedSearch}
          page={page}
          timeZone={timeZone}
          nowMs={nowMs}
          onPageChange={setPage}
        />
      )}

      {activeTab === "requests" && (
        <DoctorRequestsTab
          search={debouncedSearch}
          page={page}
          timeZone={timeZone}
          nowMs={nowMs}
          onPageChange={setPage}
        />
      )}

      {activeTab === "history" && (
        <DoctorHistoryTab
          search={debouncedSearch}
          page={page}
          timeZone={timeZone}
          nowMs={nowMs}
          onPageChange={setPage}
        />
      )}
    </section>
  );
}
