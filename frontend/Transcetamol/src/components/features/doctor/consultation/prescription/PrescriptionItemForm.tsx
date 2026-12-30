import { zodResolver } from "@hookform/resolvers/zod";
import { ChevronDown, ChevronUp } from "lucide-react";
import { useState } from "react";
import { useForm, useWatch } from "react-hook-form";
import { z } from "zod";
import type { CreatePrescriptionItemPayload } from "../../../../../types/consultation";
import type { PrescriptionItemResponse } from "../../../../../types/medical";
import Button from "../../../../ui/Button";
import Input from "../../../../ui/Input";
import Select from "../../../../ui/Select";
import {
  PRESCRIPTION_ITEM_TYPES,
  PRESCRIPTION_TYPE_CONFIG,
  type PrescriptionOptionalField,
} from "./prescriptionItemConfig";

const optionalNumberString = z
  .string()
  .optional()
  .refine(
    (val) => !val || val.trim() === "" || !Number.isNaN(Number(val)),
    "Must be a valid number",
  );

const itemSchema = z.object({
  type: z.enum([
    "MEDICATION",
    "LAB_TEST",
    "IMAGING",
    "DIET",
    "PHYSIOTHERAPY",
    "LIFESTYLE",
    "REFERRAL",
  ]),
  label: z.string().trim().min(1, "Item name is required"),
  details: z.string().optional(),
  dosage: z.string().optional(),
  dosageUnit: z.string().optional(),
  frequency: z.string().optional(),
  duration: z.string().optional(),
  route: z.string().optional(),
  quantity: optionalNumberString,
  instructions: z.string().optional(),
  priority: optionalNumberString,
});

type ItemFormValues = z.infer<typeof itemSchema>;

function toNullableText(value?: string): string | null {
  const trimmed = value?.trim();
  return trimmed ? trimmed : null;
}

function toNullableNumber(value?: string): number | null {
  const trimmed = value?.trim();
  if (!trimmed) return null;
  const parsed = Number(trimmed);
  return Number.isNaN(parsed) ? null : parsed;
}

export interface PrescriptionItemFormProps {
  initialItem: PrescriptionItemResponse | null;
  isSaving: boolean;
  errorMessage: string | null;
  onCancel: () => void;
  onSubmitPayload: (payload: CreatePrescriptionItemPayload) => void;
}

export default function PrescriptionItemForm({
  initialItem,
  isSaving,
  errorMessage,
  onCancel,
  onSubmitPayload,
}: PrescriptionItemFormProps) {
  const [showMore, setShowMore] = useState(() =>
    initialItem
      ? PRESCRIPTION_TYPE_CONFIG[initialItem.type].moreFields.some(
          (field) => initialItem[field] !== null && initialItem[field] !== "",
        )
      : false,
  );

  const {
    register,
    handleSubmit,
    control,
    formState: { errors },
  } = useForm<ItemFormValues>({
    resolver: zodResolver(itemSchema),
    shouldUnregister: true,
    defaultValues: {
      type: initialItem?.type ?? "MEDICATION",
      label: initialItem?.label ?? "",
      details: initialItem?.details ?? "",
      dosage: initialItem?.dosage ?? "",
      dosageUnit: initialItem?.dosageUnit ?? "",
      frequency: initialItem?.frequency ?? "",
      duration: initialItem?.duration ?? "",
      route: initialItem?.route ?? "",
      quantity:
        initialItem?.quantity !== null && initialItem?.quantity !== undefined
          ? String(initialItem.quantity)
          : "",
      instructions: initialItem?.instructions ?? "",
      priority:
        initialItem?.priority !== null && initialItem?.priority !== undefined
          ? String(initialItem.priority)
          : "",
    },
  });

  const selectedType = useWatch({ control, name: "type" });
  const typeConfig = PRESCRIPTION_TYPE_CONFIG[selectedType];
  const visibleFields = new Set<PrescriptionOptionalField>([
    ...typeConfig.primaryFields,
    ...(showMore ? typeConfig.moreFields : []),
  ]);

  const onSubmit = (values: ItemFormValues) => {
    onSubmitPayload({
      type: values.type,
      label: values.label,
      details: toNullableText(values.details),
      dosage: toNullableText(values.dosage),
      dosageUnit: toNullableText(values.dosageUnit),
      frequency: toNullableText(values.frequency),
      duration: toNullableText(values.duration),
      route: toNullableText(values.route),
      quantity: toNullableNumber(values.quantity),
      instructions: toNullableText(values.instructions),
      priority: toNullableNumber(values.priority),
    });
  };

  return (
    <form
      onSubmit={handleSubmit(onSubmit)}
      className="border-border bg-canvas/70 space-y-4 rounded-2xl border p-4"
      noValidate
    >
      <h3 className="font-heading text-ink text-sm font-bold">
        {initialItem ? "Edit item" : "Add prescription item"}
      </h3>

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-3">
        <Select
          label="Type *"
          isProfileSettingForm
          disabled={isSaving}
          error={errors.type?.message}
          {...register("type")}
        >
          {PRESCRIPTION_ITEM_TYPES.map((itemType) => (
            <option key={itemType} value={itemType}>
              {PRESCRIPTION_TYPE_CONFIG[itemType].label}
            </option>
          ))}
        </Select>

        <div className="sm:col-span-2">
          <Input
            label="Item name *"
            isProfileSettingForm
            disabled={isSaving}
            error={errors.label?.message}
            {...register("label")}
          />
          <p className="text-ink/45 mt-1 text-xs">{typeConfig.placeholder}</p>
        </div>
      </div>

      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2 lg:grid-cols-3">
        {visibleFields.has("dosage") && (
          <Input
            label="Dosage"
            isProfileSettingForm
            disabled={isSaving}
            {...register("dosage")}
          />
        )}
        {visibleFields.has("dosageUnit") && (
          <Input
            label="Unit (e.g., mg, mL)"
            isProfileSettingForm
            disabled={isSaving}
            {...register("dosageUnit")}
          />
        )}
        {visibleFields.has("frequency") && (
          <Input
            label="Frequency"
            isProfileSettingForm
            disabled={isSaving}
            {...register("frequency")}
          />
        )}
        {visibleFields.has("duration") && (
          <Input
            label="Duration"
            isProfileSettingForm
            disabled={isSaving}
            {...register("duration")}
          />
        )}
        {visibleFields.has("route") && (
          <Input
            label="Route (e.g., Oral)"
            isProfileSettingForm
            disabled={isSaving}
            {...register("route")}
          />
        )}
        {visibleFields.has("quantity") && (
          <Input
            label="Quantity"
            type="number"
            min="0"
            step="any"
            isProfileSettingForm
            disabled={isSaving}
            error={errors.quantity?.message}
            {...register("quantity")}
          />
        )}
        {visibleFields.has("priority") && (
          <Input
            label="Priority"
            type="number"
            min="1"
            step="1"
            isProfileSettingForm
            disabled={isSaving}
            error={errors.priority?.message}
            {...register("priority")}
          />
        )}
      </div>

      {visibleFields.has("details") && (
        <div>
          <label
            htmlFor="prescription-item-details"
            className="text-ink/70 mb-1.5 block text-xs font-semibold"
          >
            Details
          </label>
          <textarea
            id="prescription-item-details"
            rows={2}
            disabled={isSaving}
            placeholder="Specific parameters, target region, or clinical notes..."
            className="border-border hover:border-primary focus:border-primary text-ink w-full rounded-xl border bg-white px-4 py-3 text-sm transition-colors outline-none disabled:opacity-60"
            {...register("details")}
          />
        </div>
      )}

      {visibleFields.has("instructions") && (
        <div>
          <label
            htmlFor="prescription-item-instructions"
            className="text-ink/70 mb-1.5 block text-xs font-semibold"
          >
            Instructions
          </label>
          <textarea
            id="prescription-item-instructions"
            rows={2}
            disabled={isSaving}
            placeholder="Patient guidance (e.g., take after meals, fasting required)..."
            className="border-border hover:border-primary focus:border-primary text-ink w-full rounded-xl border bg-white px-4 py-3 text-sm transition-colors outline-none disabled:opacity-60"
            {...register("instructions")}
          />
        </div>
      )}

      {typeConfig.moreFields.length > 0 && (
        <Button
          type="button"
          variant="ghost"
          size="xs"
          onClick={() => setShowMore((prev) => !prev)}
          className="text-primary gap-1 px-2"
        >
          {showMore ? (
            <>
              <ChevronUp size={14} aria-hidden="true" />
              Fewer options
            </>
          ) : (
            <>
              <ChevronDown size={14} aria-hidden="true" />
              More options
            </>
          )}
        </Button>
      )}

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
          {isSaving ? "Saving..." : initialItem ? "Save item" : "Add item"}
        </Button>
      </div>
    </form>
  );
}
