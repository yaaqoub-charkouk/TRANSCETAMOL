import { Search } from "lucide-react";
import { Link, useNavigate, useSearchParams } from "react-router";
import Button from "../../components/ui/Button";
import NotFound from "../NotFound";
import { useMyDoctors } from "../../hooks/usePatient";
import DashboardCard from "../../components/cards/DashboardCard";
import MyDoctorCard from "../../components/cards/MyDoctorCard";

const tabs = [
  { id: "current", label: "Current care team" },
  { id: "past", label: "Past doctors" },
  { id: "friends", label: "Friends" },
  { id: "sent", label: "Sent requests" },
] as const;

function CareTeamList({ tab }: { tab: "current" | "past" }) {
  const query = useMyDoctors();
  const navigate = useNavigate();

  if (query.error) {
    return (
      <DashboardCard>
        <p role="alert">Could&apos;t load your doctors.</p>
        <Button
          type="button"
          size="sm"
          variant="outline"
          className="mt-3"
          disabled={query.isFetching}
          onClick={() => query.refetch()}
        >
          Retry
        </Button>
      </DashboardCard>
    );
  }
  if (!query.data) return <p role="status">Loading your doctors...</p>;

  const doctors = query.data
    .filter(({ status }) =>
      tab === "past"
        ? status === "ENDED"
        : status === "ACTIVE" || status === "REFERRED",
    )
    .sort((a, b) => Number(b.primaryDoctor) - Number(a.primaryDoctor));

  if (doctors.length === 0) {
    return (
      <DashboardCard className="flex flex-col gap-4">
        <p className="text-lg font-semibold">
          {tab === "past"
            ? "You have no past doctors."
            : "Your current care team is empty."}
        </p>
        <div className="flex flex-wrap gap-2">
          <Button
            type="button"
            variant="primary"
            size="sm"
            className="gap-2"
            onClick={() => navigate("/patient/search")}
          >
            <Search size={16} aria-hidden="true" />
            Find a Doctor
          </Button>
        </div>
      </DashboardCard>
    );
  }
  return (
    <div className="grid gap-4 md:grid-cols-2">
      {doctors.map((relationship) => (
        <MyDoctorCard
          key={relationship.doctor.userId}
          relationship={relationship}
          onViewProfile={() =>
            navigate(`/doctors/${relationship.doctor.userId}`, {
              state: { careTeamTab: tab },
            })
          }
        />
      ))}
    </div>
  );
}

export default function MyDoctors() {
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const activeId = params.get("tab") ?? "current";

  if (!tabs.some((tab) => tab.id === activeId)) return <NotFound />;

  return (
    <section className="space-y-6">
      <header className="flex flex-wrap items-center justify-between gap-4">
        <h2 className="font-heading text-ink text-3xl font-bold">My Doctors</h2>
        <Button
          type="button"
          variant="primary"
          size="sm"
          className="gap-2"
          onClick={() => navigate("/patient/search")}
        >
          <Search size={16} aria-hidden="true" />
          Find a Doctor
        </Button>
      </header>

      <nav
        aria-label="My Doctors sections"
        className="flex gap-4 overflow-x-auto border-b border-stone-200 sm:gap-6"
      >
        {tabs.map(({ id, label }) => (
          <Link
            key={id}
            to={`?tab=${id}`}
            aria-current={id === activeId ? "page" : undefined}
            className={`shrink-0 border-b-2 px-3 py-2 text-sm transition-colors ${
              id === activeId
                ? "border-primary text-primary font-semibold"
                : "text-ink/60 hover:text-ink border-transparent"
            }`}
          >
            {label}
          </Link>
        ))}
      </nav>
      {(activeId === "current" || activeId === "past") && (
        <CareTeamList tab={activeId} />
      )}
    </section>
  );
}
