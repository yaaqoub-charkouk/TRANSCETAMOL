import { useEffect, useRef, useState } from "react";
import type { AiSource, AiStreamEvent } from "../types/medical";
import { useQueryClient } from "@tanstack/react-query";
import { useAuth } from "../context/AuthContext";
import { useWebSocket } from "../context/WebSocketContext";

function parseChatError(body: string, conversationId: string): string | null {
  try {
    const parsed: unknown = JSON.parse(body);

    if (typeof parsed !== "object" || parsed === null) return null;
    const candidate = parsed as Record<string, unknown>;
    if (
      typeof candidate.conversationId === "string" &&
      candidate.conversationId !== conversationId
    ) {
      return null;
    }
    return typeof candidate.message === "string" && candidate.message.length > 0
      ? candidate.message
      : null;
  } catch {
    return null;
  }
}

export function useAiChatStream(conversationId: string | undefined): {
  isStreaming: boolean;
  isConnected: boolean;
  streamingText: string;
  liveSources: AiSource[];
  error: string | null;
  isIncomplete: boolean;
  sendPrompt: (content: string) => void;
  cancel: () => void;
} {
  const queryClient = useQueryClient();
  const { user } = useAuth();
  const userId = user?.id;
  const { client } = useWebSocket();

  const requestRef = useRef<string | null>(null);
  const wasDisconnectedRef = useRef(false);
  const [isStreaming, setIsStreaming] = useState(false);
  const [streamingText, setStreamingText] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [liveSources, setLiveSources] = useState<AiSource[]>([]);
  const [isIncomplete, setIsIncomplete] = useState(false);

  function sendPrompt(content: string) {
    const trimmed = content.trim();
    if (!trimmed || !client || !conversationId || requestRef.current) return;
    const requestId = crypto.randomUUID();
    requestRef.current = requestId;
    setStreamingText("");
    setLiveSources([]);
    setError(null);
    setIsIncomplete(false);
    setIsStreaming(true);
    client.publish({
      destination: "/app/chat.send",
      headers: { "content-type": "application/json" },
      body: JSON.stringify({ conversationId, content: trimmed, requestId }),
    });
  }

  function cancel() {
    const requestId = requestRef.current;
    if (!requestId || !conversationId) return;
    requestRef.current = null;
    setIsStreaming(false);
    if (client?.connected) {
      client.publish({
        destination: "/app/chat.cancel",
        headers: { "content-type": "application/json" },
        body: JSON.stringify({ conversationId, requestId }),
      });
    }
  }

  useEffect(() => {
    if (!client) {
      wasDisconnectedRef.current = true;
      if (requestRef.current) {
        requestRef.current = null;
        setIsStreaming(false);
        setIsIncomplete(true);
        setError("Connection lost, check history before retrying.");
      }
    }
    if (client && conversationId) {
      if (wasDisconnectedRef.current) {
        wasDisconnectedRef.current = false;
        void queryClient.invalidateQueries({
          queryKey: ["chat", userId, "messages", conversationId],
          exact: true,
        });
      }
      const topicSub = client.subscribe(
        `/topic/conversations/${conversationId}`,
        (frame) => {
          if (!requestRef.current) return;
          if (
            frame.headers["request-id"] === requestRef.current &&
            frame.headers["conversation-id"] === conversationId
          ) {
            if (frame.headers["ai-http-status"]) {
              requestRef.current = null;
              setIsIncomplete(true);
              setIsStreaming(false);
              try {
                const response = JSON.parse(frame.body);
                setError(
                  typeof response?.message === "string" && response.message
                    ? response.message
                    : "Error occurred!",
                );
              } catch {
                setError("Error occurred!");
              }
              return;
            }
            try {
              const stream = JSON.parse(frame.body) as AiStreamEvent;
              switch (stream.type) {
                case "chunk":
                  if (typeof stream.text === "string") {
                    setStreamingText((prev) => prev + stream.text);
                  }
                  break;
                case "sources":
                  if (typeof stream.text === "string") {
                    const sources = JSON.parse(stream.text ?? "[]");
                    if (Array.isArray(sources))
                      setLiveSources(sources as AiSource[]);
                  }
                  break;
                case "done":
                  requestRef.current = null;
                  setIsStreaming(false);
                  void queryClient
                    .invalidateQueries({
                      queryKey: ["chat", userId, "messages", conversationId],
                      exact: true,
                    })
                    .finally(() => {
                      if (!requestRef.current) setStreamingText("");
                    });
                  break;
                case "error":
                  requestRef.current = null;
                  setIsStreaming(false);
                  setIsIncomplete(true);
                  setError(stream.text || "AI request failed.");
              }
            } catch {
              setError("Something went wrong!");
            }
          }
        },
      );

      const errorsSub = client.subscribe("/user/queue/errors", (frame) => {
        if (!requestRef.current) return;

        const message = parseChatError(frame.body, conversationId);
        if (message) {
          requestRef.current = null;
          setIsIncomplete(true);
          setIsStreaming(false);
          setError(message ?? "Failed to send message.");
        }
      });

      return () => {
        if (client.connected) {
          topicSub.unsubscribe();
          errorsSub.unsubscribe();
        }
      };
    }
  }, [client, conversationId, userId, queryClient]);

  return {
    isStreaming: isStreaming,
    isConnected: !!client,
    streamingText: streamingText,
    liveSources: liveSources,
    error: error,
    isIncomplete: isIncomplete,
    sendPrompt: sendPrompt,
    cancel: cancel,
  };
}
