import { useMutation, useQueryClient } from "@tanstack/react-query";
import { type ReactNode, useState } from "react";
import { toast } from "react-toastify";
import Button from "../../components/ui/Button";
import Dialog from "../../components/ui/Dialog";
import Input from "../../components/ui/Input";
import { ApiError, secureFetch } from "../../services/api";
import { getAdminErrorMessage } from "./adminReviewApi";

export function Decision({
  label,
  path,
  body = {},
  field,
  minimum = 1,
  limit = 2000,
  danger,
  disabled,
  confirm,
  patch,
  children,
}: {
  label: string;
  path: string;
  body?: Record<string, unknown>;
  field?: "reason" | "comment";
  minimum?: number;
  limit?: number;
  danger?: boolean;
  disabled?: boolean;
  confirm?: string;
  patch?: boolean;
  children?: ReactNode;
}) {
  const [open, setOpen] = useState(false);
  const [text, setText] = useState("");
  const [confirmation, setConfirmation] = useState("");
  const client = useQueryClient();

  const mutation = useMutation({
    mutationFn: async () => {
      const data = {
        ...body,
        ...(field ? { [field]: text.trim() } : {}),
        ...(confirm ? { confirmation } : {}),
      };
      await secureFetch(path, {
        method: patch ? "PATCH" : "POST",
        body: JSON.stringify(data),
      });
    },
    onSuccess: () => {
      setOpen(false);
      toast.success("Decision saved");
    },
    onSettled: () => {
      void client.invalidateQueries({ queryKey: ["admin-review"] });
      void client.invalidateQueries({ queryKey: ["admin-dashboard"] });
    },
  });

  const error = mutation.error;
  const isConflictError = error instanceof ApiError && error.status === 409;
  const message = getAdminErrorMessage(
    error,
    "Couldn't save the decision. Check the latest status before retrying.",
  );

  const handleOpen = () => {
    mutation.reset();
    setText("");
    setConfirmation("");
    setOpen(true);
  };

  const handleClose = () => {
    if (mutation.isPending) return;
    setOpen(false);
  };

  const triggerVariant = danger
    ? "dangerOutline"
    : field === "reason"
      ? "outline"
      : "primary";

  return (
    <>
      <Button
        type="button"
        size="sm"
        variant={triggerVariant}
        disabled={disabled || mutation.isPending}
        onClick={handleOpen}
      >
        {label}
      </Button>

      <Dialog
        open={open}
        onClose={handleClose}
        title={label}
        description={children || "Confirm this action?"}
        preventClose={mutation.isPending}
        size="md"
      >
        <form
          className="space-y-5"
          onSubmit={(event) => {
            event.preventDefault();
            if (!mutation.isPending) mutation.mutate();
          }}
        >
          {field && (
            <label className="text-ink block text-sm font-semibold">
              {field === "reason" ? "Reason" : "Comment"}{" "}
              {minimum === 0
                ? "(optional)"
                : minimum > 1
                  ? `(at least ${minimum} characters)`
                  : ""}
              <textarea
                rows={4}
                value={text}
                onChange={(event) => {
                  setText(event.target.value);
                  if (mutation.isError) mutation.reset();
                }}
                maxLength={limit}
                required={minimum > 0}
                disabled={mutation.isPending}
                className="border-border focus:border-primary mt-2 w-full rounded-xl border p-3 font-normal outline-none"
              />
            </label>
          )}

          {confirm && (
            <Input
              label={`Type ${confirm} to confirm`}
              value={confirmation}
              onChange={(event) => {
                setConfirmation(event.target.value);
                if (mutation.isError) mutation.reset();
              }}
              isProfileSettingForm
            />
          )}

          {error && (
            <p role="alert" className="text-status-severe-text text-sm">
              {message}
            </p>
          )}

          <footer className="flex flex-wrap justify-end gap-3">
            <Button
              size="sm"
              type="button"
              variant="ghost"
              disabled={mutation.isPending}
              onClick={handleClose}
            >
              Cancel
            </Button>
            <Button
              size="sm"
              type="submit"
              variant={danger ? "danger" : "primary"}
              disabled={
                mutation.isPending ||
                isConflictError ||
                (Boolean(field) && text.trim().length < minimum) ||
                (Boolean(confirm) && confirm !== confirmation)
              }
            >
              {mutation.isPending ? "Saving..." : "Confirm"}
            </Button>
          </footer>
        </form>
      </Dialog>
    </>
  );
}
