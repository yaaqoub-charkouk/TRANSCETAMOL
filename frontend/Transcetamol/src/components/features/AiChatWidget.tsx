import { zodResolver } from "@hookform/resolvers/zod";
import clsx from "clsx";
import {
  AlertCircle,
  ArrowUp,
  Bot,
  FileText,
  Send,
  Square,
} from "lucide-react";
import { Fragment, type ReactNode, useId } from "react";
import { useForm } from "react-hook-form";
import Markdown from "react-markdown";
import remarkGfm from "remark-gfm";
import { z } from "zod";
import type { AiSource } from "../../types/medical";
import Button from "../ui/Button";

export interface ChatMessage {
  id: string;
  sender: "user" | "ai";
  text: string;
}

const MAX_PROMPT_LENGTH = 10000;

const AiPromptSchema = z.object({
  content: z
    .string()
    .trim()
    .min(1, "Prompt cannot be empty")
    .max(
      MAX_PROMPT_LENGTH,
      `Prompt must be at most ${MAX_PROMPT_LENGTH.toLocaleString()} characters`,
    ),
});

type AiPromptInput = z.infer<typeof AiPromptSchema>;

export interface AiChatWidgetProps {
  messages: ChatMessage[];
  readOnly?: boolean;
  variant?: "card" | "page";
  className?: string;
  isConnected?: boolean;
  isLoadingHistory?: boolean;
  isHistoryError?: boolean;
  isFetchingHistory?: boolean;
  hasNextPage?: boolean;
  isFetchingNextPage?: boolean;
  isFetchNextPageError?: boolean;
  onRetryHistory?: () => void;
  onLoadMore?: () => void;
  isStreaming?: boolean;
  streamingText?: string;
  isIncomplete?: boolean;
  error?: string | null;
  liveSources?: AiSource[];
  onSelectSource?: (source: AiSource) => void;
  onSend?: (content: string) => void | boolean | Promise<void | boolean>;
  onCancel?: () => void;
}

function renderSafeBreaks(children: ReactNode): ReactNode {
  if (typeof children === "string") {
    const parts = children.split(/<br\s*\/?>/gi);
    if (parts.length === 1) return children;
    return parts.map((part, index) => (
      <Fragment key={index}>
        {index > 0 && <br />}
        {part}
      </Fragment>
    ));
  }
  if (Array.isArray(children)) {
    return children.map((child, index) => (
      <Fragment key={index}>{renderSafeBreaks(child)}</Fragment>
    ));
  }
  return children;
}

function AiMarkdown({ content }: { content: string }) {
  return (
    <div className="text-ink/90 space-y-2.5 text-sm leading-relaxed sm:text-base">
      <Markdown
        remarkPlugins={[remarkGfm]}
        components={{
          h1: ({ children }) => (
            <h3 className="font-heading text-ink pt-1 text-base font-bold">
              {children}
            </h3>
          ),
          h2: ({ children }) => (
            <h4 className="font-heading text-ink pt-1 text-sm font-bold sm:text-base">
              {children}
            </h4>
          ),
          h3: ({ children }) => (
            <h5 className="font-heading text-ink pt-0.5 text-sm font-semibold">
              {children}
            </h5>
          ),
          p: ({ children }) => (
            <p className="wrap-break-word">{renderSafeBreaks(children)}</p>
          ),
          ul: ({ children }) => (
            <ul className="list-disc space-y-1 pl-5">{children}</ul>
          ),
          ol: ({ children }) => (
            <ol className="list-decimal space-y-1 pl-5">{children}</ol>
          ),
          li: ({ children }) => (
            <li className="wrap-break-word">{renderSafeBreaks(children)}</li>
          ),
          strong: ({ children }) => (
            <strong className="text-ink font-semibold">{children}</strong>
          ),
          code: ({ children }) => (
            <code className="border-border rounded-md border bg-white px-1.5 py-0.5 text-xs">
              {children}
            </code>
          ),
          table: ({ children }) => (
            <div className="border-border overflow-x-auto rounded-xl border bg-white">
              <table className="w-full border-collapse text-left text-xs sm:text-sm">
                {children}
              </table>
            </div>
          ),
          thead: ({ children }) => (
            <thead className="bg-canvas text-ink font-semibold">
              {children}
            </thead>
          ),
          tr: ({ children }) => (
            <tr className="border-border border-t first:border-t-0">
              {children}
            </tr>
          ),
          th: ({ children }) => (
            <th className="px-3 py-2 font-semibold">{children}</th>
          ),
          td: ({ children }) => (
            <td className="px-3 py-2 align-top">
              {renderSafeBreaks(children)}
            </td>
          ),
        }}
      >
        {content}
      </Markdown>
    </div>
  );
}

function SourcePills({
  sources,
  onSelectSource,
  isPage,
}: {
  sources: AiSource[];
  onSelectSource?: (source: AiSource) => void;
  isPage: boolean;
}) {
  if (sources.length === 0) return null;

  return (
    <div
      className={clsx(
        "mt-4 space-y-2",
        !isPage && "border-t border-stone-200/70 pt-3",
      )}
    >
      <p className="text-ink/55 text-xs font-medium">
        Sources ({sources.length})
      </p>
      <div className="flex flex-wrap gap-2">
        {sources.map((source) => (
          <button
            key={`${source.category}-${source.id}`}
            type="button"
            onClick={() => onSelectSource?.(source)}
            className={clsx(
              "border-border hover:border-primary/40 hover:bg-primary/5 text-ink/85 inline-flex cursor-pointer items-center gap-1.5 rounded-full border px-3.5 py-1.5 text-xs font-medium transition-colors",
              isPage ? "bg-white shadow-2xs" : "bg-stone-50",
            )}
          >
            <FileText
              size={13}
              aria-hidden="true"
              className="text-primary shrink-0"
            />
            <span className="max-w-52 truncate">{source.label}</span>
          </button>
        ))}
      </div>
    </div>
  );
}

export default function AiChatWidget({
  messages,
  readOnly = false,
  variant = "card",
  className,
  isConnected = true,
  isLoadingHistory = false,
  isHistoryError = false,
  isFetchingHistory = false,
  hasNextPage = false,
  isFetchingNextPage = false,
  isFetchNextPageError = false,
  onRetryHistory,
  onLoadMore,
  isStreaming = false,
  streamingText = "",
  isIncomplete = false,
  error = null,
  liveSources = [],
  onSelectSource,
  onSend,
  onCancel,
}: AiChatWidgetProps) {
  const errorId = useId();
  const isPage = variant === "page";

  const {
    register,
    handleSubmit,
    reset,
    watch,
    formState: { errors, isSubmitting },
  } = useForm<AiPromptInput>({
    resolver: zodResolver(AiPromptSchema),
    defaultValues: { content: "" },
  });

  // eslint-disable-next-line react-hooks/incompatible-library
  const contentValue = watch("content");
  const validationError = errors.content?.message ?? null;

  const showStreamingBubble = isStreaming || streamingText.length > 0;
  const isInteractive = !readOnly && Boolean(onSend);

  let lastAiIndex = -1;
  for (let i = messages.length - 1; i >= 0; i--) {
    if (messages[i].sender === "ai") {
      lastAiIndex = i;
      break;
    }
  }

  const statusText = !isConnected
    ? "Reconnecting..."
    : isStreaming
      ? "Thinking..."
      : "Online";

  const onSubmit = async ({ content }: AiPromptInput) => {
    if (!isInteractive || !isConnected || isStreaming) return;
    const sent = await onSend?.(content);
    if (sent !== false) {
      reset();
    }
  };

  return (
    <div
      className={clsx(
        "flex flex-col",
        isPage
          ? "bg-canvas min-h-0 flex-1"
          : "rounded-3xl bg-stone-200/70 p-6 shadow-sm sm:p-8",
        className,
      )}
    >
      {isPage ? (
        <header className="border-border/80 mb-4 flex shrink-0 items-center gap-2.5 border-b pb-3.5">
          <div className="border-border flex h-9 w-9 items-center justify-center rounded-xl border bg-white shadow-2xs">
            <Bot className="text-primary h-5 w-5" aria-hidden="true" />
          </div>
          <h1 className="font-heading text-ink text-lg font-bold">Ask AI</h1>
        </header>
      ) : (
        <div className="mb-6 flex shrink-0 items-center gap-4 border-b-2 border-stone-200 pb-3">
          <div className="flex h-12 w-12 items-center justify-center rounded-full bg-white shadow-sm">
            <Bot className="text-primary h-6 w-6" />
          </div>
          <div>
            <h4 className="text-ink leading-tight font-bold">
              Transcetamol AI
            </h4>
            <div className="m-0.5 flex items-center gap-1.5">
              <span
                className={clsx(
                  "h-2 w-2 rounded-full",
                  isConnected ? "bg-primary" : "bg-amber-500",
                  isStreaming && "animate-pulse",
                )}
              />
              <span
                className={clsx(
                  "text-sm font-medium",
                  isConnected ? "text-primary" : "text-amber-600",
                )}
              >
                {statusText}
              </span>
            </div>
          </div>
        </div>
      )}

      {isLoadingHistory ? (
        <div
          aria-busy="true"
          aria-label="Loading conversation"
          className={clsx(
            "mb-6 flex flex-1 flex-col justify-end gap-4",
            isPage && "mx-auto w-full max-w-5xl",
          )}
        >
          <div className="bg-primary/20 h-12 w-3/5 animate-pulse self-end rounded-2xl rounded-tr-none" />
          <div className="h-24 w-4/5 animate-pulse self-start rounded-2xl rounded-tl-none bg-white/80" />
        </div>
      ) : isHistoryError ? (
        <div className="mb-6 flex flex-1 flex-col items-center justify-center gap-3 py-10 text-center">
          <div className="bg-status-severe-bg text-status-severe-text flex h-11 w-11 items-center justify-center rounded-2xl">
            <AlertCircle size={20} aria-hidden="true" />
          </div>
          <p role="alert" className="font-heading text-ink text-sm font-bold">
            Couldn&apos;t load your AI conversation.
          </p>
          {onRetryHistory && (
            <Button
              size="sm"
              disabled={isFetchingHistory}
              onClick={onRetryHistory}
            >
              {isFetchingHistory ? "Loading..." : "Retry"}
            </Button>
          )}
        </div>
      ) : (
        <div
          className={clsx(
            "mb-6 flex flex-1",
            readOnly || isPage
              ? "flex-col"
              : "min-h-0 flex-col-reverse overflow-y-auto pr-1",
          )}
          onScroll={(e) => {
            if (readOnly || !onLoadMore) return;
            const panel = e.currentTarget;
            const distanceFromTop =
              panel.scrollHeight - panel.clientHeight + panel.scrollTop;
            if (
              distanceFromTop < 48 &&
              hasNextPage &&
              !isFetchingHistory &&
              !isFetchNextPageError
            ) {
              onLoadMore();
            }
          }}
        >
          <div
            className={clsx(
              "flex flex-col gap-6",
              isPage && "mx-auto w-full max-w-5xl py-2",
            )}
          >
            {hasNextPage && onLoadMore && (
              <div className="flex justify-center">
                <Button
                  variant="outline"
                  size="sm"
                  className="bg-white text-xs"
                  disabled={isFetchingHistory}
                  onClick={onLoadMore}
                >
                  {isFetchingNextPage
                    ? "Loading..."
                    : isFetchNextPageError
                      ? "Retry loading older messages"
                      : "Load older messages"}
                </Button>
              </div>
            )}

            {messages.length === 0 &&
              !showStreamingBubble &&
              !error &&
              !readOnly && (
                <div className="py-12 text-center">
                  <div className="border-border mx-auto mb-3 flex h-12 w-12 items-center justify-center rounded-2xl border bg-white shadow-2xs">
                    <Bot className="text-primary h-6 w-6" aria-hidden="true" />
                  </div>
                  <p className="font-heading text-ink text-base font-bold">
                    How can I help you today?
                  </p>
                  <p className="text-ink/65 mt-1 text-sm">
                    Ask about your medical folder, allergies, prescriptions, or
                    recent consultations.
                  </p>
                </div>
              )}

            {messages.map((msg, index) => {
              const attachLiveSources =
                !showStreamingBubble &&
                index === lastAiIndex &&
                liveSources.length > 0;

              if (msg.sender === "user") {
                return (
                  <div
                    key={msg.id}
                    className={clsx(
                      "max-w-4/5 self-end rounded-2xl px-5 py-3",
                      isPage
                        ? "bg-primary/15 text-ink rounded-br-sm"
                        : "bg-primary rounded-tr-none p-4 text-white",
                    )}
                  >
                    <p className="text-sm leading-relaxed font-medium wrap-break-word whitespace-pre-wrap sm:text-base">
                      {msg.text}
                    </p>
                  </div>
                );
              }

              if (isPage) {
                return (
                  <div
                    key={msg.id}
                    className="flex items-start gap-3.5 self-start"
                  >
                    <div className="border-border mt-0.5 flex h-8 w-8 shrink-0 items-center justify-center rounded-xl border bg-white shadow-2xs">
                      <Bot
                        className="text-primary h-4 w-4"
                        aria-hidden="true"
                      />
                    </div>
                    <div className="min-w-0 flex-1">
                      <AiMarkdown content={msg.text} />
                      {attachLiveSources && (
                        <SourcePills
                          sources={liveSources}
                          onSelectSource={onSelectSource}
                          isPage
                        />
                      )}
                    </div>
                  </div>
                );
              }

              return (
                <div
                  key={msg.id}
                  className="w-full self-start rounded-2xl rounded-tl-none bg-white p-6 shadow-sm"
                >
                  <AiMarkdown content={msg.text} />
                  {attachLiveSources && (
                    <SourcePills
                      sources={liveSources}
                      onSelectSource={onSelectSource}
                      isPage={false}
                    />
                  )}
                </div>
              );
            })}

            {showStreamingBubble &&
              (isPage ? (
                <div className="flex items-start gap-3.5 self-start">
                  <div className="border-border mt-0.5 flex h-8 w-8 shrink-0 items-center justify-center rounded-xl border bg-white shadow-2xs">
                    <Bot
                      className={clsx(
                        "text-primary h-4 w-4",
                        isStreaming && "animate-pulse",
                      )}
                      aria-hidden="true"
                    />
                  </div>
                  <div className="min-w-0 flex-1">
                    {streamingText ? (
                      <AiMarkdown content={streamingText} />
                    ) : (
                      <p className="text-ink/55 text-sm">Thinking...</p>
                    )}
                    {isIncomplete && (
                      <p className="text-status-pending-text mt-3 text-xs font-medium">
                        Response interrupted before completion.
                      </p>
                    )}
                    <SourcePills
                      sources={liveSources}
                      onSelectSource={onSelectSource}
                      isPage
                    />
                  </div>
                </div>
              ) : (
                <div className="w-full self-start rounded-2xl rounded-tl-none bg-white p-6 shadow-sm">
                  {streamingText ? (
                    <AiMarkdown content={streamingText} />
                  ) : (
                    <p className="text-ink/50 text-sm">Thinking...</p>
                  )}
                  {isIncomplete && (
                    <p className="text-status-pending-text mt-3 text-xs font-medium">
                      Response interrupted before completion.
                    </p>
                  )}
                  <SourcePills
                    sources={liveSources}
                    onSelectSource={onSelectSource}
                    isPage={false}
                  />
                </div>
              ))}

            {error && (
              <div
                role="alert"
                className="bg-status-severe-bg text-status-severe-text flex items-center gap-2 rounded-2xl px-4 py-3 text-sm"
              >
                <AlertCircle
                  size={16}
                  aria-hidden="true"
                  className="shrink-0"
                />
                <span>{error}</span>
              </div>
            )}
          </div>
        </div>
      )}

      <form
        onSubmit={(e) => {
          void handleSubmit(onSubmit)(e);
        }}
        className={clsx(
          "mt-auto shrink-0",
          isPage &&
            "bg-canvas sticky bottom-0 mx-auto w-full max-w-5xl pt-3 pb-1",
        )}
      >
        {isPage ? (
          <div
            className={clsx(
              "flex items-center gap-3 rounded-3xl border bg-white py-2.5 pr-2.5 pl-5 shadow-sm transition-colors focus-within:ring-2",
              validationError
                ? "border-red-500 focus-within:ring-red-500/20"
                : "border-border focus-within:border-primary focus-within:ring-primary/20",
            )}
          >
            <input
              {...register("content")}
              type="text"
              aria-label="Ask about your medical records"
              aria-invalid={!!validationError}
              aria-describedby={validationError ? errorId : undefined}
              placeholder="Ask about your medical records..."
              className="text-ink placeholder:text-ink/45 w-full bg-transparent text-sm outline-none sm:text-base"
            />
            {isStreaming && onCancel ? (
              <Button
                type="button"
                variant="outline"
                size="sm"
                onClick={onCancel}
                aria-label="Stop generating"
                className="h-10 w-10 shrink-0 bg-white px-0 py-0"
              >
                <Square className="h-4 w-4" />
              </Button>
            ) : (
              <Button
                type="submit"
                size="sm"
                aria-label="Send prompt"
                disabled={
                  readOnly ||
                  !isConnected ||
                  isSubmitting ||
                  (isInteractive && contentValue.trim().length === 0)
                }
                className="h-10 w-10 shrink-0 px-0 py-0"
              >
                <ArrowUp className="h-5 w-5" />
              </Button>
            )}
          </div>
        ) : (
          <div className="flex items-center gap-3">
            <div
              className={clsx(
                "flex-1 rounded-full bg-white px-6 py-3.5 shadow-sm ring-1 transition-colors",
                validationError
                  ? "ring-red-500"
                  : "focus-within:ring-primary/40 ring-transparent",
              )}
            >
              {readOnly ? (
                <span className="text-sm text-gray-400">Ask anything...</span>
              ) : (
                <input
                  {...register("content")}
                  type="text"
                  aria-label="Ask anything"
                  aria-invalid={!!validationError}
                  aria-describedby={validationError ? errorId : undefined}
                  placeholder="Ask anything..."
                  className="w-full bg-transparent text-sm outline-none placeholder:text-gray-400"
                />
              )}
            </div>
            {isStreaming && onCancel ? (
              <Button
                type="button"
                variant="outline"
                size="sm"
                onClick={onCancel}
                aria-label="Stop generating"
                className="h-12 w-12 shrink-0 bg-white px-0 py-0"
              >
                <Square className="h-4 w-4" />
              </Button>
            ) : (
              <Button
                type="submit"
                size="sm"
                aria-label="Send prompt"
                disabled={
                  readOnly ||
                  !isConnected ||
                  isSubmitting ||
                  (isInteractive && contentValue.trim().length === 0)
                }
                className="h-12 w-12 shrink-0 px-0 py-0"
              >
                <Send className="ms-0.5 h-5 w-5" />
              </Button>
            )}
          </div>
        )}

        {!readOnly && (
          <div className="mt-2 flex items-center justify-between gap-2 px-2">
            {validationError ? (
              <p id={errorId} role="alert" className="text-xs text-red-600">
                {validationError}
              </p>
            ) : (
              <p className="text-ink/50 mx-auto text-center text-xs">
                AI can make mistakes. Check important information with your
                doctor.
              </p>
            )}
            {contentValue.length > 9000 && (
              <span
                className={clsx(
                  "shrink-0 text-xs",
                  contentValue.length > MAX_PROMPT_LENGTH
                    ? "text-red-600"
                    : "text-ink/50",
                )}
              >
                {contentValue.length} / {MAX_PROMPT_LENGTH}
              </span>
            )}
          </div>
        )}
      </form>
    </div>
  );
}
