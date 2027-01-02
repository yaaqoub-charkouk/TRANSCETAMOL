import { AlertCircle } from "lucide-react";
import {
  getSecretaryErrorMessage,
  useRemoveSecretary,
} from "../../../../hooks/useDoctorSecretaries";
import {
  formatSecretaryName,
  type DoctorSecretaryAssignment,
} from "../../../../types/secretary";
import Button from "../../../ui/Button";
import Dialog from "../../../ui/Dialog";

export interface RemoveSecretaryDialogProps {
  assignment: DoctorSecretaryAssignment | null;
  onClose: () => void;
  onRemoved: (secretaryName: string) => void;
}

export default function RemoveSecretaryDialog({
  assignment,
  onClose,
  onRemoved,
}: RemoveSecretaryDialogProps) {
  const removeMutation = useRemoveSecretary();
  const fullName = assignment
    ? formatSecretaryName(
        assignment.secretaryFirstname,
        assignment.secretaryLastname,
      )
    : "";

  const handleClose = () => {
    if (removeMutation.isPending) return;
    removeMutation.reset();
    onClose();
  };

  const handleConfirm = () => {
    if (!assignment || removeMutation.isPending) return;
    removeMutation.mutate(assignment.secretaryId, {
      onSuccess: () => {
        removeMutation.reset();
        onClose();
        onRemoved(fullName);
      },
    });
  };

  return (
    <Dialog
      open={assignment !== null}
      onClose={handleClose}
      title="Remove secretary"
      description={
        assignment
          ? `Are you sure you want to remove ${fullName}? They will immediately lose access to your doctor workspace, and the ended assignment will remain in your history.`
          : undefined
      }
      preventClose={removeMutation.isPending}
      size="md"
    >
      <section className="space-y-4">
        {removeMutation.isError && (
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
                removeMutation.error,
                "Couldn't remove this secretary. Please try again.",
              )}
            </span>
          </p>
        )}

        <footer className="border-border flex items-center justify-end gap-3 border-t pt-4">
          <Button
            type="button"
            variant="outline"
            size="sm"
            disabled={removeMutation.isPending}
            onClick={handleClose}
          >
            Cancel
          </Button>
          <Button
            type="button"
            variant="danger"
            size="sm"
            disabled={removeMutation.isPending}
            onClick={handleConfirm}
          >
            {removeMutation.isPending ? "Removing..." : "Remove secretary"}
          </Button>
        </footer>
      </section>
    </Dialog>
  );
}
