import { zodResolver } from "@hookform/resolvers/zod";
import clsx from "clsx";
import { Send } from "lucide-react";
import { useEffect, useId, useState } from "react";
import { useForm } from "react-hook-form";
import { z } from "zod";
import { useWebSocket } from "../../../context/WebSocketContext";
import Button from "../../ui/Button";

const MAX_MESSAGE_LENGTH = 10000;

const ChatMessageSchema = z.object({
  content: z
    .string()
    .trim()
    .min(1, "Message cannot be empty")
    .max(
      MAX_MESSAGE_LENGTH,
      `Message must be at most ${MAX_MESSAGE_LENGTH.toLocaleString()} characters`,
    ),
});

type ChatMessageInput = z.infer<typeof ChatMessageSchema>;

function extractErrorMessage(body: string): string {
  try {
    const parsed: unknown = JSON.parse(body);
    if (
      typeof parsed === "object" &&
      parsed !== null &&
      "message" in parsed &&
      typeof parsed.message === "string" &&
      parsed.message.trim().length > 0
    ) {
      return parsed.message;
    }
  } catch {
    // Return the default error message
  }
  return "Couldn't send your message. Please try again.";
}

export default function ChatComposer({
  conversationId,
}: {
  conversationId: string;
}) {
  const { client } = useWebSocket();
  const [serverError, setServerError] = useState<string | null>(null);
  const errorId = useId();

  const {
    register,
    handleSubmit,
    reset,
    watch,
    formState: { errors },
  } = useForm<ChatMessageInput>({
    resolver: zodResolver(ChatMessageSchema),
    defaultValues: { content: "" },
  });

  // eslint-disable-next-line react-hooks/incompatible-library
  const contentValue = watch("content");
  const isConnected = Boolean(client?.connected);
  const errorMessage = errors.content?.message ?? serverError;

  useEffect(() => {
    if (!client) return;
    const subscription = client.subscribe("/user/queue/errors", (frame) => {
      setServerError(extractErrorMessage(frame.body));
    });
    return () => {
      if (client.connected) subscription.unsubscribe();
    };
  }, [client]);

  const onSubmit = ({ content }: ChatMessageInput) => {
    if (!client?.connected) return;

    try {
      client.publish({
        destination: "/app/chat.send",
        body: JSON.stringify({
          conversationId,
          content,
        }),
      });
      reset();
      setServerError(null);
    } catch {
      setServerError("Couldn't send your message. Please try again.");
    }
  };

  return (
    <form
      onSubmit={(e) => {
        void handleSubmit(onSubmit)(e);
      }}
      className="border-border border-t bg-white px-4 py-3.5 md:px-6"
    >
      <div
        className={clsx(
          "flex items-end gap-2 rounded-2xl border bg-white px-3.5 py-2.5 transition-colors focus-within:ring-2",
          errorMessage
            ? "border-red-500 focus-within:border-red-500 focus-within:ring-red-500/20"
            : "border-border focus-within:border-primary focus-within:ring-primary/20",
        )}
      >
        <textarea
          {...register("content", {
            onChange: () => {
              if (serverError) setServerError(null);
            },
          })}
          aria-label="Message"
          aria-invalid={!!errorMessage}
          aria-describedby={errorMessage ? errorId : undefined}
          placeholder="Write a message..."
          rows={2}
          onKeyDown={(e) => {
            if (e.key === "Enter" && !e.shiftKey) {
              e.preventDefault();
              void handleSubmit(onSubmit)();
            }
          }}
          className="text-ink placeholder:text-ink/40 min-w-0 flex-1 resize-none bg-transparent text-sm leading-relaxed focus:outline-none"
        />
        <Button
          type="submit"
          size="sm"
          disabled={!isConnected || contentValue.trim().length === 0}
          aria-label="Send message"
          className="h-10 w-10 shrink-0 px-0 py-0"
        >
          <Send size={16} aria-hidden="true" />
        </Button>
      </div>

      <div className="mt-2 flex items-center justify-between gap-2 px-1">
        {errorMessage ? (
          <p id={errorId} role="alert" className="text-xs text-red-600">
            {errorMessage}
          </p>
        ) : (
          !isConnected && (
            <p className="text-status-pending-text text-xs">
              Reconnecting to chat...
            </p>
          )
        )}
        {contentValue.length > 9000 && (
          <span
            className={clsx(
              "shrink-0 text-xs",
              contentValue.length > MAX_MESSAGE_LENGTH
                ? "text-red-600"
                : "text-ink/45",
            )}
          >
            {contentValue.length} / {MAX_MESSAGE_LENGTH}
          </span>
        )}
      </div>
    </form>
  );
}
