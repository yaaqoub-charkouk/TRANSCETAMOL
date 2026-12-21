import { zodResolver } from "@hookform/resolvers/zod";
import { useQueryClient } from "@tanstack/react-query";
import { AlertCircle } from "lucide-react";
import { useId } from "react";
import { useForm, useWatch } from "react-hook-form";
import { z } from "zod";
import { useSubmitFamilyRequest } from "../../../hooks/useFamily";
import { ApiError } from "../../../services/api";
import type { ResponsibleChild } from "../../../types/family";
import Button from "../../ui/Button";
import Dialog from "../../ui/Dialog";
import { formatChildName } from "./formatChildName";

const MAX_REASON_LENGTH = 2000;

const requestRemovalSchema = z.object({
  reason: z
    .string()
    .trim()
    .min(1, "Please provide a reason for removing this link")
    .max(
      MAX_REASON_LENGTH,
      `Reason must be ${MAX_REASON_LENGTH} characters or less`,
    ),
});

type RequestRemovalFormValues = z.infer<typeof requestRemovalSchema>;

function getRemovalErrorMessage(error: Error): string {
  if (error instanceof ApiError) {
    if (error.status === 409) {
      return "This family link no longer exists. Your children list has been refreshed.";
    }
    if (error.status === 400) {
      return "Please enter a valid reason and try again.";
    }
  }
  return "Couldn't submit your removal request. Please try again.";
}

export interface RequestRemovalDialogProps {
  child: ResponsibleChild | null;
  onClose: () => void;
}

export default function RequestRemovalDialog({
  child,
  onClose,
}: RequestRemovalDialogProps) {
  const reasonId = useId();
  const queryClient = useQueryClient();
  const mutation = useSubmitFamilyRequest();

  const {
    register,
    handleSubmit,
    reset,
    control,
    formState: { errors },
  } = useForm<RequestRemovalFormValues>({
    resolver: zodResolver(requestRemovalSchema),
    defaultValues: { reason: "" },
  });

  const reasonValue = useWatch({ control, name: "reason" }) ?? "";
  const isSubmitting = mutation.isPending;

  const handleClose = () => {
    if (isSubmitting) return;
    reset();
    mutation.reset();
    onClose();
  };

  const onSubmit = (values: RequestRemovalFormValues) => {
    if (!child) return;

    mutation.mutate(
      {
        type: "REMOVE_LINK",
        childId: child.patientId,
        reason: values.reason.trim(),
      },
      {
        onSuccess: () => {
          reset();
          mutation.reset();
          onClose();
        },
        onError: (error) => {
          if (error instanceof ApiError && error.status === 409) {
            void queryClient.invalidateQueries({
              queryKey: ["family", "children"],
            });
          }
        },
      },
    );
  };

  const childName = child
    ? formatChildName(child.patientFirstName, child.patientLastName)
    : "";

  return (
    <Dialog
      open={child !== null}
      onClose={handleClose}
      title="Request link removal"
      description={
        <>
          Explain why you want to remove{" "}
          <span className="text-ink font-semibold">{childName}</span> from your
          family list. An administrator will review your request.
        </>
      }
      preventClose={isSubmitting}
    >
      <form onSubmit={handleSubmit(onSubmit)} className="space-y-5" noValidate>
          <div>
            <div className="mb-1.5 flex items-center justify-between gap-2">
              <label
                htmlFor={reasonId}
                className="text-ink/70 text-xs font-semibold"
              >
                Reason
              </label>
              <span className="text-ink/45 text-xs">
                {reasonValue.length} / {MAX_REASON_LENGTH}
              </span>
            </div>

            <textarea
              id={reasonId}
              rows={4}
              maxLength={MAX_REASON_LENGTH}
              disabled={isSubmitting}
              aria-invalid={Boolean(errors.reason)}
              aria-describedby={errors.reason ? `${reasonId}-error` : undefined}
              placeholder="For example: child has reached adulthood or custody has changed..."
              className={`text-ink w-full resize-none rounded-xl border bg-white px-4 py-3 text-sm transition-colors outline-none ${
                errors.reason
                  ? "border-red-500 focus:border-red-500"
                  : "border-border hover:border-primary focus:border-primary"
              }`}
              {...register("reason")}
            />

            {errors.reason?.message && (
              <span
                id={`${reasonId}-error`}
                className="mt-1.5 block text-xs font-medium text-red-500"
              >
                {errors.reason.message}
              </span>
            )}
          </div>

          {mutation.isError && (
            <div
              role="alert"
              className="bg-status-severe-bg text-status-severe-text flex items-start gap-2 rounded-xl px-3.5 py-2.5 text-xs font-medium"
            >
              <AlertCircle
                size={15}
                aria-hidden="true"
                className="mt-0.5 shrink-0"
              />
              <span>{getRemovalErrorMessage(mutation.error)}</span>
            </div>
          )}

          <div className="border-border flex items-center justify-end gap-3 border-t pt-4">
            <Button
              type="button"
              variant="outline"
              size="md"
              disabled={isSubmitting}
              onClick={handleClose}
            >
              Cancel
            </Button>
            <Button
              type="submit"
              variant="primary"
              size="md"
              disabled={isSubmitting}
            >
              {isSubmitting ? "Submitting..." : "Submit removal request"}
            </Button>
          </div>
        </form>
    </Dialog>
  );
}
