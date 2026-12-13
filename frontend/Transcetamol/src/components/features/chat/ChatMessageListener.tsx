import { useEffect } from "react";
import { useWebSocket } from "../../../context/WebSocketContext";
import { useAuth } from "../../../context/AuthContext";
import { useQueryClient } from "@tanstack/react-query";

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

    const messagesSub = client.subscribe("/user/queue/messages", (frame) => {
      invalidateFromFrame(frame.body);
    });

    // TODO: After the backend add the read path
    // const readReceiptsSub = client.subscribe("/user/queue/read-receipts", (frame) => {
    //   invalidateFromFrame(frame.body);
    // });

    return () => {
      if (client.connected) {
        messagesSub.unsubscribe();
        // readReceiptsSub.unsubscribe();
      }
    };
  }, [client, userId, queryClient]);

  return null;
}
