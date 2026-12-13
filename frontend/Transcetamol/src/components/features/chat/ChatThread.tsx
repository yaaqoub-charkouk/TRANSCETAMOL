import { AlertCircle, Check, CheckCheck, MessageSquare } from "lucide-react";
import { Fragment, useEffect, useRef } from "react";
import { useMarkConversationRead } from "../../../hooks/useMarkConversationRead";
import { useChatMessages } from "../../../hooks/usePagination";
import Button from "../../ui/Button";

function formatMessageTime(value: string): string {
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return "";
  return date.toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" });
}

function getDayKey(value: string): string {
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return "";
  return `${date.getFullYear()}-${date.getMonth()}-${date.getDate()}`;
}

function formatDayLabel(value: string): string {
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return "";

  const now = new Date();
  const isSameDay =
    date.getFullYear() === now.getFullYear() &&
    date.getMonth() === now.getMonth() &&
    date.getDate() === now.getDate();
  if (isSameDay) return "Today";

  const yesterday = new Date(now);
  yesterday.setDate(now.getDate() - 1);
  const isYesterday =
    date.getFullYear() === yesterday.getFullYear() &&
    date.getMonth() === yesterday.getMonth() &&
    date.getDate() === yesterday.getDate();
  if (isYesterday) return "Yesterday";

  return date.toLocaleDateString([], {
    day: "numeric",
    month: "short",
    ...(date.getFullYear() !== now.getFullYear() ? { year: "numeric" } : {}),
  });
}

export default function ChatThread({
  conversationId,
  currentUserId,
}: {
  conversationId: string;
  currentUserId: string;
}) {
  const history = useChatMessages(conversationId);
  const { mutate: markRead } = useMarkConversationRead();
  const lastMarkedIdRef = useRef<string | null>(null);

  const messages = (() => {
    if (!history.data) return [];
    const seenIds = new Set<string>();
    return history.data.pages
      .flatMap((page) => page.content)
      .filter((message) => {
        if (seenIds.has(message.id)) return false;
        seenIds.add(message.id);
        return true;
      })
      .reverse();
  })();

  let latestUnreadIncomingId: string | null = null;
  for (let i = messages.length - 1; i >= 0; i -= 1) {
    const message = messages[i];
    if (message.senderId !== currentUserId && !message.readAt) {
      latestUnreadIncomingId = message.id;
      break;
    }
  }

  useEffect(() => {
    if (!latestUnreadIncomingId) return;

    const markVisible = () => {
      if (document.visibilityState !== "visible") return;
      if (lastMarkedIdRef.current === latestUnreadIncomingId) return;

      lastMarkedIdRef.current = latestUnreadIncomingId;
      markRead(
        { conversationId, throughMessageId: latestUnreadIncomingId },
        {
          onError: () => {
            if (lastMarkedIdRef.current === latestUnreadIncomingId) {
              lastMarkedIdRef.current = null;
            }
          },
        },
      );
    };

    markVisible();
    document.addEventListener("visibilitychange", markVisible);
    return () => {
      document.removeEventListener("visibilitychange", markVisible);
    };
  }, [conversationId, latestUnreadIncomingId, markRead]);

  if (history.isPending) {
    return (
      <div
        aria-busy="true"
        aria-label="Loading messages"
        className="flex h-128 flex-col justify-end gap-4 p-5 md:h-full md:p-6"
      >
        <div className="bg-border/60 h-14 w-3/5 animate-pulse self-start rounded-2xl rounded-bl-sm" />
        <div className="bg-primary/15 h-12 w-1/2 animate-pulse self-end rounded-2xl rounded-br-sm" />
        <div className="bg-border/60 h-16 w-2/3 animate-pulse self-start rounded-2xl rounded-bl-sm" />
      </div>
    );
  }

  if (!history.data) {
    return (
      <div className="flex h-128 flex-col items-center justify-center gap-3 px-6 text-center md:h-full">
        <div className="bg-status-severe-bg text-status-severe-text flex h-11 w-11 items-center justify-center rounded-2xl">
          <AlertCircle size={20} aria-hidden="true" />
        </div>
        <p role="alert" className="font-heading text-ink text-sm font-bold">
          Couldn’t load this conversation.
        </p>
        <Button
          size="sm"
          onClick={() => void history.refetch()}
          disabled={history.isFetching}
        >
          Retry
        </Button>
      </div>
    );
  }

  if (messages.length === 0) {
    return (
      <div className="flex h-128 flex-col items-center justify-center gap-2.5 px-6 text-center md:h-full">
        <div className="border-border text-primary flex h-12 w-12 items-center justify-center rounded-2xl border bg-white shadow-xs">
          <MessageSquare size={20} aria-hidden="true" />
        </div>
        <p className="font-heading text-ink text-sm font-bold">
          No messages yet
        </p>
        <p className="text-ink/55 text-xs">
          Messages in this conversation will appear here.
        </p>
      </div>
    );
  }

  return (
    <div
      aria-label="Conversation history"
      role="region"
      tabIndex={0}
      className="flex h-128 flex-col-reverse overflow-y-auto md:h-full"
      onScroll={(e) => {
        const panel = e.currentTarget;
        const distanceFromTop =
          panel.scrollHeight - panel.clientHeight + panel.scrollTop;
        if (
          distanceFromTop < 48 &&
          history.hasNextPage &&
          !history.isFetching &&
          !history.isFetchNextPageError
        ) {
          void history.fetchNextPage();
        }
      }}
    >
      <div className="flex shrink-0 flex-col gap-3.5 p-5 md:p-6">
        {history.hasNextPage && (
          <div className="flex justify-center pb-2">
            <Button
              variant="outline"
              size="sm"
              className="bg-white text-xs"
              disabled={history.isFetching}
              onClick={() => void history.fetchNextPage()}
            >
              {history.isFetchingNextPage
                ? "Loading..."
                : history.isFetchNextPageError
                  ? "Retry loading older messages"
                  : "Load more"}
            </Button>
          </div>
        )}
        {messages.map((message, index) => {
          const isOwn = message.senderId === currentUserId;
          const timeLabel = formatMessageTime(message.createdAt);
          const dayKey = getDayKey(message.createdAt);
          const prevDayKey =
            index > 0 ? getDayKey(messages[index - 1].createdAt) : null;
          const dayLabel =
            dayKey && dayKey !== prevDayKey
              ? formatDayLabel(message.createdAt)
              : "";

          return (
            <Fragment key={message.id}>
              {dayLabel && (
                <div
                  role="separator"
                  aria-label={dayLabel}
                  className="my-2 flex items-center gap-3"
                >
                  <span className="bg-border h-px flex-1" />
                  <span className="text-ink/50 text-xs font-medium">
                    {dayLabel}
                  </span>
                  <span className="bg-border h-px flex-1" />
                </div>
              )}
              <div
                className={`flex max-w-4/5 flex-col gap-1 ${
                  isOwn ? "items-end self-end" : "items-start self-start"
                }`}
              >
                <div
                  className={`rounded-2xl px-4 py-2.5 text-sm leading-relaxed shadow-xs ${
                    isOwn
                      ? "bg-primary/15 text-ink rounded-br-sm"
                      : "border-border text-ink rounded-bl-sm border bg-white"
                  }`}
                >
                  <p className="wrap-break-word whitespace-pre-wrap">
                    {message.content}
                  </p>
                </div>
                {(timeLabel || isOwn) && (
                  <div className="flex items-center gap-1 px-1">
                    {timeLabel && (
                      <time
                        dateTime={message.createdAt}
                        className="text-ink/45 text-xs"
                      >
                        {timeLabel}
                      </time>
                    )}
                    {isOwn &&
                      (message.readAt ? (
                        <CheckCheck
                          size={14}
                          aria-label="Seen"
                          className="text-primary"
                        />
                      ) : (
                        <Check
                          size={14}
                          aria-label="Sent"
                          className="text-ink/45"
                        />
                      ))}
                  </div>
                )}
              </div>
            </Fragment>
          );
        })}
      </div>
    </div>
  );
}
