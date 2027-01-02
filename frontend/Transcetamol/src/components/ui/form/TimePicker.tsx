import clsx from "clsx";

type Period = "AM" | "PM";

const HOURS = [1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12];
const MINUTES = ["00", "15", "30", "45"];

function parse24Hour(value: string): {
  hour: number;
  minute: string;
  period: Period;
} {
  const [rawHour, rawMinute] = value.split(":");
  const hour24 = Number(rawHour);
  const minute = rawMinute && /^\d{2}$/.test(rawMinute) ? rawMinute : "00";

  if (Number.isNaN(hour24) || hour24 < 0 || hour24 > 23) {
    return { hour: 9, minute: "00", period: "AM" };
  }

  const period: Period = hour24 >= 12 ? "PM" : "AM";
  const hour = hour24 % 12 === 0 ? 12 : hour24 % 12;
  return { hour, minute, period };
}

function to24Hour(hour12: number, minute: string, period: Period): string {
  const hour24 =
    period === "AM"
      ? hour12 === 12
        ? 0
        : hour12
      : hour12 === 12
        ? 12
        : hour12 + 12;
  return `${String(hour24).padStart(2, "0")}:${minute}`;
}

export interface TimePickerProps {
  value: string;
  onChange: (nextValue: string) => void;
  ariaLabel: string;
  disabled?: boolean;
  surface?: "canvas" | "white";
}

export default function TimePicker({
  value,
  onChange,
  ariaLabel,
  disabled = false,
  surface = "canvas",
}: TimePickerProps) {
  const { hour, minute, period } = parse24Hour(value);
  const minuteOptions = MINUTES.includes(minute)
    ? MINUTES
    : [...MINUTES, minute].sort();

  const update = (nextHour: number, nextMinute: string, nextPeriod: Period) => {
    onChange(to24Hour(nextHour, nextMinute, nextPeriod));
  };

  return (
    <div
      role="group"
      aria-label={ariaLabel}
      className={clsx(
        "border-border hover:border-primary focus-within:border-primary inline-flex items-center gap-1 rounded-xl border px-2 py-1.5 text-sm transition-colors",
        surface === "white" ? "bg-white" : "bg-canvas",
        disabled && "opacity-60",
      )}
    >
      <select
        aria-label={`${ariaLabel} hour`}
        disabled={disabled}
        value={hour}
        onChange={(event) => update(Number(event.target.value), minute, period)}
        className="text-ink cursor-pointer bg-transparent px-1 py-0.5 font-medium outline-none disabled:cursor-not-allowed"
      >
        {HOURS.map((h) => (
          <option key={h} value={h}>
            {h}
          </option>
        ))}
      </select>

      <span className="text-ink/40 font-semibold" aria-hidden="true">
        :
      </span>

      <select
        aria-label={`${ariaLabel} minute`}
        disabled={disabled}
        value={minute}
        onChange={(event) => update(hour, event.target.value, period)}
        className="text-ink cursor-pointer bg-transparent px-1 py-0.5 font-medium outline-none disabled:cursor-not-allowed"
      >
        {minuteOptions.map((m) => (
          <option key={m} value={m}>
            {m}
          </option>
        ))}
      </select>

      <div className="bg-border/60 ml-1 inline-flex rounded-lg p-0.5">
        {(["AM", "PM"] as const).map((option) => (
          <button
            key={option}
            type="button"
            disabled={disabled}
            aria-pressed={period === option}
            onClick={() => update(hour, minute, option)}
            className={clsx(
              "cursor-pointer rounded-md px-2 py-0.5 text-xs font-semibold transition-colors disabled:cursor-not-allowed",
              period === option
                ? "bg-primary text-white"
                : "text-ink/60 hover:text-ink",
            )}
          >
            {option}
          </button>
        ))}
      </div>
    </div>
  );
}
