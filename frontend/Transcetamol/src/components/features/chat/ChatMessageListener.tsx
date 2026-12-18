import { useEffect } from "react";
import { useWebSocket } from "../../../context/WebSocketContext";
import { useAuth } from "../../../context/AuthContext";
import { useQueryClient, type InfiniteData } from "@tanstack/react-query";
import type { ChatPageResponse } from "../../../hooks/usePagination";
import type {
  ChatMessage,
  ChatReadReceipt,
  DoctorChatListResponse,
} from "../../../types/medical";

function extractConversationId(body: string): string | null {
  try {
    const parsed: unknown = JSON.parse(body);
    if (
      typeof parsed === "object" &&
      parsed !== null &&
      "conversationId" in parsed &&
      typeof parsed.conversationId === "string" &&
      parsed.conversationId.length > 0
    ) {
      return parsed.conversationId;
    }
    return null;
  } catch {
    return null;
  }
}

function parseReadReceipt(body: string): ChatReadReceipt | null {
  try {
    const parsed: unknown = JSON.parse(body);
    if (typeof parsed !== "object" || parsed === null) return null;

    const candidate = parsed as Record<string, unknown>;
    if (
      typeof candidate.conversationId !== "string" ||
      candidate.conversationId.length === 0 ||
      typeof candidate.readerId !== "string" ||
      candidate.readerId.length === 0 ||
      typeof candidate.readAt !== "string" ||
      candidate.readAt.length === 0 ||
      !Array.isArray(candidate.messageIds) ||
      !candidate.messageIds.every(
        (id): id is string => typeof id === "string" && id.length > 0,
      )
    ) {
      return null;
    }

    return {
      conversationId: candidate.conversationId,
      readerId: candidate.readerId,
      messageIds: candidate.messageIds,
      readAt: candidate.readAt,
    };
  } catch {
    return null;
  }
}

export default function ChatMessageListener() {
  const { client } = useWebSocket();
  const { user } = useAuth();
  const userId = user?.id;
  const queryClient = useQueryClient();

  useEffect(() => {
    if (!client || !userId) return;

    const invalidateFromFrame = (body: string) => {
      const conversationId = extractConversationId(body);

      if (conversationId) {
        void queryClient.invalidateQueries({
          queryKey: ["chat", userId],
          exact: true,
        });
        void queryClient.invalidateQueries({
          queryKey: ["chat", userId, "messages", conversationId],
          exact: true,
        });
      } else {
        void queryClient.invalidateQueries({
          queryKey: ["chat", userId],
        });
      }
    };

    const applyReadReceipt = (receipt: ChatReadReceipt) => {
      if (receipt.messageIds.length === 0) return;
      const readIdSet = new Set(receipt.messageIds);

      queryClient.setQueryData<InfiniteData<ChatPageResponse<ChatMessage>>>(
        ["chat", userId, "messages", receipt.conversationId],
        (old) => {
          if (!old) return old;
          let didChange = false;
          const pages = old.pages.map((page) => {
            let pageChanged = false;
            const content = page.content.map((msg) => {
              if (readIdSet.has(msg.id) && !msg.readAt) {
                pageChanged = true;
                didChange = true;
                return { ...msg, readAt: receipt.readAt };
              }
              return msg;
            });
            return pageChanged ? { ...page, content } : page;
          });
          return didChange ? { ...old, pages } : old;
        },
      );

      if (receipt.readerId === userId) {
        void queryClient.invalidateQueries({
          queryKey: ["chat", userId],
          exact: true,
        });
        return;
      }

      queryClient.setQueryData<DoctorChatListResponse>(
        ["chat", userId],
        (old) => {
          if (!old) return old;
          let didChange = false;
          const nextConversations = old.conversations.map((conv) => {
            if (
              conv.id === receipt.conversationId &&
              conv.lastMessage &&
              readIdSet.has(conv.lastMessage.id) &&
              !conv.lastMessage.readAt
            ) {
              didChange = true;
              return {
                ...conv,
                lastMessage: {
                  ...conv.lastMessage,
                  readAt: receipt.readAt,
                },
              };
            }
            return conv;
          });
          return didChange
            ? { ...old, conversations: nextConversations }
            : old;
        },
      );
    };

    const messagesSub = client.subscribe("/user/queue/messages", (frame) => {
      invalidateFromFrame(frame.body);
    });

    const readReceiptsSub = client.subscribe(
      "/user/queue/read-receipts",
      (frame) => {
        const receipt = parseReadReceipt(frame.body);
        if (!receipt) {
          void queryClient.invalidateQueries({ queryKey: ["chat", userId] });
          return;
        }
        applyReadReceipt(receipt);
      },
    );

    return () => {
      if (client.connected) {
        messagesSub.unsubscribe();
        readReceiptsSub.unsubscribe();
      }
    };
  }, [client, userId, queryClient]);

  return null;
}
