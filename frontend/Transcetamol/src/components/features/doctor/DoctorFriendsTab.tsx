import {
  AlertCircle,
  Circle,
  MessageSquare,
  UserMinus,
  Users,
} from "lucide-react";
import { useState } from "react";
import {
  useDoctorFriends,
  useRemoveDoctorFriend,
} from "../../../hooks/useDoctorPatients";
import { useFriendPresence } from "../../../hooks/usePatient";
import { useProfilePicture } from "../../../hooks/useProfilePicture";
import type { FriendResponse } from "../../../types/medical";
import DashboardCard from "../../cards/DashboardCard";
import Avatar from "../../ui/Avatar";
import Button from "../../ui/Button";
import Dialog from "../../ui/Dialog";
import Pending from "../../ui/Pending";

function getFriendName(friend: FriendResponse): string {
  return (
    `${friend.firstName ?? ""} ${friend.lastName ?? ""}`.trim() || "Patient"
  );
}

function DoctorFriendCard({
  friend,
  online,
  isChatPending,
  onOpenChat,
  onRemoveClick,
}: {
  friend: FriendResponse;
  online: boolean | undefined;
  isChatPending: boolean;
  onOpenChat: (patientId: string) => void;
  onRemoveClick: (friend: FriendResponse) => void;
}) {
  const { data: pictureSrc } = useProfilePicture(friend.profilePictureId);
  const name = getFriendName(friend);

  return (
    <DashboardCard className="border-border flex flex-col gap-4 border">
      <div className="flex items-center gap-3">
        <Avatar
          src={pictureSrc}
          firstName={friend.firstName ?? ""}
          lastName={friend.lastName ?? ""}
          alt={name}
          className="h-11 w-11 text-sm"
        />
        <div className="min-w-0">
          <h3 className="font-heading text-ink text-base font-bold wrap-break-word">
            {name}
          </h3>
          {online !== undefined && (
            <span
              className={`inline-flex items-center gap-1.5 text-xs font-medium ${
                online ? "text-green-700" : "text-ink/55"
              }`}
            >
              <Circle size={8} fill="currentColor" aria-hidden="true" />
              {online ? "Online" : "Offline"}
            </span>
          )}
        </div>
      </div>

      <div className="mt-auto flex flex-wrap items-center gap-2">
        <Button
          type="button"
          size="sm"
          variant="secondary"
          disabled={isChatPending}
          onClick={() => onOpenChat(friend.userId)}
          className="gap-1.5"
        >
          <MessageSquare size={14} aria-hidden="true" />
          {isChatPending ? "Opening..." : "Chat"}
        </Button>

        <Button
          type="button"
          size="sm"
          variant="outline"
          onClick={() => onRemoveClick(friend)}
          className="text-status-severe-text hover:bg-status-severe-bg/40 gap-1.5"
        >
          <UserMinus size={14} aria-hidden="true" />
          Remove friend
        </Button>
      </div>
    </DashboardCard>
  );
}

export interface DoctorFriendsTabProps {
  onOpenChat: (patientId: string) => void;
  pendingChatPatientId: string | null;
}

export default function DoctorFriendsTab({
  onOpenChat,
  pendingChatPatientId,
}: DoctorFriendsTabProps) {
  const friendsQuery = useDoctorFriends("ACCEPTED");
  const removeMutation = useRemoveDoctorFriend();
  const [removeTarget, setRemoveTarget] = useState<FriendResponse | null>(null);

  const friends = friendsQuery.data ?? [];
  const presenceQuery = useFriendPresence(friends.map((f) => f.userId));

  const handleCloseRemove = () => {
    if (removeMutation.isPending) return;
    removeMutation.reset();
    setRemoveTarget(null);
  };

  const handleConfirmRemove = () => {
    if (!removeTarget) return;
    removeMutation.mutate(removeTarget.userId, {
      onSuccess: () => {
        removeMutation.reset();
        setRemoveTarget(null);
      },
    });
  };

  if (friendsQuery.isPending) {
    return (
      <DashboardCard className="border-border border">
        <Pending rows={3} label="Loading your friends" className="p-0" />
      </DashboardCard>
    );
  }

  if (friendsQuery.isError) {
    return (
      <DashboardCard className="border-border flex flex-col items-center justify-center gap-3 border py-12 text-center">
        <div className="bg-status-severe-bg text-status-severe-text flex h-11 w-11 items-center justify-center rounded-2xl">
          <AlertCircle size={20} aria-hidden="true" />
        </div>
        <p role="alert" className="font-heading text-ink text-sm font-bold">
          Couldn&apos;t load your friends.
        </p>
        <Button
          type="button"
          size="sm"
          variant="outline"
          disabled={friendsQuery.isFetching}
          onClick={() => void friendsQuery.refetch()}
        >
          {friendsQuery.isFetching ? "Loading..." : "Retry"}
        </Button>
      </DashboardCard>
    );
  }

  if (friends.length === 0) {
    return (
      <DashboardCard className="border-border flex flex-col items-center justify-center gap-3 border py-14 text-center">
        <div className="bg-primary/10 text-primary flex h-12 w-12 items-center justify-center rounded-2xl">
          <Users size={22} aria-hidden="true" />
        </div>
        <h2 className="font-heading text-ink text-base font-bold">
          No friends yet
        </h2>
        <p className="text-ink/60 max-w-sm text-sm">
          Accepted patient friend connections will appear here so you can see
          their online status and message them anytime.
        </p>
      </DashboardCard>
    );
  }

  const targetName = removeTarget ? getFriendName(removeTarget) : "";

  return (
    <>
      <div className="grid gap-4 md:grid-cols-2">
        {friends.map((friend) => (
          <DoctorFriendCard
            key={friend.userId}
            friend={friend}
            online={
              presenceQuery.isError
                ? undefined
                : presenceQuery.data?.get(friend.userId)
            }
            isChatPending={pendingChatPatientId === friend.userId}
            onOpenChat={onOpenChat}
            onRemoveClick={setRemoveTarget}
          />
        ))}
      </div>

      <Dialog
        open={removeTarget !== null}
        onClose={handleCloseRemove}
        size="md"
        title="Remove friend"
        description={
          <>
            Are you sure you want to remove{" "}
            <span className="text-ink font-semibold">{targetName}</span> from
            your friends? Your medical relationship will remain unchanged.
          </>
        }
        preventClose={removeMutation.isPending}
      >
        <div className="space-y-5">
          {removeMutation.isError && (
            <div
              role="alert"
              className="bg-status-severe-bg text-status-severe-text flex items-start gap-2 rounded-xl px-3.5 py-2.5 text-xs font-medium"
            >
              <AlertCircle
                size={15}
                aria-hidden="true"
                className="mt-0.5 shrink-0"
              />
              <span>Couldn&apos;t remove this friend. Please try again.</span>
            </div>
          )}

          <div className="border-border flex items-center justify-end gap-3 border-t pt-4">
            <Button
              type="button"
              variant="outline"
              size="md"
              disabled={removeMutation.isPending}
              onClick={handleCloseRemove}
            >
              Cancel
            </Button>
            <Button
              type="button"
              variant="primary"
              size="md"
              disabled={removeMutation.isPending}
              onClick={handleConfirmRemove}
              className="bg-red-600 hover:bg-red-700"
            >
              {removeMutation.isPending ? "Removing..." : "Remove friend"}
            </Button>
          </div>
        </div>
      </Dialog>
    </>
  );
}
