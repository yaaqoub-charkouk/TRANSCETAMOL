import { useState, useRef, useEffect, useId } from "react";
import { DayPicker } from "react-day-picker";
import { CalendarIcon, ChevronLeftIcon, ChevronRightIcon } from "lucide-react";

export interface DatePickerProps {
  label?: string;
  error?: string;
  value?: string;
  onChange?: (value: string) => void;
  onBlur?: () => void;
  id?: string;
  placeholder?: string;
  fromDate?: Date;
  toDate?: Date;
}

function toDateFormat(iso: string | undefined): Date | undefined {
  if (!iso) return undefined;
  const d = new Date(iso + "T00:00:00");
  return isNaN(d.getTime()) ? undefined : d;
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

export default function DatePicker({
  label,
  error,
  value,
  onChange,
  onBlur,
  id: idProp,
  placeholder = "Select a date",
  fromDate,
  toDate,
}: DatePickerProps) {
  const [open, setOpen] = useState(false);
  const containerRef = useRef<HTMLDivElement>(null);
  const fallbackId = useId();
  const id = idProp || fallbackId;

  const selected = toDateFormat(value);

  // Close the calendar on outside click
  useEffect(() => {
    const handler = (e: MouseEvent) => {
      if (
        containerRef.current &&
        !containerRef.current.contains(e.target as Node)
      ) {
        setOpen(false);
        onBlur?.();
      }
    };
    if (open) document.addEventListener("mousedown", handler);
    return () => document.removeEventListener("mousedown", handler);
  }, [open, onBlur]);

  const handleSelect = (date: Date | undefined) => {
    if (date) {
      onChange?.(toIso(date));
      setOpen(false);
      onBlur?.();
    }
  };

  const borderCls = error
    ? "border-red-500 focus-within:border-red-500"
    : "border-border hover:border-primary focus-within:border-primary";

  return (
    <div className="w-full" ref={containerRef}>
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
        onClick={() => setOpen((open) => !open)}
        className={`bg-canvas text-ink flex w-full items-center justify-between rounded-xl border px-4 py-3 text-sm transition-colors outline-none ${borderCls} ${
          !selected ? "text-ink/40" : ""
        }`}
        aria-haspopup="dialog"
        aria-expanded={open}
      >
        <span>{selected ? formatDisplay(selected) : placeholder}</span>
        <CalendarIcon className="text-ink/40 h-4 w-4 shrink-0" />
      </button>

      {open && (
        <div
          role="dialog"
          aria-label="Date picker"
          className="border-border absolute z-50 mt-2 overflow-hidden rounded-2xl border bg-white shadow-xl"
        >
          <DayPicker
            mode="single"
            selected={selected}
            defaultMonth={selected}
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
              selected:
                "[&>button]:bg-primary [&>button]:text-white [&>button]:font-bold [&>button]:hover:bg-primary",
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
