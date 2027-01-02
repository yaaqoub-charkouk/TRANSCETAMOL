import { useAiChatStream } from "../hooks/useAiChatStream";
import { useAiConversation } from "../hooks/useAiConversation";
import { useChatMessages } from "../hooks/usePagination";
import AiChatWidget from "../components/features/AiChatWidget";
import { useState } from "react";
import type { AiSource } from "../types/medical";
import { useMedicalSourceDetail } from "../hooks/useMedicalSourceDetail";
import AiSourceDetailDrawer from "../components/features/ai/AiSourceDetailDrawer";

export default function AiAssistantPage({
  patientId,
  variant = "page",
  onBeforeSend,
}: {
  patientId?: string;
  variant?: "page" | "card";
  onBeforeSend?: () => Promise<boolean>;
}) {
  const conversation = useAiConversation(patientId);
  const conversationId = conversation.data?.id;
  const history = useChatMessages(conversationId ?? "");
  const stream = useAiChatStream(conversationId);

  const [selectedSource, setSelectedSource] = useState<AiSource | null>(null);
  const [beforeSendError, setBeforeSendError] = useState<string | null>(null);
  const sourceDetail = useMedicalSourceDetail(selectedSource, patientId);

  const messages = (() => {
    if (!history.data) return [];
    const seen = new Set<string>();
    return history.data.pages
      .flatMap((page) => page.content)
      .filter((message) => {
        if (seen.has(message.id)) return false;
        seen.add(message.id);
        return true;
      })
      .reverse();
  })();
  const widgetMessages = messages.map((message) => ({
    id: message.id,
    sender: message.senderType === "USER" ? ("user" as const) : ("ai" as const),
    text: message.content,
  }));
  const handleSend = async (prompt: string) => {
    setBeforeSendError(null);
    if (onBeforeSend) {
      const saved = await onBeforeSend().catch(() => false);
      if (!saved) {
        setBeforeSendError(
          "Couldn't save your latest consultation changes. Please retry saving before asking the AI.",
        );
        return false;
      }
    }
    stream.sendPrompt(prompt);
    return true;
  };

  return (
    <section
      className={
        variant === "card"
          ? "flex h-full min-h-0 flex-col"
          : "flex min-h-96 flex-col md:min-h-144 xl:min-h-176"
      }
    >
      <AiChatWidget
        variant={variant}
        messages={widgetMessages}
        isConnected={stream.isConnected}
        isLoadingHistory={
          conversation.isPending || (!!conversationId && history.isPending)
        }
        isHistoryError={conversation.isError || history.isError}
        isFetchingHistory={conversation.isFetching || history.isFetching}
        hasNextPage={history.hasNextPage}
        isFetchingNextPage={history.isFetchingNextPage}
        isFetchNextPageError={history.isFetchNextPageError}
        onRetryHistory={() =>
          void (conversation.isError
            ? conversation.refetch()
            : history.refetch())
        }
        onLoadMore={() => void history.fetchNextPage()}
        isStreaming={stream.isStreaming}
        streamingText={stream.streamingText}
        isIncomplete={stream.isIncomplete}
        error={beforeSendError ?? stream.error}
        liveSources={stream.liveSources}
        onSend={handleSend}
        onCancel={stream.cancel}
        onSelectSource={setSelectedSource}
        className={variant === "card" ? "min-h-0 flex-1" : "flex-1"}
      />
      <AiSourceDetailDrawer
        source={selectedSource}
        detail={sourceDetail.data}
        isPending={sourceDetail.isPending}
        error={sourceDetail.error}
        isFetching={sourceDetail.isFetching}
        onRetry={() => void sourceDetail.refetch()}
        onClose={() => setSelectedSource(null)}
      />
    </section>
  );
}
