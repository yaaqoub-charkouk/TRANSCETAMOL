import { AlertCircle, Check, RefreshCw } from "lucide-react";
import { useState } from "react";
import { useDebouncedValue } from "../../../../hooks/useDebouncedValue";
import {
  getSecretaryErrorMessage,
  useAssignSecretary,
  useSearchSecretaries,
} from "../../../../hooks/useDoctorSecretaries";
import {
  formatSecretaryName,
  type SecretarySearchResult,
} from "../../../../types/secretary";
import Button from "../../../ui/Button";
import Dialog from "../../../ui/Dialog";
import Pending from "../../../ui/Pending";
import { SearchBar } from "../../../ui/SearchBar";
import PersonAvatar from "../../appointments/PersonAvatar";

export interface AssignSecretaryDialogProps {
  open: boolean;
  activeSecretaryIds: Set<string>;
  onClose: () => void;
  onAssigned: (secretaryName: string) => void;
}

export default function AssignSecretaryDialog({
  open,
  activeSecretaryIds,
  onClose,
  onAssigned,
}: AssignSecretaryDialogProps) {
  const [searchInput, setSearchInput] = useState("");
  const [selected, setSelected] = useState<SecretarySearchResult | null>(null);
  const debouncedQuery = useDebouncedValue(searchInput.trim(), 250);

  const searchQuery = useSearchSecretaries(open ? debouncedQuery : "");
  const assignMutation = useAssignSecretary();

  const candidates = (searchQuery.data ?? []).filter(
    (candidate) => !activeSecretaryIds.has(candidate.id),
  );

  const resetAndClose = () => {
    if (assignMutation.isPending) return;
    setSearchInput("");
    setSelected(null);
    assignMutation.reset();
    onClose();
  };

  const handleAssign = () => {
    if (!selected || assignMutation.isPending) return;
    const displayName = formatSecretaryName(
      selected.firstName,
      selected.lastName,
    );
    assignMutation.mutate(selected.id, {
      onSuccess: () => {
        setSearchInput("");
        setSelected(null);
        assignMutation.reset();
        onClose();
        onAssigned(displayName);
      },
    });
  };

  return (
    <Dialog
      open={open}
      onClose={resetAndClose}
      title="Assign secretary"
      description="Search for a secretary account by name or email to grant workspace access."
      preventClose={assignMutation.isPending}
    >
      <section className="space-y-4">
        <SearchBar
          value={searchInput}
          onChange={(event) => {
            setSearchInput(event.target.value);
            assignMutation.reset();
          }}
          placeholder="Search secretary by name or email..."
          aria-label="Search secretary by name or email"
          className="border-border bg-canvas rounded-2xl"
        />

        <section
          aria-label="Secretary search results"
          className="border-border bg-canvas/50 max-h-72 overflow-y-auto rounded-2xl border p-2"
        >
          {debouncedQuery.length === 0 ? (
            <p className="text-ink/55 px-3 py-6 text-center text-sm">
              Type a name or email to search available secretaries.
            </p>
          ) : searchQuery.isPending ? (
            <Pending rows={3} label="Searching secretaries" />
          ) : searchQuery.isError ? (
            <section className="flex flex-col items-center gap-3 px-3 py-5 text-center">
              <p role="alert" className="text-ink/75 text-sm">
                Couldn&apos;t search secretaries right now.
              </p>
              <Button
                type="button"
                variant="outline"
                size="xs"
                disabled={searchQuery.isFetching}
                onClick={() => void searchQuery.refetch()}
                className="gap-1.5 bg-white"
              >
                <RefreshCw size={13} aria-hidden="true" />
                {searchQuery.isFetching ? "Retrying..." : "Retry"}
              </Button>
            </section>
          ) : candidates.length === 0 ? (
            <p className="text-ink/55 px-3 py-6 text-center text-sm">
              No available secretaries match &quot;{debouncedQuery}&quot;.
            </p>
          ) : (
            <ul className="space-y-1">
              {candidates.map((candidate) => {
                const fullName = formatSecretaryName(
                  candidate.firstName,
                  candidate.lastName,
                );
                const isSelected = selected?.id === candidate.id;

                return (
                  <li key={candidate.id}>
                    <Button
                      type="button"
                      variant="ghost"
                      size="sm"
                      disabled={assignMutation.isPending}
                      onClick={() => {
                        setSelected(candidate);
                        assignMutation.reset();
                      }}
                      aria-pressed={isSelected}
                      className={`w-full justify-between gap-3 px-3 py-2.5 text-left font-normal ${
                        isSelected
                          ? "bg-primary/10 ring-primary/35 ring-1"
                          : "hover:bg-white"
                      }`}
                    >
                      <span className="flex min-w-0 items-center gap-3">
                        <PersonAvatar
                          profilePictureId={candidate.profilePictureId}
                          firstName={candidate.firstName}
                          lastName={candidate.lastName}
                          alt={fullName}
                          className="h-9 w-9 text-xs"
                        />
                        <span className="min-w-0">
                          <span className="text-ink block truncate text-sm font-semibold">
                            {fullName}
                          </span>
                          <span className="text-ink/55 block truncate text-xs">
                            {candidate.email}
                          </span>
                        </span>
                      </span>

                      {isSelected && (
                        <span className="bg-primary inline-flex h-5 w-5 shrink-0 items-center justify-center rounded-full text-white">
                          <Check size={12} aria-hidden="true" />
                        </span>
                      )}
                    </Button>
                  </li>
                );
              })}
            </ul>
          )}
        </section>

        {assignMutation.isError && (
          <p
            role="alert"
            className="bg-status-severe-bg text-status-severe-text flex items-start gap-2 rounded-xl px-3.5 py-2.5 text-xs font-medium"
          >
            <AlertCircle
              size={15}
              aria-hidden="true"
              className="mt-0.5 shrink-0"
            />
            <span>
              {getSecretaryErrorMessage(
                assignMutation.error,
                "Couldn't assign this secretary. Please try again.",
              )}
            </span>
          </p>
        )}

        <footer className="border-border flex items-center justify-end gap-3 border-t pt-4">
          <Button
            type="button"
            variant="outline"
            size="sm"
            disabled={assignMutation.isPending}
            onClick={resetAndClose}
          >
            Cancel
          </Button>
          <Button
            type="button"
            variant="primary"
            size="sm"
            disabled={!selected || assignMutation.isPending}
            onClick={handleAssign}
          >
            {assignMutation.isPending ? "Assigning..." : "Assign secretary"}
          </Button>
        </footer>
      </section>
    </Dialog>
  );
}
