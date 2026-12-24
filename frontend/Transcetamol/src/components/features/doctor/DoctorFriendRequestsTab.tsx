import { AlertCircle, Check, UserPlus, X } from "lucide-react";
import {
  useAcceptDoctorFriend,
  useDoctorFriends,
  useRemoveDoctorFriend,
} from "../../../hooks/useDoctorPatients";
import { useProfilePicture } from "../../../hooks/useProfilePicture";
import type { FriendResponse } from "../../../types/medical";
import DashboardCard from "../../cards/DashboardCard";
import Avatar from "../../ui/Avatar";
import Button from "../../ui/Button";
import Pending from "../../ui/Pending";

function getRequestName(request: FriendResponse): string {
  return (
    `${request.firstName ?? ""} ${request.lastName ?? ""}`.trim() || "Patient"
  );
}

function DoctorFriendRequestCard({ request }: { request: FriendResponse }) {
  const { data: pictureSrc } = useProfilePicture(request.profilePictureId);
  const acceptMutation = useAcceptDoctorFriend();
  const declineMutation = useRemoveDoctorFriend();
  const name = getRequestName(request);
  const isBusy = acceptMutation.isPending || declineMutation.isPending;

  return (
    <DashboardCard className="border-border flex flex-col gap-4 border">
      <div className="flex items-center gap-3">
        <Avatar
          src={pictureSrc}
          firstName={request.firstName ?? ""}
          lastName={request.lastName ?? ""}
          alt={name}
          className="h-11 w-11 text-sm"
        />
        <div className="min-w-0">
          <h3 className="font-heading text-ink text-base font-bold wrap-break-word">
            {name}
          </h3>
          <p className="text-ink/55 text-xs">Sent you a friend request</p>
        </div>
      </div>

      <div className="mt-auto flex flex-wrap items-center gap-2">
        <Button
          type="button"
          size="sm"
          variant="primary"
          disabled={isBusy}
          onClick={() => {
            declineMutation.reset();
            acceptMutation.mutate(request.userId);
          }}
          className="gap-1.5"
        >
          <Check size={14} aria-hidden="true" />
          {acceptMutation.isPending ? "Accepting..." : "Accept"}
        </Button>

        <Button
          type="button"
          size="sm"
          variant="outline"
          disabled={isBusy}
          onClick={() => {
            acceptMutation.reset();
            declineMutation.mutate(request.userId);
          }}
          className="gap-1.5"
        >
          <X size={14} aria-hidden="true" />
          {declineMutation.isPending ? "Declining..." : "Decline"}
        </Button>
      </div>

      {(acceptMutation.isError || declineMutation.isError) && (
        <p role="alert" className="text-status-severe-text text-xs font-medium">
          Couldn&apos;t update this request. Please try again.
        </p>
      )}
    </DashboardCard>
  );
}

export default function DoctorFriendRequestsTab() {
  const requestsQuery = useDoctorFriends("PENDING");
  const requests = requestsQuery.data ?? [];

  if (requestsQuery.isPending) {
    return (
      <DashboardCard className="border-border border">
        <Pending rows={3} label="Loading friend requests" className="p-0" />
      </DashboardCard>
    );
  }

  if (requestsQuery.isError) {
    return (
      <DashboardCard className="border-border flex flex-col items-center justify-center gap-3 border py-12 text-center">
        <div className="bg-status-severe-bg text-status-severe-text flex h-11 w-11 items-center justify-center rounded-2xl">
          <AlertCircle size={20} aria-hidden="true" />
        </div>
        <p role="alert" className="font-heading text-ink text-sm font-bold">
          Couldn&apos;t load friend requests.
        </p>
        <Button
          type="button"
          size="sm"
          variant="outline"
          disabled={requestsQuery.isFetching}
          onClick={() => void requestsQuery.refetch()}
        >
          {requestsQuery.isFetching ? "Loading..." : "Retry"}
        </Button>
      </DashboardCard>
    );
  }

  if (requests.length === 0) {
    return (
      <DashboardCard className="border-border flex flex-col items-center justify-center gap-3 border py-14 text-center">
        <div className="bg-primary/10 text-primary flex h-12 w-12 items-center justify-center rounded-2xl">
          <UserPlus size={22} aria-hidden="true" />
        </div>
        <h2 className="font-heading text-ink text-base font-bold">
          No pending friend requests
        </h2>
        <p className="text-ink/60 max-w-sm text-sm">
          Incoming friend requests from patients will appear here for you to
          accept or decline.
        </p>
      </DashboardCard>
    );
  }

  return (
    <div className="grid gap-4 md:grid-cols-2">
      {requests.map((request) => (
        <DoctorFriendRequestCard key={request.userId} request={request} />
      ))}
    </div>
  );
}
