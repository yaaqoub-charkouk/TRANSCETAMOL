import { ArrowLeft } from "lucide-react";
import { Link, useLocation, useParams } from "react-router";
import DashboardCard from "../components/cards/DashboardCard";
import DoctorAvatar from "../components/cards/DoctorAvatar";
import DoctorPracticeDetails from "../components/cards/DoctorPracticeDetails";
import Avatar from "../components/ui/Avatar";
import Button from "../components/ui/Button";
import Pending from "../components/ui/Pending";
import { useAuth } from "../context/AuthContext";
import {
  useDoctorProfile,
  useMyFriends,
  useUpdateFriend,
} from "../hooks/usePatient";
import { ApiError } from "../services/api";
import { ROLES } from "../types";

function ProfileFriendButton({ doctorUserId }: { doctorUserId: string }) {
  const accepted = useMyFriends("ACCEPTED");
  const pending = useMyFriends("PENDING");
  const updateFriend = useUpdateFriend();

  if (accepted.isError || pending.isError) {
    return (
      <div>
        <p role="alert">Couldn't load friendship status.</p>
        <Button
          type="button"
          size="sm"
          variant="outline"
          disabled={accepted.isFetching || pending.isFetching}
          onClick={() => {
            if (accepted.isError) void accepted.refetch();
            if (pending.isError) void pending.refetch();
          }}
        >
          Retry
        </Button>
      </div>
    );
  }
  if (!accepted.data || !pending.data) {
    return <p role="status">Loading friendship status...</p>;
  }

  const isFriend = accepted.data.some(
    (friend) => friend.userId === doctorUserId,
  );
  const requestSent = pending.data.some(
    (friend) => friend.userId === doctorUserId,
  );
  const action = isFriend ? "remove" : requestSent ? "cancel" : "send";
  const label = {
    send: "Add friend",
    cancel: "Cancel request",
    remove: "Remove friend",
  }[action];
  const retry =
    updateFriend.isError && updateFriend.variables?.action === action;

  return (
    <div className="space-y-2">
      <Button
        type="button"
        size="sm"
        variant={action === "send" ? "primary" : "outline"}
        disabled={updateFriend.isPending}
        onClick={() => updateFriend.mutate({ doctorUserId, action })}
      >
        {updateFriend.isPending ? "Updating..." : retry ? "Retry" : label}
      </Button>
      {retry && (
        <p role="alert" className="text-sm text-red-700">
          {
            {
              send: "Couldn't send the friend request.",
              cancel: "Couldn't cancel the friend request.",
              remove: "Couldn't remove this friend.",
            }[action]
          }
        </p>
      )}
    </div>
  );
}

export default function DoctorProfile() {
  const { doctorId } = useParams();
  const { state } = useLocation();
  const { isAuthenticated, isMockAuth, role } = useAuth();
  const query = useDoctorProfile(doctorId);
  const doctor = query.data;
  const tab = state?.careTeamTab;
  const fromTeam =
    isAuthenticated &&
    role === ROLES.PATIENT &&
    (tab === "past" ||
      tab === "current" ||
      tab === "sent" ||
      tab === "friends");
  const fromChat =
    isAuthenticated &&
    (state?.from === "/patient/chat" || state?.from === "/doctor/chat") &&
    typeof state?.conversationId === "string";
  const fromPatientSearch =
    isAuthenticated &&
    role === ROLES.PATIENT &&
    (state?.from === "/patient/search" ||
      state?.from?.startsWith("/patient/search?"));
  const fromPublicDoctors =
    state?.from === "/doctors" || state?.from?.startsWith("/doctors?");
  const fromSearch = fromPatientSearch || fromPublicDoctors;

  const backTarget = fromChat
    ? state.from
    : fromTeam
      ? `/patient/my-doctors?tab=${tab}`
      : fromSearch
        ? state.from
        : "/";
  const backState = fromChat
    ? { conversationId: state.conversationId }
    : undefined;
  const backLabel = fromChat
    ? "Back to conversation"
    : fromTeam
      ? "Back to My Doctors"
      : fromSearch
        ? "Back to Find a Doctor"
        : "Home";
  const missing = query.error instanceof ApiError && query.error.status === 404;

  // Todo: check if the fileservice can fetch the picture without authentication for users that are not logged in
  return (
    <div className="text-ink mx-auto max-w-3xl space-y-6 px-4 py-8 sm:px-6 sm:py-12">
      <Link
        to={backTarget}
        state={backState}
        className="text-primary inline-flex items-center gap-2 font-semibold hover:underline"
      >
        <ArrowLeft size={16} aria-hidden="true" />
        {backLabel}
      </Link>
      {doctor ? (
        <>
          <DashboardCard className="flex flex-wrap items-center gap-4">
            {isAuthenticated && !isMockAuth ? (
              <DoctorAvatar doctor={doctor} />
            ) : (
              <Avatar
                firstName={doctor.firstName}
                lastName={doctor.lastName}
                className="h-12 w-12"
              />
            )}
            <header className="min-w-0">
              <h1 className="font-heading text-3xl font-bold wrap-break-word">
                Dr. {doctor.firstName} {doctor.lastName}
              </h1>
              <p className="text-gray-600">{doctor.specialtyName}</p>
            </header>
            {isAuthenticated && !isMockAuth && role === ROLES.PATIENT && (
              <ProfileFriendButton
                key={doctor.userId}
                doctorUserId={doctor.userId}
              />
            )}
          </DashboardCard>
          {doctor.biography && (
            <DashboardCard className="space-y-3">
              <h2 className="font-heading text-xl font-semibold">
                About the doctor
              </h2>
              <p className="wrap-break-word whitespace-pre-line">
                {doctor.biography}
              </p>
            </DashboardCard>
          )}
          {(doctor.consultationMode ||
            doctor.officeAddress ||
            doctor.yearsExperience != null) && (
            <DashboardCard className="space-y-3">
              <h2 className="font-heading text-xl font-semibold">
                Practice details
              </h2>
              <DoctorPracticeDetails doctor={doctor} />
            </DashboardCard>
          )}
        </>
      ) : (
        <DashboardCard>
          {query.isError ? (
            <>
              <h1 role="alert" className="font-heading text-xl font-semibold">
                {missing
                  ? "Doctor profile not found"
                  : "Couldn't load this doctor's profile."}
              </h1>
              {!missing && (
                <Button
                  className="mt-4"
                  variant="outline"
                  size="sm"
                  onClick={() => query.refetch()}
                >
                  Try again
                </Button>
              )}
            </>
          ) : (
            <Pending rows={3} label="Loading doctor profile" />
          )}
        </DashboardCard>
      )}
    </div>
  );
}
