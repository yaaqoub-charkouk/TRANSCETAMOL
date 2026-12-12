import type { Client } from "@stomp/stompjs";
import { createContext, useContext } from "react";

interface WebSocketContextType {
  client: Client | null;
}

export const WebSocketContext = createContext<WebSocketContextType | undefined>(
  undefined,
);

export function useWebSocket() {
  const context = useContext(WebSocketContext);
  if (context === undefined) {
    throw new Error("useWebSocket must be used within WebSocketProvider");
  }
  return context;
}
