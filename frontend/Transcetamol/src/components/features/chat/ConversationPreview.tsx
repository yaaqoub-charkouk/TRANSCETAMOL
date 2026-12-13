import { useProfilePicture } from "../../../hooks/useProfilePicture";
import type { DoctorChatConversation } from "../../../types/medical";
import Avatar from "../../ui/Avatar";
import { formatPeerName } from "./formatPeerName";

interface ConversationPreviewProps {
  conversation: DoctorChatConversation;
  currentUserId: string;
}

function formatPreviewTime(value: string | undefined): string {
  if (!value) return "";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return "";

  const now = new Date();
  const isSameDay =
    date.getFullYear() === now.getFullYear() &&
    date.getMonth() === now.getMonth() &&
    date.getDate() === now.getDate();

  if (isSameDay) {
    return date.toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" });
  }

  const yesterday = new Date(now);
  yesterday.setDate(now.getDate() - 1);
  const isYesterday =
    date.getFullYear() === yesterday.getFullYear() &&
    date.getMonth() === yesterday.getMonth() &&
    date.getDate() === yesterday.getDate();

  if (isYesterday) return "Yesterday";

  return date.toLocaleDateString([], { day: "numeric", month: "short" });
}

export default function ConversationPreview({
  conversation,
  currentUserId,
}: ConversationPreviewProps) {
  const peer = conversation.participants.find(
    (participant) => participant.userId !== currentUserId,
  );
  const { data: pictureSrc } = useProfilePicture(peer?.profilePictureId);

  if (!peer) return null;

  const displayName = formatPeerName(peer);
  const timestamp = formatPreviewTime(conversation.lastMessage?.createdAt);
  const lastMessage = conversation.lastMessage?.content;
  const isUnread = Boolean(
    conversation.lastMessage &&
      !conversation.lastMessage.readAt &&
      conversation.lastMessage.senderId !== currentUserId,
  );

  return (
    <div className="flex min-w-0 items-center gap-3">
      <Avatar
        src={pictureSrc}
        firstName={peer.firstName}
        lastName={peer.lastName}
        alt={displayName}
        className="h-11 w-11 text-sm"
      />
      <div className="min-w-0 flex-1">
        <div className="flex items-baseline justify-between gap-2">
          <p className="font-heading text-ink truncate text-sm font-bold">
            {displayName}
          </p>
          {timestamp && (
            <time
              dateTime={conversation.lastMessage?.createdAt}
              className={`shrink-0 text-xs ${
                isUnread ? "text-primary font-semibold" : "text-ink/45"
              }`}
            >
              {timestamp}
            </time>
          )}
        </div>
        <div className="mt-0.5 flex items-center justify-between gap-2">
          <p
            className={`truncate text-sm ${
              !lastMessage
                ? "text-ink/45 italic"
                : isUnread
                  ? "text-ink font-medium"
                  : "text-ink/60"
            }`}
          >
            {lastMessage ?? "Start Your First Chat?"}
          </p>
          {isUnread && (
            <span className="bg-primary h-2.5 w-2.5 shrink-0 rounded-full">
              <span className="sr-only">Unread messages</span>
            </span>
          )}
        </div>
      </div>
    </div>
  );
}
