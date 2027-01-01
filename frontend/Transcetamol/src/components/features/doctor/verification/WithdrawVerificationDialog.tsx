import { zodResolver } from "@hookform/resolvers/zod";
import { AlertCircle } from "lucide-react";
import { useId } from "react";
import { useForm } from "react-hook-form";
import { z } from "zod";
import {
  getVerificationErrorMessage,
  useWithdrawVerificationApplication,
} from "../../../../hooks/useDoctorVerification";
import Button from "../../../ui/Button";
import Dialog from "../../../ui/Dialog";

const withdrawSchema = z.object({
  reason: z.string().max(500, "Reason must be 500 characters or less"),
});

type WithdrawFormValues = z.infer<typeof withdrawSchema>;

export interface WithdrawVerificationDialogProps {
  open: boolean;
  applicationId: string | null;
  onClose: () => void;
}

export default function WithdrawVerificationDialog({
  open,
  applicationId,
  onClose,
}: WithdrawVerificationDialogProps) {
  "use no memo";

  const reasonId = useId();
  const withdrawMutation = useWithdrawVerificationApplication();

  const {
    register,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<WithdrawFormValues>({
    resolver: zodResolver(withdrawSchema),
    defaultValues: { reason: "" },
  });

  const handleClose = () => {
    if (withdrawMutation.isPending) return;
    reset();
    withdrawMutation.reset();
    onClose();
  };

  const onSubmit = (values: WithdrawFormValues) => {
    if (!applicationId) return;
    const trimmedReason = values.reason.trim();
    withdrawMutation.mutate(
      {
        applicationId,
        reason: trimmedReason || undefined,
      },
      {
        onSuccess: () => {
          reset();
          withdrawMutation.reset();
          onClose();
        },
      },
    );
  };

  return (
    <Dialog
      open={open}
      onClose={handleClose}
      title="Withdraw verification application"
      description="Withdrawing closes your current verification case. You can create a new draft application afterwards."
      preventClose={withdrawMutation.isPending}
    >
      <form onSubmit={handleSubmit(onSubmit)} className="space-y-4" noValidate>
        <section className="space-y-1.5">
          <label
            htmlFor={reasonId}
            className="text-ink/70 block text-xs font-semibold"
          >
            Reason (optional)
          </label>
          <textarea
            id={reasonId}
            rows={3}
            maxLength={500}
            disabled={withdrawMutation.isPending}
            placeholder="e.g. Need to replace an incorrect document..."
            className="border-border bg-canvas text-ink placeholder:text-ink/40 focus:border-primary w-full rounded-xl border px-3.5 py-2.5 text-sm focus:outline-none disabled:opacity-60"
            {...register("reason")}
          />
          {errors.reason?.message && (
            <p role="alert" className="text-xs font-medium text-red-600">
              {errors.reason.message}
            </p>
          )}
        </section>

        {withdrawMutation.isError && (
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
              {getVerificationErrorMessage(
                withdrawMutation.error,
                "Couldn't withdraw your application. Please try again.",
              )}
            </span>
          </p>
        )}

        <footer className="border-border flex items-center justify-end gap-3 border-t pt-4">
          <Button
            type="button"
            variant="outline"
            size="sm"
            disabled={withdrawMutation.isPending}
            onClick={handleClose}
          >
            Cancel
          </Button>
          <Button
            type="submit"
            variant="danger"
            size="sm"
            disabled={withdrawMutation.isPending}
          >
            {withdrawMutation.isPending
              ? "Withdrawing..."
              : "Withdraw application"}
          </Button>
        </footer>
      </form>
    </Dialog>
  );
}
