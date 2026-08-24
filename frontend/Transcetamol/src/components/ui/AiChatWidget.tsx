import { Bot, Send, TriangleAlert } from "lucide-react";

export interface ChatMessage {
  id: string;
  sender: "user" | "ai";
  text: string;
  isAlert?: boolean;
}

interface AiChatWidgetProps {
  messages: ChatMessage[];
  readOnly?: boolean;
}

export default function AiChatWidget({
  messages,
  readOnly = false,
}: AiChatWidgetProps) {
  return (
    <div className="rounded-[2.5rem] bg-[#efebe1] p-6 shadow-sm sm:p-8">
      <div className="mb-8 flex items-center gap-4 border-b-2 border-stone-200 pb-3">
        <div className="flex h-12 w-12 items-center justify-center rounded-full bg-white shadow-sm">
          <Bot className="text-primary h-6 w-6" />
        </div>
        <div>
          <h4 className="text-ink leading-tight font-bold">Transcetamol AI</h4>
          <div className="m-0.5 flex items-center gap-1.5">
            <span className="bg-primary h-2 w-2 rounded-full"></span>
            <span className="text-primary text-sm font-medium">Online</span>
          </div>
        </div>
      </div>
      <div className="mb-6 flex flex-col gap-6">
        {messages.map((msg) =>
          msg.sender === "user" ? (
            <div
              key={msg.id}
              className="bg-primary w-[85%] self-end rounded-2xl rounded-tr-none p-4 text-white"
            >
              <p className="text-sm leading-relaxed font-medium sm:text-base">
                {msg.text}
              </p>
            </div>
          ) : (
            <div
              key={msg.id}
              className="w-full self-start rounded-2xl rounded-tl-none bg-white p-6 shadow-sm"
            >
              {msg.isAlert && (
                <div className="mb-3 flex items-center gap-2">
                  <TriangleAlert
                    className="h-5 w-5 fill-amber-500 text-white"
                    strokeWidth={2.5}
                  />
                  <span className="text-sm font-bold tracking-wide text-amber-500">
                    ALLERGY ALERT
                  </span>
                </div>
              )}
              <p className="text-ink/80 mb-5 text-sm leading-relaxed sm:text-base">
                {msg.text}
              </p>
              {msg.isAlert && (
                <div className="inline-block rounded-md bg-gray-100 px-3 py-1.5 text-xs font-bold text-gray-600">
                  Flagged for doctor review
                </div>
              )}
            </div>
          ),
        )}
      </div>
      <div className="mt-4 flex items-center gap-3">
        <div className="flex-1 rounded-full bg-white px-6 py-3.5 shadow-sm">
          {readOnly ? (
            <span className="text-sm text-gray-400">Ask anything...</span>
          ) : (
            <input
              type="text"
              placeholder="Ask anything..."
              className="w-full bg-transparent text-sm outline-none placeholder:text-gray-400"
            />
          )}
        </div>
        <button
          className="bg-primary hover:bg-primary/90 flex h-12 w-12 shrink-0 items-center justify-center rounded-full text-white shadow-sm transition-colors"
          disabled={readOnly}
        >
          <Send className="ml-0.5 h-5 w-5" />
        </button>
      </div>
    </div>
  );
}
