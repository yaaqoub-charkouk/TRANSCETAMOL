import {
  AlertCircle,
  ArrowLeft,
  MessageSquare,
  MessagesSquare,
} from "lucide-react";
import { useState } from "react";
import { useLocation, useNavigate } from "react-router";
import ConversationPreview from "../components/features/chat/ConversationPreview";
import ChatComposer from "../components/features/chat/ChatComposer";
import ChatThread from "../components/features/chat/ChatThread";
import { formatPeerName } from "../components/features/chat/formatPeerName";
import NewConversationPopover from "../components/features/chat/NewConversationPopover";
import Avatar from "../components/ui/Avatar";
import Button from "../components/ui/Button";
import Pending from "../components/ui/Pending";
import { SearchBar } from "../components/ui/SearchBar";
import { useAuth } from "../context/AuthContext";
import { useDoctorPatientConversation } from "../hooks/useDoctorPatientConversation";
import { useProfilePicture } from "../hooks/useProfilePicture";
import type { ChatParticipant } from "../types/medical";

function PeerHeader({
  peer,
  conversationId,
}: {
  peer: ChatParticipant;
  conversationId: string;
}) {
  const navigate = useNavigate();
  const location = useLocation();
  const { data: pictureSrc } = useProfilePicture(peer.profilePictureId);
  const displayName = formatPeerName(peer);
  const roleLabel = peer.role === "DOCTOR" ? "Doctor" : "Patient";

  return (
    <div className="flex min-w-0 flex-1 items-center justify-between gap-3">
      <div className="flex min-w-0 items-center gap-3">
        <Avatar
          src={pictureSrc}
          firstName={peer.firstName}
          lastName={peer.lastName}
          alt={displayName}
          className="h-10 w-10 text-sm"
        />
        <div className="min-w-0">
          <h2 className="font-heading text-ink truncate text-base font-bold">
            {displayName}
          </h2>
          <p className="text-ink/55 text-xs font-medium">{roleLabel}</p>
        </div>
      </div>
      {peer.role === "DOCTOR" && (
        <Button
          variant="outline"
          size="sm"
          onClick={() =>
            navigate(`/doctors/${peer.userId}`, {
              state: { from: location.pathname, conversationId },
            })
          }
          className="shrink-0 bg-white"
        >
          View Profile
        </Button>
      )}
    </div>
  );
}

export default function ChatPage() {
  const conversations = useDoctorPatientConversation();
  const { user } = useAuth();
  const location = useLocation();
  const initialConversationId =
    typeof location.state?.conversationId === "string"
      ? location.state.conversationId
      : null;
  const [selectedId, setSelectedId] = useState<string | null>(
    initialConversationId,
  );
  const [conversationSearch, setConversationSearch] = useState("");

  const conversationList = conversations.data?.conversations ?? [];

  const selectedConversation = conversationList.find(
    (conversation) => conversation.id === selectedId,
  );
  const selectedPeer =
    selectedConversation && user
      ? selectedConversation.participants.find(
          (participant) => participant.userId !== user.id,
        )
      : undefined;

  const normalizedSearch = conversationSearch.trim().toLowerCase();
  const filteredConversations = conversationList.filter(
    (conversation) => {
      if (!normalizedSearch || !user) return true;
      const peer = conversation.participants.find(
        (participant) => participant.userId !== user.id,
      );
      return peer
        ? formatPeerName(peer).toLowerCase().includes(normalizedSearch)
        : false;
    },
  );

  return (
    <section className="space-y-5">
      <header className="flex flex-wrap items-center justify-between gap-4">
        <div className="flex items-center gap-3">
          <div className="bg-primary/10 text-primary flex h-11 w-11 shrink-0 items-center justify-center rounded-2xl">
            <MessagesSquare size={22} aria-hidden="true" />
          </div>
          <div>
            <h1 className="font-heading text-ink text-2xl font-extrabold tracking-tight">
              Messages
            </h1>
            <p className="text-ink/60 text-sm">
              Secure conversations with your care team
            </p>
          </div>
        </div>
        <NewConversationPopover
          conversations={conversationList}
          onSelectConversation={setSelectedId}
        />
      </header>

      {conversations.isPending && (
        <div
          aria-busy="true"
          aria-label="Loading conversations"
          className="border-border grid overflow-hidden rounded-3xl border bg-white shadow-sm md:h-152 md:grid-cols-12"
        >
          <div className="border-border space-y-3 border-b p-4 md:col-span-4 md:border-r md:border-b-0">
            <div className="bg-canvas h-4 w-32 animate-pulse rounded-full" />
            <Pending rows={4} label="Loading conversations" className="p-0" />
          </div>
          <div className="bg-canvas/40 hidden place-items-center md:col-span-8 md:grid">
            <p className="text-ink/50 text-sm">Loading conversations...</p>
          </div>
        </div>
      )}

      {conversations.isError && (
        <div className="border-border flex flex-col items-center justify-center gap-4 rounded-3xl border bg-white px-6 py-14 text-center shadow-sm">
          <div className="bg-status-severe-bg text-status-severe-text flex h-12 w-12 items-center justify-center rounded-2xl">
            <AlertCircle size={22} aria-hidden="true" />
          </div>
          <div className="space-y-1">
            <p
              role="alert"
              className="font-heading text-ink text-base font-bold"
            >
              Couldn&apos;t load your conversations.
            </p>
            <p className="text-ink/60 text-sm">
              Please check your connection and try again.
            </p>
          </div>
          <Button
            size="sm"
            disabled={conversations.isFetching}
            onClick={() => void conversations.refetch()}
          >
            {conversations.isFetching ? "Loading..." : "Retry"}
          </Button>
        </div>
      )}

      {conversations.isSuccess &&
        user &&
        (conversationList.length === 0 ? (
          <div className="border-border flex flex-col items-center justify-center gap-3 rounded-3xl border bg-white px-6 py-16 text-center shadow-sm">
            <div className="bg-primary/10 text-primary flex h-14 w-14 items-center justify-center rounded-2xl">
              <MessageSquare size={24} aria-hidden="true" />
            </div>
            <h2 className="font-heading text-ink text-lg font-bold">
              No conversations yet
            </h2>
            <p className="text-ink/60 max-w-sm text-sm">
              When you start chatting with a doctor or patient, your threads
              will appear here.
            </p>
          </div>
        ) : (
          <div className="border-border overflow-hidden rounded-3xl border bg-white shadow-sm md:grid md:h-152 md:grid-cols-12">
            <aside
              aria-label="Conversations"
              className={`border-border flex min-h-0 min-w-0 flex-col bg-white md:col-span-4 md:border-r ${
                selectedConversation ? "hidden md:flex" : "flex"
              }`}
            >
              <div className="border-border flex items-center justify-between border-b px-5 py-3.5">
                <span className="text-ink/60 text-xs font-semibold tracking-wide uppercase">
                  Your conversations
                </span>
                <span className="bg-canvas text-ink/70 rounded-full px-2.5 py-0.5 text-xs font-semibold">
                  {conversationList.length}
                </span>
              </div>
              <div className="border-border border-b px-3 py-2.5">
                <SearchBar
                  placeholder="Search conversations..."
                  value={conversationSearch}
                  onChange={(e) => setConversationSearch(e.target.value)}
                  className="bg-canvas/60 text-sm"
                />
              </div>
              <ul className="flex-1 space-y-1 overflow-y-auto p-3">
                {filteredConversations.length === 0 ? (
                  <li className="text-ink/50 px-3 py-6 text-center text-sm">
                    No matching conversations.
                  </li>
                ) : (
                  filteredConversations.map((conversation) => {
                    const isSelected =
                      selectedConversation?.id === conversation.id;
                    return (
                      <li key={conversation.id}>
                        <button
                          type="button"
                          aria-pressed={isSelected}
                          onClick={() => setSelectedId(conversation.id)}
                          className="hover:bg-canvas/70 aria-pressed:bg-primary/10 aria-pressed:ring-primary/25 focus-visible:ring-primary/40 relative w-full cursor-pointer rounded-2xl px-3.5 py-3 text-left transition-colors aria-pressed:ring-1 focus-visible:ring-2 focus-visible:outline-none"
                        >
                          {isSelected && (
                            <span
                              aria-hidden="true"
                              className="bg-primary absolute top-3 bottom-3 left-1 w-1 rounded-full"
                            />
                          )}
                          <ConversationPreview
                            conversation={conversation}
                            currentUserId={user.id}
                          />
                        </button>
                      </li>
                    );
                  })
                )}
              </ul>
            </aside>

            <section
              aria-label="Selected conversation"
              className={`bg-canvas/45 flex min-h-0 min-w-0 flex-col md:col-span-8 ${
                selectedConversation ? "flex" : "hidden md:flex"
              }`}
            >
              {selectedConversation ? (
                <>
                  <div className="border-border flex items-center gap-3 border-b bg-white px-4 py-3.5 md:px-6">
                    <Button
                      variant="ghost"
                      size="sm"
                      onClick={() => setSelectedId(null)}
                      aria-label="Back to conversations"
                      className="px-2.5 md:hidden"
                    >
                      <ArrowLeft size={18} aria-hidden="true" />
                    </Button>
                    {selectedPeer && (
                      <PeerHeader
                        peer={selectedPeer}
                        conversationId={selectedConversation.id}
                      />
                    )}
                  </div>
                  <div className="min-h-0 flex-1">
                    <ChatThread
                      key={selectedConversation.id}
                      conversationId={selectedConversation.id}
                      currentUserId={user.id}
                    />
                  </div>
                  <ChatComposer
                    key={selectedConversation.id}
                    conversationId={selectedConversation.id}
                  />
                </>
              ) : (
                <div className="flex h-96 flex-1 flex-col items-center justify-center gap-3 px-6 text-center md:h-auto">
                  <div className="border-border text-primary flex h-14 w-14 items-center justify-center rounded-2xl border bg-white shadow-xs">
                    <MessageSquare size={24} aria-hidden="true" />
                  </div>
                  <div className="space-y-1">
                    <p className="font-heading text-ink text-base font-bold">
                      Select a conversation
                    </p>
                    <p className="text-ink/55 max-w-xs text-sm">
                      Choose a thread from the left to view your message
                      history.
                    </p>
                  </div>
                </div>
              )}
            </section>
          </div>
        ))}
    </section>
  );
}
