import { ArrowRight, X } from "lucide-react";
import { useNavigate } from "react-router";
import { useUpdateFriend } from "../../hooks/usePatient";
import type { FriendResponse } from "../../types/medical";
import Button from "../ui/Button";
import DashboardCard from "./DashboardCard";
import DoctorAvatar from "./DoctorAvatar";

//Todo: maybe make it a websocket so we can get immediate response when the other end accepts or rejects the friend request
export default function SentRequestCard({
  request,
}: {
  request: FriendResponse;
}) {
  const navigate = useNavigate();
  const updateFriend = useUpdateFriend();

  return (
    <DashboardCard className="flex flex-col gap-4">
      <div className="flex items-center gap-3">
        <DoctorAvatar doctor={request} />
        <h3 className="font-heading text-lg font-semibold wrap-break-word">
          Dr. {request.firstName} {request.lastName}
        </h3>
      </div>
      <div className="mt-auto flex flex-wrap items-center gap-3">
        <Button
          type="button"
          size="sm"
          variant="secondary"
          className="gap-2"
          onClick={() =>
            navigate(`/doctors/${request.userId}`, {
              state: { careTeamTab: "sent" },
            })
          }
        >
          View profile <ArrowRight size={16} aria-hidden="true" />
        </Button>
        <Button
          type="button"
          size="sm"
          variant="outline"
          className="gap-2"
          disabled={updateFriend.isPending}
          onClick={() =>
            updateFriend.mutate({
              doctorUserId: request.userId,
              action: "cancel",
            })
          }
        >
          <X size={16} aria-hidden="true" />
          {updateFriend.isPending ? "Cancelling..." : "Cancel request"}
        </Button>
      </div>
      {updateFriend.isError && (
        <p role="alert" className="text-sm text-red-700">
          Couldn't cancel this request. Please try again.
        </p>
      )}
    </DashboardCard>
  );
}
