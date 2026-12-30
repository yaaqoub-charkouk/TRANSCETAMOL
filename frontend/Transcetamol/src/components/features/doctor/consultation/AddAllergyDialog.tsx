import { zodResolver } from "@hookform/resolvers/zod";
import { useEffect } from "react";
import { Controller, useForm } from "react-hook-form";
import { z } from "zod";
import { useCreateAllergy } from "../../../../hooks/useConsultationWorkspace";
import Button from "../../../ui/Button";
import Dialog from "../../../ui/Dialog";
import DatePicker from "../../../ui/form/DatePicker";
import Input from "../../../ui/Input";
import Select from "../../../ui/Select";

const allergySchema = z.object({
  allergen: z.string().trim().min(1, "Allergen is required"),
  allergyType: z.enum(["FOOD", "MEDICATION", "ENVIRONMENTAL", "OTHER"]),
  reaction: z.string().trim().min(1, "Reaction is required"),
  severity: z.enum(["MILD", "MODERATE", "SEVERE"]),
  clinicalStatus: z.enum(["ACTIVE", "RESOLVED"]),
  verificationStatus: z.enum(["SUSPECTED", "CONFIRMED"]),
  discoveredAt: z.string().optional(),
  notes: z.string().optional(),
});

type AllergyFormValues = z.infer<typeof allergySchema>;

const defaultValues: AllergyFormValues = {
  allergen: "",
  allergyType: "MEDICATION",
  reaction: "",
  severity: "MODERATE",
  clinicalStatus: "ACTIVE",
  verificationStatus: "CONFIRMED",
  discoveredAt: "",
  notes: "",
};

export interface AddAllergyDialogProps {
  open: boolean;
  onClose: () => void;
  consultationId: string;
  patientId: string;
}

export default function AddAllergyDialog({
  open,
  onClose,
  consultationId,
  patientId,
}: AddAllergyDialogProps) {
  "use no memo";

  const createAllergy = useCreateAllergy(consultationId, patientId);
  const { reset: resetMutation } = createAllergy;

  const {
    register,
    control,
    handleSubmit,
    reset,
    formState: { errors },
  } = useForm<AllergyFormValues>({
    resolver: zodResolver(allergySchema),
    defaultValues,
  });

  useEffect(() => {
    if (!open) {
      reset(defaultValues);
      resetMutation();
    }
  }, [open, reset, resetMutation]);

  const onSubmit = (values: AllergyFormValues) => {
    createAllergy.mutate(
      {
        allergen: values.allergen,
        allergyType: values.allergyType,
        reaction: values.reaction,
        severity: values.severity,
        clinicalStatus: values.clinicalStatus,
        verificationStatus: values.verificationStatus,
        discoveredAt: values.discoveredAt
          ? `${values.discoveredAt}T00:00:00`
          : null,
        notes: values.notes?.trim() || null,
      },
      {
        onSuccess: () => {
          onClose();
        },
      },
    );
  };

  return (
    <Dialog
      open={open}
      onClose={onClose}
      title="Add allergy"
      description="Record a new allergy in this patient's medical folder."
      preventClose={createAllergy.isPending}
      size="lg"
    >
      <form
        onSubmit={handleSubmit(onSubmit)}
        className="flex min-h-144 flex-col gap-4"
      >
        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
          <Input
            label="Allergen *"
            isProfileSettingForm
            error={errors.allergen?.message}
            {...register("allergen")}
          />
          <Select
            label="Type *"
            isProfileSettingForm
            error={errors.allergyType?.message}
            {...register("allergyType")}
          >
            <option value="MEDICATION">Medication</option>
            <option value="FOOD">Food</option>
            <option value="ENVIRONMENTAL">Environmental</option>
            <option value="OTHER">Other</option>
          </Select>
        </div>

        <div className="grid grid-cols-1 items-start gap-4 sm:grid-cols-2">
          <div className="sm:pt-5">
            <Input
              label="Reaction *"
              isProfileSettingForm
              error={errors.reaction?.message}
              {...register("reaction")}
            />
          </div>
          <Controller
            control={control}
            name="discoveredAt"
            render={({ field }) => (
              <div className="relative space-y-1">
                <DatePicker
                  label="Discovered date"
                  placeholder="Optional date"
                  value={field.value}
                  onChange={field.onChange}
                  onBlur={field.onBlur}
                  error={errors.discoveredAt?.message}
                  toDate={new Date()}
                />
                {field.value && (
                  <Button
                    type="button"
                    variant="ghost"
                    size="xs"
                    onClick={() => field.onChange("")}
                    className="text-ink/55 px-1"
                  >
                    Clear date
                  </Button>
                )}
              </div>
            )}
          />
        </div>

        <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
          <Select
            label="Severity *"
            isProfileSettingForm
            error={errors.severity?.message}
            {...register("severity")}
          >
            <option value="MILD">Mild</option>
            <option value="MODERATE">Moderate</option>
            <option value="SEVERE">Severe</option>
          </Select>

          <Select
            label="Clinical status *"
            isProfileSettingForm
            error={errors.clinicalStatus?.message}
            {...register("clinicalStatus")}
          >
            <option value="ACTIVE">Active</option>
            <option value="RESOLVED">Resolved</option>
          </Select>

          <Select
            label="Verification *"
            isProfileSettingForm
            error={errors.verificationStatus?.message}
            {...register("verificationStatus")}
          >
            <option value="CONFIRMED">Confirmed</option>
            <option value="SUSPECTED">Suspected</option>
          </Select>
        </div>

        <div className="flex flex-1 flex-col">
          <label
            htmlFor="allergy-notes"
            className="text-ink/70 mb-1.5 block text-xs font-semibold"
          >
            Notes
          </label>
          <textarea
            id="allergy-notes"
            rows={3}
            placeholder="Optional clinical details..."
            className="border-border hover:border-primary focus:border-primary text-ink w-full flex-1 rounded-xl border bg-white px-4 py-3 text-sm transition-colors outline-none"
            {...register("notes")}
          />
        </div>

        {createAllergy.isError && (
          <p role="alert" className="text-sm font-medium text-red-600">
            {createAllergy.error.message || "Couldn't add allergy."}
          </p>
        )}

        <div className="mt-auto flex justify-end gap-3 pt-2">
          <Button
            type="button"
            variant="outline"
            size="sm"
            onClick={onClose}
            disabled={createAllergy.isPending}
          >
            Cancel
          </Button>
          <Button
            type="submit"
            variant="primary"
            size="sm"
            disabled={createAllergy.isPending}
          >
            {createAllergy.isPending ? "Adding..." : "Add allergy"}
          </Button>
        </div>
      </form>
    </Dialog>
  );
}
