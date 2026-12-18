import { Plus, X } from "lucide-react";
import { useEffect, useRef, useState } from "react";
import { useAuth } from "../../../context/AuthContext";
import { useChatContacts } from "../../../hooks/useChatContacts";
import { useOpenConversation } from "../../../hooks/useOpenConversation";
import { useProfilePicture } from "../../../hooks/useProfilePicture";
import type {
  ChatContactResponse,
  DoctorChatConversation,
} from "../../../types/medical";
import Avatar from "../../ui/Avatar";
import Button from "../../ui/Button";
import Pending from "../../ui/Pending";

function ContactRow({
  contact,
  isDoctorPeer,
  disabled,
  onSelect,
}: {
  contact: ChatContactResponse;
  isDoctorPeer: boolean;
  disabled: boolean;
  onSelect: () => void;
}) {
  const { data: pictureSrc } = useProfilePicture(contact.profilePictureId);
  const fullName = [contact.firstName, contact.lastName]
    .filter(Boolean)
    .join(" ");
  const displayName = isDoctorPeer
    ? fullName
      ? `Dr. ${fullName}`
      : "Doctor"
    : fullName || "Patient";
  const relationshipLabel =
    contact.relationship === "CARE_TEAM" ? "Care team" : "Friend";

  return (
    <button
      type="button"
      disabled={disabled}
      onClick={onSelect}
      className="hover:bg-canvas/70 focus-visible:ring-primary/40 flex w-full cursor-pointer items-center gap-3 rounded-2xl px-3 py-2.5 text-left transition-colors focus-visible:ring-2 focus-visible:outline-none disabled:cursor-not-allowed disabled:opacity-50"
    >
      <Avatar
        src={pictureSrc}
        firstName={contact.firstName}
        lastName={contact.lastName}
        alt={displayName}
        className="h-10 w-10 text-sm"
      />
      <div className="min-w-0 flex-1">
        <p className="font-heading text-ink truncate text-sm font-bold">
          {displayName}
        </p>
        <p className="text-ink/55 text-xs">{relationshipLabel}</p>
      </div>
    </button>
  );
}

export default function NewConversationPopover({
  conversations,
  onSelectConversation,
}: {
  conversations: DoctorChatConversation[];
  onSelectConversation: (conversationId: string) => void;
}) {
  const { role } = useAuth();
  const [isOpen, setIsOpen] = useState(false);
  const containerRef = useRef<HTMLDivElement>(null);
  const contacts = useChatContacts(isOpen);
  const openConversation = useOpenConversation();

  const isDoctorPeer = role === "PATIENT";
  const heading = isDoctorPeer ? "Choose a doctor" : "Choose a patient";

  useEffect(() => {
    if (!isOpen) return;

    const handlePointerDown = (event: MouseEvent) => {
      if (
        containerRef.current &&
        !containerRef.current.contains(event.target as Node)
      ) {
        setIsOpen(false);
      }
    };
    const handleKeyDown = (event: KeyboardEvent) => {
      if (event.key === "Escape") setIsOpen(false);
    };

    document.addEventListener("mousedown", handlePointerDown);
    document.addEventListener("keydown", handleKeyDown);
    return () => {
      document.removeEventListener("mousedown", handlePointerDown);
      document.removeEventListener("keydown", handleKeyDown);
    };
  }, [isOpen]);

  const handleSelectContact = (targetUserId: string) => {
    const existing = conversations.find((conversation) =>
      conversation.participants.some(
        (participant) => participant.userId === targetUserId,
      ),
    );
    if (existing) {
      onSelectConversation(existing.id);
      setIsOpen(false);
      return;
    }

    openConversation.mutate(targetUserId, {
      onSuccess: (created) => {
        onSelectConversation(created.id);
        setIsOpen(false);
      },
    });
  };

  return (
    <div ref={containerRef} className="relative">
      <Button
        type="button"
        size="sm"
        aria-expanded={isOpen}
        aria-haspopup="dialog"
        onClick={() => {
          openConversation.reset();
          setIsOpen((prev) => !prev);
        }}
        className="gap-1.5"
      >
        <Plus size={16} aria-hidden="true" />
        New conversation
      </Button>

      {isOpen && (
        <div
          role="dialog"
          aria-label={heading}
          className="border-border absolute right-0 z-20 mt-2 w-80 overflow-hidden rounded-3xl border bg-white shadow-lg"
        >
          <div className="border-border flex items-center justify-between border-b px-4 py-3">
            <h2 className="font-heading text-ink text-sm font-bold">
              {heading}
            </h2>
            <button
              type="button"
              aria-label="Close"
              onClick={() => setIsOpen(false)}
              className="text-ink/50 hover:bg-canvas hover:text-ink cursor-pointer rounded-full p-1 transition-colors"
            >
              <X size={16} aria-hidden="true" />
            </button>
          </div>

          <div className="max-h-72 overflow-y-auto p-2">
            {openConversation.isError && (
              <p
                role="alert"
                className="bg-status-severe-bg text-status-severe-text mx-2 mb-2 rounded-xl px-3 py-2 text-xs"
              >
                Couldn&apos;t start this conversation. Please try again.
              </p>
            )}

            {contacts.isPending && (
              <Pending rows={3} label="Loading contacts" />
            )}

            {contacts.isError && (
              <div className="space-y-2 p-4 text-center">
                <p role="alert" className="text-ink/70 text-xs">
                  Couldn&apos;t load your contacts.
                </p>
                <Button
                  size="sm"
                  variant="outline"
                  onClick={() => void contacts.refetch()}
                >
                  Retry
                </Button>
              </div>
            )}

            {contacts.isSuccess &&
              (contacts.data.length === 0 ? (
                <p className="text-ink/55 px-4 py-6 text-center text-xs">
                  {isDoctorPeer
                    ? "No doctors in your care team or friends yet."
                    : "No patients available to chat with yet."}
                </p>
              ) : (
                <ul className="space-y-1">
                  {contacts.data.map((contact) => (
                    <li key={contact.userId}>
                      <ContactRow
                        contact={contact}
                        isDoctorPeer={isDoctorPeer}
                        disabled={openConversation.isPending}
                        onSelect={() => handleSelectContact(contact.userId)}
                      />
                    </li>
                  ))}
                </ul>
              ))}
          </div>
        </div>
      )}
    </div>
  );
}
