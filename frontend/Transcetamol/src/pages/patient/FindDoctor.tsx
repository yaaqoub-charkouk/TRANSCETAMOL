import { useEffect, useState } from "react";
import { useLocation, useNavigate, useSearchParams } from "react-router";
import { AlertCircle, Stethoscope, X } from "lucide-react";
import DashboardCard from "../../components/cards/DashboardCard";
import DoctorDirectoryCard from "../../components/cards/DoctorDirectoryCard";
import Button from "../../components/ui/Button";
import Pending from "../../components/ui/Pending";
import { SearchBar } from "../../components/ui/SearchBar";
import Select from "../../components/ui/Select";
import { useAuth } from "../../context/AuthContext";
import { useDoctorSearch } from "../../hooks/useDoctorSearch";
import { useSpecialties } from "../../hooks/useSpecialties";
import { ConsultationMode, ROLES } from "../../types";
import type { DoctorPublicResponse } from "../../types/medical";

const DOCTORS_PER_BATCH = 6;

type SortOption = "relevance" | "experience" | "name";

interface DoctorFilters {
  name: string;
  specialty: string;
  mode: ConsultationMode;
  minExperience: number;
}

const defaultFilters: DoctorFilters = {
  name: "",
  specialty: "",
  mode: ConsultationMode.BOTH,
  minExperience: 0,
};

function DoctorResults({
  doctors,
  hasActiveFilters,
  onClearFilters,
  sortBy,
  onSortChange,
}: {
  doctors: DoctorPublicResponse[];
  hasActiveFilters: boolean;
  onClearFilters: () => void;
  sortBy: SortOption;
  onSortChange: (value: SortOption) => void;
}) {
  const navigate = useNavigate();
  const location = useLocation();
  const [visibleCount, setVisibleCount] = useState(DOCTORS_PER_BATCH);

  const sortedDoctors =
    sortBy === "relevance"
      ? doctors
      : [...doctors].sort((a, b) => {
          if (sortBy === "experience") {
            return (b.yearsExperience ?? 0) - (a.yearsExperience ?? 0);
          }
          return `${a.firstName} ${a.lastName}`.localeCompare(
            `${b.firstName} ${b.lastName}`,
          );
        });

  return (
    <>
      <div className="flex flex-wrap items-center justify-between gap-3">
        <p aria-live="polite" className="text-ink/60 text-sm font-medium">
          {doctors.length} {doctors.length === 1 ? "doctor" : "doctors"} found
        </p>
        <div className="flex flex-wrap items-center gap-3">
          {hasActiveFilters && (
            <Button
              type="button"
              variant="outline"
              size="sm"
              className="text-ink/70 hover:text-ink gap-1.5"
              onClick={onClearFilters}
            >
              <X size={14} aria-hidden="true" />
              Clear filters
            </Button>
          )}
          <div className="w-48">
            <Select
              label="Sort by"
              value={sortBy}
              onChange={(e) => onSortChange(e.target.value as SortOption)}
            >
              <option value="relevance">Relevance</option>
              <option value="experience">Most experienced</option>
              <option value="name">Name (A-Z)</option>
            </Select>
          </div>
        </div>
      </div>
      <div className="grid gap-5 md:grid-cols-3">
        {sortedDoctors.slice(0, visibleCount).map((doctor) => (
          <DoctorDirectoryCard
            key={doctor.userId}
            doctor={doctor}
            onViewProfile={() =>
              navigate(`/doctors/${doctor.userId}`, {
                state: { from: `${location.pathname}${location.search}` },
              })
            }
          />
        ))}
      </div>
      {visibleCount < doctors.length && (
        <div className="flex justify-center">
          <Button
            type="button"
            variant="secondary"
            onClick={() =>
              setVisibleCount((count) => count + DOCTORS_PER_BATCH)
            }
          >
            Load more doctors
          </Button>
        </div>
      )}
    </>
  );
}

export default function FindDoctor() {
  const { isAuthenticated, role } = useAuth();
  const [searchParams, setSearchParams] = useSearchParams();
  const initialName = searchParams.get("name") ?? "";
  const initialSpecialty = searchParams.get("specialty") ?? "";

  const [filters, setFilters] = useState<DoctorFilters>({
    ...defaultFilters,
    name: initialName,
    specialty: initialSpecialty,
  });
  const { name, specialty, mode, minExperience } = filters;
  function setFilter<K extends keyof typeof filters>(
    key: K,
    value: (typeof filters)[K],
  ) {
    setFilters((current) => ({ ...current, [key]: value }));
  }
  const [searchName, setSearchName] = useState(initialName);
  const [sortBy, setSortBy] = useState<SortOption>("relevance");
  const specialties = useSpecialties();
  const query = useDoctorSearch(searchName, specialty, mode, minExperience);
  const hasDropdownFilters =
    specialty !== defaultFilters.specialty ||
    mode !== defaultFilters.mode ||
    minExperience !== defaultFilters.minExperience;
  const hasActiveFilters = hasDropdownFilters || name !== defaultFilters.name;
  const hasAppliedFilters = hasDropdownFilters || searchName.trim() !== "";

  function clearFilters() {
    setFilters(defaultFilters);
    setSearchName("");
    if (searchParams.size > 0) {
      setSearchParams({}, { replace: true });
    }
  }

  useEffect(() => {
    const timer = window.setTimeout(() => setSearchName(name), 300);
    return () => window.clearTimeout(timer);
  }, [name]);

  const isPublicShell = !isAuthenticated || role !== ROLES.PATIENT;

  return (
    <section
      className={
        isPublicShell
          ? "mx-auto max-w-7xl space-y-6 px-6 py-10 lg:px-8"
          : "space-y-6"
      }
    >
      <header className="flex items-center gap-4">
        <div className="bg-status-active-bg text-primary flex h-12 w-12 shrink-0 items-center justify-center rounded-2xl">
          <Stethoscope size={24} aria-hidden="true" />
        </div>
        <div>
          <h1 className="font-heading text-ink text-2xl font-bold sm:text-3xl">
            Find a Doctor
          </h1>
          <p className="text-ink/60 text-sm sm:text-base">
            Browse and book verified specialists for your healthcare needs.
          </p>
        </div>
      </header>
      <DashboardCard className="border-border/70 space-y-8 border">
        <SearchBar
          placeholder="Search doctors by name"
          value={name}
          onChange={(e) => setFilter("name", e.target.value)}
          className="bg-canvas/60"
        />
        <div className="grid gap-4 lg:grid-cols-3">
          <Select
            label="Specialty"
            value={specialty}
            onChange={(e) => setFilter("specialty", e.target.value)}
            disabled={specialties.isPending || specialties.isError}
            error={
              specialties.isError ? "Couldn't load specialties." : undefined
            }
          >
            <option value="">
              {specialties.isPending
                ? "Loading specialties..."
                : "All specialties"}
            </option>
            {specialties.data?.map((item) => (
              <option key={item.id} value={item.name}>
                {item.name}
              </option>
            ))}
          </Select>
          <Select
            label="Consultation mode"
            value={mode}
            onChange={(e) =>
              setFilter("mode", e.target.value as ConsultationMode)
            }
          >
            <option value={ConsultationMode.BOTH}>Any mode</option>
            <option value={ConsultationMode.ONLINE}>Video</option>
            <option value={ConsultationMode.IN_PERSON}>In person</option>
          </Select>
          <Select
            label="Minimum experience"
            value={minExperience}
            onChange={(e) => setFilter("minExperience", Number(e.target.value))}
          >
            <option value={0}>Any experience</option>
            <option value={3}>3+ years</option>
            <option value={5}>5+ years</option>
            <option value={10}>10+ years</option>
            <option value={15}>15+ years</option>
          </Select>
        </div>
      </DashboardCard>
      {query.isPending && (
        <Pending
          rows={4}
          label="Loading doctors"
          className="border-border rounded-3xl border bg-white p-4 shadow-sm"
        />
      )}
      {query.isError && (
        <DashboardCard className="border-border/70 flex flex-col items-center gap-3 border py-12 text-center">
          <div className="bg-status-severe-bg text-status-severe-text flex h-12 w-12 items-center justify-center rounded-2xl">
            <AlertCircle size={22} aria-hidden="true" />
          </div>
          <p role="alert" className="font-heading text-ink font-semibold">
            We couldn&apos;t load the doctors.
          </p>
          <Button
            type="button"
            variant="secondary"
            size="sm"
            disabled={query.isFetching}
            onClick={() => void query.refetch()}
          >
            Retry
          </Button>
        </DashboardCard>
      )}
      {query.isSuccess && query.data.length === 0 && (
        <DashboardCard className="border-border/70 flex flex-col items-center gap-3 border py-12 text-center">
          <div className="bg-primary/10 text-primary flex h-12 w-12 items-center justify-center rounded-2xl">
            <Stethoscope size={22} aria-hidden="true" />
          </div>
          <p role="status" className="text-ink/70 max-w-sm text-sm">
            {hasAppliedFilters
              ? "No doctors match your search. Try changing or clearing your filters."
              : "No doctors are available yet."}
          </p>
          {hasActiveFilters && (
            <Button
              type="button"
              variant="secondary"
              size="sm"
              onClick={clearFilters}
            >
              Clear filters
            </Button>
          )}
        </DashboardCard>
      )}
      {query.isSuccess && query.data.length > 0 && (
        <DoctorResults
          key={JSON.stringify([
            searchName.trim(),
            specialty,
            mode,
            minExperience,
            sortBy,
          ])}
          doctors={query.data}
          hasActiveFilters={hasActiveFilters}
          onClearFilters={clearFilters}
          sortBy={sortBy}
          onSortChange={setSortBy}
        />
      )}
    </section>
  );
}
