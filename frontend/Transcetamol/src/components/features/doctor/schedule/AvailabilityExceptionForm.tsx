import { zodResolver } from "@hookform/resolvers/zod";
import { Controller, useForm, useWatch } from "react-hook-form";
import { z } from "zod";
import type { AvailabilityExceptionItem } from "../../../../types/schedule";
import Button from "../../../ui/Button";
import DateRangePicker from "../../../ui/form/DateRangePicker";
import TimePicker from "../../../ui/form/TimePicker";
import Input from "../../../ui/Input";
import Select from "../../../ui/Select";

const MAX_RANGE_DAYS = 60;

function expandDateRange(fromIso: string, toIso: string): string[] {
  const start = new Date(`${fromIso}T00:00:00`);
  const end = new Date(`${toIso || fromIso}T00:00:00`);
  if (
    Number.isNaN(start.getTime()) ||
    Number.isNaN(end.getTime()) ||
    start > end
  ) {
    return [];
  }
  const dates: string[] = [];
  const cursor = new Date(start);
  while (cursor <= end && dates.length <= MAX_RANGE_DAYS) {
    const y = cursor.getFullYear();
    const m = String(cursor.getMonth() + 1).padStart(2, "0");
    const d = String(cursor.getDate()).padStart(2, "0");
    dates.push(`${y}-${m}-${d}`);
    cursor.setDate(cursor.getDate() + 1);
  }
  return dates;
}

const exceptionSchema = z
  .object({
    dateRange: z
      .object({
        from: z.string().min(1, "Please select a date or range"),
        to: z.string(),
      })
      .refine(
        (range) =>
          expandDateRange(range.from, range.to).length <= MAX_RANGE_DAYS,
        `Select at most ${MAX_RANGE_DAYS} days at once`,
      ),
    type: z.enum(["CLOSED", "SPECIAL"]),
    fullDay: z.boolean(),
    startTime: z.string(),
    endTime: z.string(),
    reason: z.string().trim().min(1, "Reason is required"),
  })
  .refine(
    (values) =>
      (values.type === "CLOSED" && values.fullDay) ||
      (Boolean(values.startTime) &&
        Boolean(values.endTime) &&
        values.startTime < values.endTime),
    {
      message: "Start time must be earlier than end time",
      path: ["endTime"],
    },
  );

type ExceptionFormValues = z.infer<typeof exceptionSchema>;

export interface AvailabilityExceptionFormProps {
  disabled: boolean;
  onCancel: () => void;
  onAdd: (items: AvailabilityExceptionItem[]) => void;
}

export default function AvailabilityExceptionForm({
  disabled,
  onCancel,
  onAdd,
}: AvailabilityExceptionFormProps) {
  const today = new Date();
  const maxDate = new Date(
    today.getFullYear() + 2,
    today.getMonth(),
    today.getDate(),
  );

  const {
    register,
    control,
    handleSubmit,
    formState: { errors },
  } = useForm<ExceptionFormValues>({
    resolver: zodResolver(exceptionSchema),
    defaultValues: {
      dateRange: { from: "", to: "" },
      type: "CLOSED",
      fullDay: true,
      startTime: "09:00",
      endTime: "13:00",
      reason: "",
    },
  });

  const selectedType = useWatch({ control, name: "type" });
  const isFullDay = useWatch({ control, name: "fullDay" });
  const showTimes = selectedType === "SPECIAL" || !isFullDay;

  const onSubmit = (values: ExceptionFormValues) => {
    const startTime =
      values.type === "CLOSED" && values.fullDay ? "00:00" : values.startTime;
    const endTime =
      values.type === "CLOSED" && values.fullDay ? "23:59" : values.endTime;
    const dates = expandDateRange(values.dateRange.from, values.dateRange.to);

    onAdd(
      dates.map((exceptionDate) => ({
        exceptionDate,
        type: values.type,
        startTime,
        endTime,
        reason: values.reason,
      })),
    );
  };

  return (
    <form
      onSubmit={handleSubmit(onSubmit)}
      className="border-border bg-canvas/70 space-y-4 rounded-2xl border p-4"
      noValidate
    >
      <h3 className="font-heading text-ink text-sm font-bold">
        New date exception
      </h3>

      <div className="grid grid-cols-1 items-start gap-4 sm:grid-cols-2">
        <Controller
          control={control}
          name="dateRange"
          render={({ field }) => (
            <DateRangePicker
              label="Date or range *"
              placeholder="Select date or range"
              value={field.value}
              onChange={field.onChange}
              onBlur={field.onBlur}
              fromDate={today}
              toDate={maxDate}
              disabled={disabled}
              error={
                errors.dateRange?.from?.message ?? errors.dateRange?.message
              }
              classname="bg-white"
            />
          )}
        />

        <div className="sm:pt-5">
          <Select
            label="Exception type *"
            isProfileSettingForm
            disabled={disabled}
            error={errors.type?.message}
            {...register("type")}
          >
            <option value="CLOSED">Closed (time off)</option>
            <option value="SPECIAL">Special hours</option>
          </Select>
        </div>
      </div>

      {selectedType === "CLOSED" && (
        <label className="text-ink inline-flex cursor-pointer items-center gap-2 text-sm font-medium">
          <input
            type="checkbox"
            disabled={disabled}
            className="accent-primary h-4 w-4 rounded"
            {...register("fullDay")}
          />
          Full day off (00:00 - 23:59)
        </label>
      )}

      {showTimes && (
        <div className="space-y-1">
          <div className="flex flex-wrap items-center gap-2">
            <Controller
              control={control}
              name="startTime"
              render={({ field }) => (
                <TimePicker
                  ariaLabel="Exception start time"
                  surface="white"
                  disabled={disabled}
                  value={field.value}
                  onChange={field.onChange}
                />
              )}
            />
            <span className="text-ink/45 text-xs font-medium">to</span>
            <Controller
              control={control}
              name="endTime"
              render={({ field }) => (
                <TimePicker
                  ariaLabel="Exception end time"
                  surface="white"
                  disabled={disabled}
                  value={field.value}
                  onChange={field.onChange}
                />
              )}
            />
          </div>
          {errors.endTime?.message && (
            <p role="alert" className="text-xs font-medium text-red-600">
              {errors.endTime.message}
            </p>
          )}
        </div>
      )}

      <Input
        label="Reason *"
        isProfileSettingForm
        disabled={disabled}
        error={errors.reason?.message}
        {...register("reason")}
      />

      <div className="flex justify-end gap-2.5 pt-1">
        <Button
          type="button"
          variant="outline"
          size="sm"
          disabled={disabled}
          onClick={onCancel}
        >
          Cancel
        </Button>
        <Button type="submit" variant="primary" size="sm" disabled={disabled}>
          Add exception
        </Button>
      </div>
    </form>
  );
}
