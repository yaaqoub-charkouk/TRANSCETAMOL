import clsx from "clsx";
import { AlertCircle, Stethoscope } from "lucide-react";
import { useState } from "react";
import { useNavigate, useSearchParams } from "react-router";
import DashboardCard from "../../components/cards/DashboardCard";
import AppointmentPagination from "../../components/features/appointments/AppointmentPagination";
import DoctorConsultationsTable from "../../components/features/doctor/consultations/DoctorConsultationsTable";
import Button from "../../components/ui/Button";
import Pending from "../../components/ui/Pending";
import { SearchBar } from "../../components/ui/SearchBar";
import Select from "../../components/ui/Select";
import DateRangePicker, {
  type IsoDateRange,
} from "../../components/ui/form/DateRangePicker";
import { useDebouncedValue } from "../../hooks/useDebouncedValue";
import { useDoctorConsultations } from "../../hooks/useDoctorConsultations";
import type { DoctorConsultationItem } from "../../types/consultation";
import type { ConsultationResponse } from "../../types/medical";
import { toLocalDateRangeBounds } from "../../utils/formatDisplay";

type ConsultationsTab = "all" | "ongoing" | "completed";
type ModeFilter = "" | ConsultationResponse["mode"];

const PAGE_SIZE = 10;

const TABS: Array<{
  id: ConsultationsTab;
  label: string;
  status?: ConsultationResponse["status"];
}> = [
  { id: "all", label: "All consultations" },
  { id: "ongoing", label: "Ongoing", status: "OPEN" },
  { id: "completed", label: "Completed", status: "CLOSED" },
];

function parseTab(value: string | null): ConsultationsTab {
  if (value === "ongoing" || value === "completed") return value;
  return "all";
}

export default function DoctorConsultationsPage() {
  const navigate = useNavigate();
  const [searchParams, setSearchParams] = useSearchParams();
  const activeTab = parseTab(searchParams.get("tab"));

  const [searchInput, setSearchInput] = useState("");
  const debouncedSearch = useDebouncedValue(searchInput.trim(), 300);
  const [dateRange, setDateRange] = useState<IsoDateRange>({
    from: "",
    to: "",
  });
  const [modeFilter, setModeFilter] = useState<ModeFilter>("");
  const [page, setPage] = useState(0);

  const activeStatus = TABS.find((tab) => tab.id === activeTab)?.status;
  const { from, to } = toLocalDateRangeBounds(dateRange.from, dateRange.to);

  const consultationsQuery = useDoctorConsultations({
    search: debouncedSearch,
    status: activeStatus,
    mode: modeFilter || undefined,
    from,
    to,
    page,
    size: PAGE_SIZE,
  });

  const hasDateRange = Boolean(dateRange.from);
  const hasFilters = Boolean(
    searchInput.trim() || hasDateRange || modeFilter !== "",
  );

  const handleTabChange = (nextTab: ConsultationsTab) => {
    setSearchParams(nextTab === "all" ? {} : { tab: nextTab });
    setPage(0);
  };

  const handleSearchChange = (value: string) => {
    setSearchInput(value);
    setPage(0);
  };

  const handleDateRangeChange = (nextRange: IsoDateRange) => {
    setDateRange(nextRange);
    setPage(0);
  };

  const handleModeChange = (value: ModeFilter) => {
    setModeFilter(value);
    setPage(0);
  };

  const handleClearFilters = () => {
    setSearchInput("");
    setDateRange({ from: "", to: "" });
    setModeFilter("");
    setPage(0);
  };

  const handleOpenConsultation = (consultation: DoctorConsultationItem) => {
    navigate(`/doctor/consultations/${consultation.id}`, {
      state: { fromPath: "/doctor/consultations" },
    });
  };

  const data = consultationsQuery.data;
  const consultations = data?.content ?? [];

  return (
    <section className="space-y-6">
      <header className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <hgroup>
          <h1 className="font-heading text-ink text-2xl font-extrabold tracking-tight sm:text-3xl">
            Consultations
          </h1>
          <p className="text-ink/55 mt-1 text-xs font-medium">
            Review past consultations or resume ongoing visits.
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
        aria-label="Consultation status"
        className="border-border flex items-center gap-4 border-b"
      >
        {TABS.map((tab) => {
          const isSelected = activeTab === tab.id;
          return (
            <Button
              key={tab.id}
              id={`consultations-tab-${tab.id}`}
              type="button"
              role="tab"
              variant="ghost"
              size="sm"
              aria-selected={isSelected}
              aria-controls="consultations-panel"
              onClick={() => handleTabChange(tab.id)}
              className={clsx(
                "-mb-px rounded-none border-b-2 px-1 pt-0 pb-3 text-sm font-semibold hover:bg-transparent",
                isSelected
                  ? "border-primary text-primary"
                  : "text-ink/60 hover:text-ink border-transparent",
              )}
            >
              {tab.label}
            </Button>
          );
        })}
      </nav>

      <section
        id="consultations-panel"
        role="tabpanel"
        aria-labelledby={`consultations-tab-${activeTab}`}
        className="space-y-4"
      >
        <menu className="flex flex-wrap items-center gap-3">
          <li className="w-full sm:w-64">
            <DateRangePicker
              value={dateRange}
              onChange={handleDateRangeChange}
              placeholder="Date range"
              classname={clsx(
                "rounded-full py-2 text-sm font-semibold",
                hasDateRange
                  ? "border-primary bg-primary/10 text-primary"
                  : "bg-white",
              )}
            />
          </li>

          <li className="w-full sm:w-44">
            <Select
              isProfileSettingForm
              aria-label="Filter by consultation mode"
              value={modeFilter}
              onChange={(event) =>
                handleModeChange(event.target.value as ModeFilter)
              }
              className="rounded-full py-2 font-semibold"
            >
              <option value="">All modes</option>
              <option value="IN_PERSON">In person</option>
              <option value="ONLINE">Online</option>
            </Select>
          </li>

          {hasFilters && (
            <li>
              <Button
                type="button"
                variant="ghost"
                size="xs"
                onClick={handleClearFilters}
                className="text-ink/65 hover:text-ink"
              >
                Clear filters
              </Button>
            </li>
          )}
        </menu>

        {consultationsQuery.isPending ? (
          <DashboardCard className="border-border border">
            <Pending rows={5} label="Loading consultations" className="p-0" />
          </DashboardCard>
        ) : consultationsQuery.isError ? (
          <DashboardCard className="border-border flex flex-col items-center justify-center gap-3 border py-12 text-center">
            <span
              aria-hidden="true"
              className="bg-status-severe-bg text-status-severe-text inline-flex h-11 w-11 items-center justify-center rounded-2xl"
            >
              <AlertCircle size={20} />
            </span>
            <p role="alert" className="font-heading text-ink text-sm font-bold">
              Couldn&apos;t load consultations.
            </p>
            <Button
              type="button"
              size="sm"
              disabled={consultationsQuery.isFetching}
              onClick={() => void consultationsQuery.refetch()}
            >
              {consultationsQuery.isFetching ? "Loading..." : "Retry"}
            </Button>
          </DashboardCard>
        ) : consultations.length === 0 ? (
          <DashboardCard className="border-border flex flex-col items-center justify-center gap-3 border py-14 text-center">
            <span
              aria-hidden="true"
              className="bg-primary/10 text-primary inline-flex h-12 w-12 items-center justify-center rounded-2xl"
            >
              <Stethoscope size={22} />
            </span>
            <h2 className="font-heading text-ink text-base font-bold">
              {hasFilters
                ? "No consultations match your filters"
                : activeTab === "ongoing"
                  ? "No ongoing consultations"
                  : activeTab === "completed"
                    ? "No completed consultations yet"
                    : "No consultations yet"}
            </h2>
            <p className="text-ink/60 max-w-sm text-sm">
              {hasFilters
                ? "Try adjusting your patient search, date range, or consultation mode."
                : "Your completed and ongoing consultations will appear here."}
            </p>
            {hasFilters && (
              <Button
                type="button"
                variant="outline"
                size="sm"
                onClick={handleClearFilters}
                className="bg-white"
              >
                Clear filters
              </Button>
            )}
          </DashboardCard>
        ) : (
          <>
            <DoctorConsultationsTable
              consultations={consultations}
              isBusy={consultationsQuery.isFetching}
              onOpenConsultation={handleOpenConsultation}
            />
            {data && (
              <AppointmentPagination
                page={data.number}
                size={data.size}
                totalElements={data.totalElements}
                totalPages={data.totalPages}
                itemLabel={{
                  singular: "consultation",
                  plural: "consultations",
                }}
                disabled={consultationsQuery.isFetching}
                onPageChange={setPage}
              />
            )}
          </>
        )}
      </section>
    </section>
  );
}
