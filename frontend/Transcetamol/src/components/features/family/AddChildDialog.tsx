import { zodResolver } from "@hookform/resolvers/zod";
import { AlertCircle, FileText, Upload, X } from "lucide-react";
import { type ChangeEvent, useEffect, useId, useRef } from "react";
import { Controller, useForm, useWatch } from "react-hook-form";
import { z } from "zod";
import { useSubmitAddChildRequest } from "../../../hooks/useFamily";
import { ApiError } from "../../../services/api";
import Button from "../../ui/Button";
import Dialog from "../../ui/Dialog";
import DatePicker from "../../ui/form/DatePicker";
import Input from "../../ui/Input";
import Select from "../../ui/Select";

const MAX_FILE_SIZE_BYTES = 50 * 1024 * 1024; // 50 MB

const ALLOWED_PROOF_TYPES = [
  "image/jpeg",
  "image/png",
  "image/gif",
  "application/pdf",
  "application/msword",
  "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
] as const;

const ACCEPT_PROOF_ATTR = ALLOWED_PROOF_TYPES.join(",");

function formatLocalIsoDate(date: Date): string {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, "0");
  const day = String(date.getDate()).padStart(2, "0");
  return `${year}-${month}-${day}`;
}

function getYesterdayDate(): Date {
  const date = new Date();
  date.setDate(date.getDate() - 1);
  return date;
}

const addChildSchema = z.object({
  firstName: z
    .string()
    .trim()
    .min(1, "First name is required")
    .max(100, "First name must be 100 characters or less"),
  lastName: z
    .string()
    .trim()
    .min(1, "Last name is required")
    .max(100, "Last name must be 100 characters or less"),
  dateOfBirth: z
    .string()
    .regex(/^\d{4}-\d{2}-\d{2}$/, "Date of birth is required")
    .refine(
      (value) => value < formatLocalIsoDate(new Date()),
      "Date of birth must be in the past",
    ),
  relationship: z.enum(["FATHER", "MOTHER", "GUARDIAN"], {
    error: "Please select a relationship",
  }),
  proofFile: z
    .custom<File>((val) => val instanceof File, {
      error: "Please attach a proof document",
    })
    .refine((file) => file.size > 0, "Selected file is empty")
    .refine(
      (file) => file.size <= MAX_FILE_SIZE_BYTES,
      "File must be 50 MB or smaller",
    )
    .refine(
      (file) =>
        (ALLOWED_PROOF_TYPES as readonly string[]).includes(file.type),
      "Unsupported file type. Use PDF, Word, JPEG, PNG, or GIF",
    ),
});

type AddChildFormValues = z.infer<typeof addChildSchema>;

function getSubmitErrorMessage(error: Error): string {
  if (error instanceof ApiError) {
    if (error.status === 400) {
      return "Please check the child details and proof document, then try again.";
    }
    if (error.status === 413) {
      return "The proof document is too large. Please upload a file up to 50 MB.";
    }
  }
  return "Couldn't submit your request. Please try again.";
}

export interface AddChildDialogProps {
  open: boolean;
  onClose: () => void;
  onSuccess: () => void;
}

export default function AddChildDialog({
  open,
  onClose,
  onSuccess,
}: AddChildDialogProps) {
  const fileInputId = useId();
  const fileInputRef = useRef<HTMLInputElement>(null);

  const mutation = useSubmitAddChildRequest();
  const {
    register,
    handleSubmit,
    setValue,
    reset,
    control,
    formState: { errors },
  } = useForm<AddChildFormValues>({
    resolver: zodResolver(addChildSchema),
    defaultValues: {
      firstName: "",
      lastName: "",
      dateOfBirth: "",
      relationship: "MOTHER",
    },
  });

  const selectedFile = useWatch({ control, name: "proofFile" });
  const isSubmitting = mutation.isPending;

  useEffect(() => {
    if (!open && fileInputRef.current) {
      fileInputRef.current.value = "";
    }
  }, [open]);

  const handleClose = () => {
    if (isSubmitting) return;
    reset();
    mutation.reset();
    onClose();
  };

  const handleFileChange = (event: ChangeEvent<HTMLInputElement>) => {
    const file = event.target.files?.[0];
    if (!file) return;
    setValue("proofFile", file, { shouldValidate: true });
  };

  const handleClearFile = () => {
    setValue("proofFile", undefined as unknown as File, {
      shouldValidate: true,
    });
    if (fileInputRef.current) {
      fileInputRef.current.value = "";
    }
  };

  const onSubmit = (values: AddChildFormValues) => {
    mutation.mutate(values, {
      onSuccess: () => {
        reset();
        mutation.reset();
        onClose();
        onSuccess();
      },
    });
  };

  return (
    <Dialog
      open={open}
      onClose={handleClose}
      title="Add a child"
      description="Submit your child's details and proof document for administrator review."
      preventClose={isSubmitting}
    >
      <form
        onSubmit={handleSubmit(onSubmit)}
        className="flex min-h-144 flex-col gap-5"
        noValidate
      >
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <Input
              label="First name"
              isProfileSettingForm
              maxLength={100}
              disabled={isSubmitting}
              error={errors.firstName?.message}
              {...register("firstName")}
            />
            <Input
              label="Last name"
              isProfileSettingForm
              maxLength={100}
              disabled={isSubmitting}
              error={errors.lastName?.message}
              {...register("lastName")}
            />
          </div>

          <div className="grid grid-cols-1 items-end gap-4 sm:grid-cols-2">
            <Controller
              control={control}
              name="dateOfBirth"
              render={({ field }) => (
                <DatePicker
                  label="Date of birth"
                  value={field.value}
                  onChange={field.onChange}
                  onBlur={field.onBlur}
                  error={errors.dateOfBirth?.message}
                  toDate={getYesterdayDate()}
                />
              )}
            />
            <Select
              label="Relationship"
              isProfileSettingForm
              disabled={isSubmitting}
              error={errors.relationship?.message}
              {...register("relationship")}
            >
              <option value="MOTHER">Mother</option>
              <option value="FATHER">Father</option>
              <option value="GUARDIAN">Guardian</option>
            </Select>
          </div>

          <div className="flex flex-1 flex-col">
            <label
              htmlFor={fileInputId}
              className="text-ink/70 mb-2 block text-xs font-semibold"
            >
              Proof document
            </label>
            <input
              id={fileInputId}
              ref={fileInputRef}
              type="file"
              accept={ACCEPT_PROOF_ATTR}
              disabled={isSubmitting}
              onChange={handleFileChange}
              className="sr-only"
            />

            {selectedFile ? (
              <div className="border-border bg-canvas flex items-center justify-between gap-3 rounded-xl border px-4 py-3">
                <div className="flex min-w-0 items-center gap-2.5">
                  <FileText
                    size={18}
                    aria-hidden="true"
                    className="text-primary shrink-0"
                  />
                  <div className="min-w-0">
                    <p className="text-ink truncate text-sm font-medium">
                      {selectedFile.name}
                    </p>
                    <p className="text-ink/50 text-xs">
                      {(selectedFile.size / 1024 / 1024).toFixed(2)} MB
                    </p>
                  </div>
                </div>
                <button
                  type="button"
                  onClick={handleClearFile}
                  disabled={isSubmitting}
                  aria-label="Remove proof document"
                  className="text-ink/50 hover:text-ink cursor-pointer rounded-full p-1 transition-colors disabled:opacity-50"
                >
                  <X size={16} aria-hidden="true" />
                </button>
              </div>
            ) : (
              <label
                htmlFor={fileInputId}
                className="border-border hover:border-primary bg-canvas/60 flex flex-1 cursor-pointer flex-col items-center justify-center gap-1.5 rounded-xl border border-dashed px-4 py-5 text-center transition-colors"
              >
                <Upload
                  size={20}
                  aria-hidden="true"
                  className="text-primary"
                />
                <span className="text-ink text-sm font-semibold">
                  Upload birth certificate or custody proof
                </span>
                <span className="text-ink/50 text-xs">
                  PDF, Word, JPEG, PNG, or GIF (max 50 MB)
                </span>
              </label>
            )}

            {errors.proofFile?.message && (
              <span className="mt-1.5 block text-xs font-medium text-red-500">
                {errors.proofFile.message}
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
              <span>{getSubmitErrorMessage(mutation.error)}</span>
            </div>
          )}

          <div className="border-border mt-auto flex items-center justify-end gap-3 border-t pt-4">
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
              {isSubmitting ? "Submitting..." : "Submit request"}
            </Button>
          </div>
        </form>
    </Dialog>
  );
}
