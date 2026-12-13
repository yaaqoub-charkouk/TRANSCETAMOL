import { Circle, Search } from "lucide-react";
import { Link, useNavigate, useSearchParams } from "react-router";
import Button from "../../components/ui/Button";
import Pending from "../../components/ui/Pending";
import NotFound from "../NotFound";
import SentRequestCard from "../../components/cards/SentRequestCard";
import DoctorAvatar from "../../components/cards/DoctorAvatar";
import {
  useFriendPresence,
  useMyDoctors,
  useMyFriends,
} from "../../hooks/usePatient";
import DashboardCard from "../../components/cards/DashboardCard";
import DoctorDirectoryCard from "../../components/cards/DoctorDirectoryCard";

const tabs = [
  { id: "current", label: "Current care team" },
  { id: "past", label: "Past doctors" },
  { id: "friends", label: "Friends" },
  { id: "sent", label: "Sent requests" },
] as const;

function CareTeamList({ tab }: { tab: "current" | "past" }) {
  const query = useMyDoctors(tab === "current" ? "ACTIVE" : "ENDED");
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
  if (!query.data) {
    return (
      <DashboardCard>
        <Pending rows={3} label="Loading your doctors" />
      </DashboardCard>
    );
  }

  const doctors =
    tab === "current"
      ? [...query.data].sort(
          (a, b) => Number(b.primaryDoctor) - Number(a.primaryDoctor),
        )
      : query.data;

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
        <DoctorDirectoryCard
          key={relationship.doctor.userId}
          doctor={relationship.doctor}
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

function FriendsTab() {
  const friends = useMyFriends("ACCEPTED");
  const presence = useFriendPresence(
    friends.data?.map((friend) => friend.userId) ?? [],
  );
  const navigate = useNavigate();

  if (friends.error) {
    return (
      <DashboardCard>
        <p role="alert">Couldn’t load your friends.</p>
        <Button
          type="button"
          size="sm"
          variant="outline"
          className="mt-3"
          disabled={friends.isFetching}
          onClick={() => friends.refetch()}
        >
          Retry
        </Button>
      </DashboardCard>
    );
  }
  if (friends.isLoading) {
    return (
      <DashboardCard>
        <Pending rows={3} label="Loading your friends" />
      </DashboardCard>
    );
  }

  if (friends.data?.length === 0) {
    return (
      <DashboardCard className="flex flex-col gap-4">
        <p className="text-lg font-semibold">You don’t have any friends yet.</p>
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
      {friends.data?.map((friend) => {
        const online = presence.isError
          ? undefined
          : presence.data?.get(friend.userId);
        return (
          <DashboardCard key={friend.userId} className="flex flex-col gap-4">
            <div className="flex items-center gap-3">
              <DoctorAvatar doctor={friend} />
              <div className="min-w-0">
                <h3 className="font-heading text-lg font-semibold wrap-break-word">
                  Dr. {friend.firstName} {friend.lastName}
                </h3>
                {online !== undefined && (
                  <span
                    className={`inline-flex items-center gap-1.5 text-sm ${online ? "text-green-700" : "text-ink/60"}`}
                  >
                    <Circle size={8} fill="currentColor" aria-hidden="true" />
                    {online ? "Online" : "Offline"}
                  </span>
                )}
              </div>
            </div>
            <Button
              type="button"
              size="sm"
              variant="secondary"
              className="self-start"
              onClick={() =>
                navigate(`/doctors/${friend.userId}`, {
                  state: { careTeamTab: "friends" },
                })
              }
            >
              View profile
            </Button>
          </DashboardCard>
        );
      })}
    </div>
  );
}

export default function MyDoctors() {
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const pending = useMyFriends("PENDING");
  const pendingCount = pending.data?.length ?? 0;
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
            {id === "sent" && pendingCount > 0 && (
              <span className="bg-primary/10 text-primary ml-2 inline-flex min-w-6 justify-center rounded-full px-2 py-0.5 text-xs font-semibold">
                {pendingCount}
              </span>
            )}
          </Link>
        ))}
      </nav>
      {(activeId === "current" || activeId === "past") && (
        <CareTeamList tab={activeId} />
      )}
      {activeId === "friends" && <FriendsTab />}
      {activeId === "sent" && (
        <div className="space-y-4">
          {pending.isError && (
            <DashboardCard>
              <p role="alert">Couldn&apos;t load your latest sent requests.</p>
              <Button
                type="button"
                size="sm"
                variant="outline"
                className="mt-3"
                disabled={pending.isFetching}
                onClick={() => pending.refetch()}
              >
                Retry
              </Button>
            </DashboardCard>
          )}
          {pending.isLoading && (
            <DashboardCard>
              <Pending rows={3} label="Loading sent requests" />
            </DashboardCard>
          )}
          {pending.data?.length === 0 && (
            <DashboardCard>You have no pending friend requests.</DashboardCard>
          )}
          {pendingCount > 0 && (
            <div className="grid gap-4 md:grid-cols-2">
              {pending.data?.map((request) => (
                <SentRequestCard key={request.userId} request={request} />
              ))}
            </div>
          )}
        </div>
      )}
    </section>
  );
}
