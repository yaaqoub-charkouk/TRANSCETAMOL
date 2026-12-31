import { CalendarIcon, ChevronLeftIcon, ChevronRightIcon } from "lucide-react";
import { useEffect, useId, useRef, useState } from "react";
import { DayPicker, type DateRange } from "react-day-picker";

export interface IsoDateRange {
  from: string;
  to: string;
}

export interface DateRangePickerProps {
  label?: string;
  error?: string;
  value?: IsoDateRange;
  onChange?: (value: IsoDateRange) => void;
  onBlur?: () => void;
  id?: string;
  placeholder?: string;
  fromDate?: Date;
  toDate?: Date;
  disabled?: boolean;
  classname?: string;
}

function toDateFormat(iso: string | undefined): Date | undefined {
  if (!iso) return undefined;
  const parsed = new Date(`${iso}T00:00:00`);
  return Number.isNaN(parsed.getTime()) ? undefined : parsed;
}

function toIso(date: Date): string {
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, "0");
  const d = String(date.getDate()).padStart(2, "0");
  return `${y}-${m}-${d}`;
}

function formatDisplay(date: Date | undefined): string {
  if (!date) return "";
  return date.toLocaleDateString("en-GB");
}

export default function DateRangePicker({
  label,
  error,
  value,
  onChange,
  onBlur,
  id: idProp,
  placeholder = "Select date or range",
  fromDate,
  toDate,
  disabled = false,
  classname,
}: DateRangePickerProps) {
  const [open, setOpen] = useState(false);
  const containerRef = useRef<HTMLDivElement>(null);
  const fallbackId = useId();
  const id = idProp || fallbackId;

  const selectedFrom = toDateFormat(value?.from);
  const selectedTo = toDateFormat(value?.to);
  const selected: DateRange | undefined = selectedFrom
    ? { from: selectedFrom, to: selectedTo ?? selectedFrom }
    : undefined;

  useEffect(() => {
    const handler = (event: MouseEvent) => {
      if (
        containerRef.current &&
        !containerRef.current.contains(event.target as Node)
      ) {
        setOpen(false);
        onBlur?.();
      }
    };
    if (open) document.addEventListener("mousedown", handler);
    return () => document.removeEventListener("mousedown", handler);
  }, [open, onBlur]);

  const handleSelect = (range: DateRange | undefined) => {
    if (!range?.from) {
      onChange?.({ from: "", to: "" });
      return;
    }
    const fromIso = toIso(range.from);
    const toIsoValue = range.to ? toIso(range.to) : fromIso;
    onChange?.({ from: fromIso, to: toIsoValue });
  };

  const displayLabel = selectedFrom
    ? selectedTo && toIso(selectedTo) !== toIso(selectedFrom)
      ? `${formatDisplay(selectedFrom)} - ${formatDisplay(selectedTo)}`
      : formatDisplay(selectedFrom)
    : placeholder;

  const borderCls = error
    ? "border-red-500 focus-within:border-red-500"
    : "border-border hover:border-primary focus-within:border-primary";

  return (
    <div className="relative w-full" ref={containerRef}>
      {label && (
        <label
          htmlFor={id}
          className={`pointer-events-none mb-1.5 block text-xs font-medium transition-colors ${
            error ? "text-red-500" : "text-ink/60"
          }`}
        >
          {label}
        </label>
      )}

      <button
        id={id}
        type="button"
        disabled={disabled}
        onClick={() => setOpen((prev) => !prev)}
        className={`bg-canvas text-ink flex w-full cursor-pointer items-center justify-between rounded-xl border px-4 py-3 text-sm transition-colors outline-none disabled:cursor-not-allowed disabled:opacity-60 ${borderCls} ${
          !selectedFrom ? "text-ink/40" : ""
        } ${classname}`}
        aria-haspopup="dialog"
        aria-expanded={open}
      >
        <span className="truncate">{displayLabel}</span>
        <CalendarIcon className="text-ink/40 h-4 w-4 shrink-0" />
      </button>

      {open && (
        <div
          role="dialog"
          aria-label="Date range picker"
          className="border-border absolute z-50 mt-2 overflow-hidden rounded-2xl border bg-white shadow-xl"
        >
          <DayPicker
            mode="range"
            selected={selected}
            defaultMonth={selectedFrom}
            onSelect={handleSelect}
            captionLayout="dropdown"
            startMonth={fromDate}
            endMonth={toDate}
            disabled={[
              ...(fromDate ? [{ before: fromDate }] : []),
              ...(toDate ? [{ after: toDate }] : []),
            ]}
            showOutsideDays
            classNames={{
              root: "p-4",
              months: "flex flex-col",
              month: "flex flex-col gap-4",
              month_caption: "flex items-center justify-between px-1",
              caption_label: "hidden",
              dropdowns: "flex gap-2 items-center",
              dropdown:
                "bg-canvas text-ink border border-border hover:border-primary focus:border-primary rounded-lg px-2 py-1 text-sm font-medium outline-none cursor-pointer transition-colors",
              dropdown_root: "relative flex items-center",
              nav: "flex items-center gap-1",
              button_previous:
                "text-ink/50 hover:text-primary hover:bg-primary/10 flex h-7 w-7 items-center justify-center rounded-lg transition-colors",
              button_next:
                "text-ink/50 hover:text-primary hover:bg-primary/10 flex h-7 w-7 items-center justify-center rounded-lg transition-colors",
              weeks: "flex flex-col gap-1",
              weekdays: "flex",
              weekday: "text-ink/40 w-9 text-center text-xs font-medium",
              week: "flex",
              day: "relative flex h-9 w-9 items-center justify-center",
              day_button:
                "text-ink hover:bg-primary/10 hover:text-primary h-9 w-9 rounded-lg text-sm transition-colors outline-none focus-visible:ring-2 focus-visible:ring-primary",
              range_start:
                "[&>button]:bg-primary [&>button]:text-white [&>button]:font-bold [&>button]:hover:bg-primary",
              range_end:
                "[&>button]:bg-primary [&>button]:text-white [&>button]:font-bold [&>button]:hover:bg-primary",
              range_middle:
                "[&>button]:bg-primary/15 [&>button]:text-primary [&>button]:font-semibold [&>button]:hover:bg-primary/25",
              today:
                "[&>button]:font-bold [&>button]:border [&>button]:border-primary [&>button]:text-primary",
              outside: "[&>button]:text-ink/25",
              disabled:
                "[&>button]:text-ink/20 [&>button]:cursor-not-allowed [&>button]:hover:bg-transparent",
            }}
            components={{
              Chevron: ({ orientation }) =>
                orientation === "left" ? (
                  <ChevronLeftIcon className="h-4 w-4" />
                ) : (
                  <ChevronRightIcon className="h-4 w-4" />
                ),
            }}
          />
          <div className="border-border flex items-center justify-between border-t px-4 py-2.5">
            <button
              type="button"
              onClick={() => onChange?.({ from: "", to: "" })}
              className="text-ink/60 hover:text-ink cursor-pointer text-xs font-semibold"
            >
              Clear
            </button>
            <button
              type="button"
              onClick={() => {
                setOpen(false);
                onBlur?.();
              }}
              className="text-primary cursor-pointer text-xs font-semibold hover:underline"
            >
              Done
            </button>
          </div>
        </div>
      )}

      {error && (
        <span className="mt-1.5 block text-xs font-medium text-red-500">
          {error}
        </span>
      )}
    </div>
  );
}
