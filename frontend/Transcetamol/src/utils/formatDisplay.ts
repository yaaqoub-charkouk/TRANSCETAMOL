import { addDaysIso } from "./appointmentTime";

export function formatLabel(value: string): string {
  return (
    value.charAt(0).toUpperCase() +
    value.slice(1).toLowerCase().replaceAll("_", " ")
  );
}

export function formatFullName(
  firstName?: string | null,
  lastName?: string | null,
  fallback = "Unnamed",
): string {
  const full = [firstName?.trim(), lastName?.trim()].filter(Boolean).join(" ");
  return full || fallback;
}

export function formatDate(value: string): string {
  const localValue = /^\d{4}-\d{2}-\d{2}$/.test(value)
    ? value + "T00:00:00"
    : value;
  return new Date(localValue).toLocaleDateString();
}

export function formatDashboardDate(value: string): string {
  const date = value.split("T")[0];
  return new Date(`${date}T00:00:00`).toLocaleDateString("en-GB", {
    day: "2-digit",
    month: "short",
    year: "numeric",
  });
}

export function formatTime(value: string): string {
  return value.split("T")[1].slice(0, 5);
}

export function formatTimeRange(start: string, end: string): string {
  const sameDay = start.slice(0, 10) === end.slice(0, 10);
  return sameDay
    ? `${formatTime(start)} - ${formatTime(end)}`
    : `${formatTime(start)} - ${formatDashboardDate(end)}, ${formatTime(end)}`;
}

export function toLocalDateRangeBounds(
  fromDate?: string,
  toDate?: string,
): { from?: string; to?: string } {
  const isIsoDate = (value: string) => /^\d{4}-\d{2}-\d{2}$/.test(value);
  const from =
    fromDate && isIsoDate(fromDate) ? `${fromDate}T00:00:00` : undefined;
  const to =
    toDate && isIsoDate(toDate)
      ? `${addDaysIso(toDate, 1)}T00:00:00`
      : undefined;

  return { from, to };
}
