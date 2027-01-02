import { zodResolver } from "@hookform/resolvers/zod";
import { useEffect } from "react";
import { useForm } from "react-hook-form";
import { z } from "zod";
import type { CreateDiagnosisPayload } from "../../../../types/consultation";
import type { DiagnosisResponse } from "../../../../types/medical";
import Button from "../../../ui/Button";
import Input from "../../../ui/Input";
import Select from "../../../ui/Select";

const diagnosisSchema = z.object({
  code: z.string().optional(),
  label: z.string().trim().min(1, "Diagnosis label is required"),
  description: z.string().optional(),
  status: z.enum(["SUSPECTED", "CONFIRMED", "RULED_OUT"]),
  severity: z.enum(["", "MILD", "MODERATE", "SEVERE"]),
  primary: z.boolean(),
});

type DiagnosisFormValues = z.infer<typeof diagnosisSchema>;

export interface DiagnosisFormProps {
  initialDiagnosis: DiagnosisResponse | null;
  otherPrimaryExists: boolean;
  isSaving: boolean;
  errorMessage: string | null;
  onCancel: () => void;
  onSubmitPayload: (payload: CreateDiagnosisPayload) => void;
  onDirtyChange?: (isDirty: boolean) => void;
}

export default function DiagnosisForm({
  initialDiagnosis,
  otherPrimaryExists,
  isSaving,
  errorMessage,
  onCancel,
  onSubmitPayload,
  onDirtyChange,
}: DiagnosisFormProps) {
  const {
    register,
    handleSubmit,
    formState: { errors, isDirty },
  } = useForm<DiagnosisFormValues>({
    resolver: zodResolver(diagnosisSchema),
    defaultValues: {
      code: initialDiagnosis?.code ?? "",
      label: initialDiagnosis?.label ?? "",
      description: initialDiagnosis?.description ?? "",
      status: initialDiagnosis?.status ?? "SUSPECTED",
      severity: initialDiagnosis?.severity ?? "",
      primary: initialDiagnosis?.primary ?? false,
    },
  });

  useEffect(() => {
    onDirtyChange?.(isDirty);
  }, [onDirtyChange, isDirty]);

  useEffect(() => {
    return () => {
      onDirtyChange?.(false);
    };
  }, [onDirtyChange]);

  const onSubmit = (values: DiagnosisFormValues) => {
    onSubmitPayload({
      code: values.code?.trim() || null,
      label: values.label,
      description: values.description?.trim() || null,
      status: values.status,
      severity: values.severity === "" ? null : values.severity,
      primary: otherPrimaryExists ? false : values.primary,
    });
  };

  return (
    <form
      onSubmit={handleSubmit(onSubmit)}
      className="border-border bg-canvas/70 space-y-4 rounded-2xl border p-4"
      noValidate
    >
      <h3 className="font-heading text-ink text-sm font-bold">
        {initialDiagnosis ? "Edit diagnosis" : "Add diagnosis"}
      </h3>

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
        <Input
          label="ICD-10 code"
          isProfileSettingForm
          disabled={isSaving}
          error={errors.code?.message}
          {...register("code")}
        />
        <div className="sm:col-span-2">
          <Input
            label="Label *"
            isProfileSettingForm
            disabled={isSaving}
            error={errors.label?.message}
            {...register("label")}
          />
        </div>
      </div>

      <div>
        <label
          htmlFor="diagnosis-description"
          className="text-ink/70 mb-1.5 block text-xs font-semibold"
        >
          Description
        </label>
        <textarea
          id="diagnosis-description"
          rows={2}
          disabled={isSaving}
          placeholder="Optional supporting clinical context..."
          className="border-border hover:border-primary focus:border-primary text-ink w-full rounded-xl border bg-white px-4 py-3 text-sm transition-colors outline-none disabled:opacity-60"
          {...register("description")}
        />
      </div>

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
        <Select
          label="Status *"
          isProfileSettingForm
          disabled={isSaving}
          error={errors.status?.message}
          {...register("status")}
        >
          <option value="SUSPECTED">Suspected</option>
          <option value="CONFIRMED">Confirmed</option>
          <option value="RULED_OUT">Ruled out</option>
        </Select>

        <Select
          label="Severity"
          isProfileSettingForm
          disabled={isSaving}
          error={errors.severity?.message}
          {...register("severity")}
        >
          <option value="">Unspecified</option>
          <option value="MILD">Mild</option>
          <option value="MODERATE">Moderate</option>
          <option value="SEVERE">Severe</option>
        </Select>
      </div>

      <div className="space-y-1">
        <label className="text-ink inline-flex cursor-pointer items-center gap-2 text-sm font-medium">
          <input
            type="checkbox"
            disabled={isSaving || otherPrimaryExists}
            className="accent-primary h-4 w-4 rounded"
            {...register("primary")}
          />
          Primary diagnosis
        </label>
        {otherPrimaryExists && (
          <p className="text-ink/55 text-xs">
            Another diagnosis is already marked as primary. Unmark it first to
            switch primary diagnosis.
          </p>
        )}
      </div>

      {errorMessage && (
        <p role="alert" className="text-sm font-medium text-red-600">
          {errorMessage}
        </p>
      )}

      <div className="flex justify-end gap-2.5 pt-1">
        <Button
          type="button"
          variant="outline"
          size="sm"
          disabled={isSaving}
          onClick={onCancel}
        >
          Cancel
        </Button>
        <Button type="submit" variant="primary" size="sm" disabled={isSaving}>
          {isSaving
            ? "Saving..."
            : initialDiagnosis
              ? "Save changes"
              : "Add diagnosis"}
        </Button>
      </div>
    </form>
  );
}
