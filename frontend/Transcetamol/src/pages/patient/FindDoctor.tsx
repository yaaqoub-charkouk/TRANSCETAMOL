import { useEffect, useState } from "react";
import { useNavigate } from "react-router";
import { Stethoscope } from "lucide-react";
import DoctorDirectoryCard from "../../components/cards/DoctorDirectoryCard";
import Button from "../../components/ui/Button";
import { SearchBar } from "../../components/ui/SearchBar";
import Select from "../../components/ui/Select";
import { useDoctorSearch } from "../../hooks/useDoctorSearch";
import { useSpecialties } from "../../hooks/useSpecialties";
import { ConsultationMode } from "../../types";
import type { DoctorPublicResponse } from "../../types/medical";

const DOCTORS_PER_BATCH = 6;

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

function DoctorResults({ doctors }: { doctors: DoctorPublicResponse[] }) {
  const navigate = useNavigate();
  const [visibleCount, setVisibleCount] = useState(DOCTORS_PER_BATCH);

  return (
    <>
      <p aria-live="polite">
        {doctors.length} {doctors.length === 1 ? "doctor" : "doctors"} found
      </p>
      <div className="grid gap-4 md:grid-cols-2">
        {doctors.slice(0, visibleCount).map((doctor) => (
          <DoctorDirectoryCard
            key={doctor.userId}
            doctor={doctor}
            onViewProfile={() => navigate(`/doctors/${doctor.userId}`)}
          />
        ))}
      </div>
      {visibleCount < doctors.length && (
        <div className="flex justify-center">
          <Button
            type="button"
            variant="secondary"
            onClick={() => setVisibleCount((count) => count + DOCTORS_PER_BATCH)}
          >
            Load more doctors
          </Button>
        </div>
      )}
    </>
  );
}

export default function FindDoctor() {
  const [filters, setFilters] = useState(defaultFilters);
  const { name, specialty, mode, minExperience } = filters;
  function setFilter<K extends keyof typeof filters>(
    key: K,
    value: (typeof filters)[K],
  ) {
    setFilters((current) => ({ ...current, [key]: value }));
  }
  const [searchName, setSearchName] = useState("");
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
  }

  useEffect(() => {
    const timer = window.setTimeout(() => setSearchName(name), 300);
    return () => window.clearTimeout(timer);
  }, [name]);

  return (
    <section className="space-y-6">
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
      <SearchBar
        placeholder="Search doctors by name"
        value={name}
        onChange={(e) => setFilter("name", e.target.value)}
      />
      <div className="grid gap-4 lg:grid-cols-3">
        <Select
          label="Specialty"
          value={specialty}
          onChange={(e) => setFilter("specialty", e.target.value)}
          disabled={specialties.isPending || specialties.isError}
          error={specialties.isError ? "Couldn’t load specialties." : undefined}
        >
          <option value="">
            {specialties.isPending ? "Loading specialties…" : "All specialties"}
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
      <Button
        type="button"
        variant="secondary"
        disabled={!hasActiveFilters}
        onClick={clearFilters}
      >
        Clear filters
      </Button>
      {query.isPending && <p>Loading doctors…</p>}
      {query.isError && (
        <div className="space-y-2">
          <p role="alert">We couldn’t load the doctors.</p>
          <Button
            type="button"
            variant="secondary"
            disabled={query.isFetching}
            onClick={() => void query.refetch()}
          >
            Retry
          </Button>
        </div>
      )}
      {query.isSuccess && query.data.length === 0 && (
        <p role="status" className="py-8 text-center text-gray-600">
          {hasAppliedFilters
            ? "No doctors match your search. Try changing or clearing your filters."
            : "No doctors are available yet."}
        </p>
      )}
      {query.isSuccess && query.data.length > 0 && (
        <DoctorResults
          key={JSON.stringify([searchName.trim(), specialty, mode, minExperience])}
          doctors={query.data}
        />
      )}
    </section>
  );
}
