export function resolveSafeTimeZone(timeZone?: string | null): string {
  if (timeZone) {
    try {
      new Intl.DateTimeFormat("en-US", { timeZone });
      return timeZone;
    } catch {
      return Intl.DateTimeFormat().resolvedOptions().timeZone || "UTC";
    }
  }
  return Intl.DateTimeFormat().resolvedOptions().timeZone || "UTC";
}

function getZonedDayStartIso(isoDate: string, timeZone: string): string {
  const [year, month, day] = isoDate.split("-").map(Number);
  const utcMidnight = Date.UTC(year, month - 1, day);

  const offsetMsAt = (ms: number) => {
    const parts = new Intl.DateTimeFormat("en-US", {
      timeZone,
      year: "numeric",
      month: "2-digit",
      day: "2-digit",
      hour: "2-digit",
      minute: "2-digit",
      second: "2-digit",
      hourCycle: "h23",
    }).formatToParts(new Date(ms));
    const v = Object.fromEntries(parts.map((p) => [p.type, Number(p.value)]));
    const zonedAsUtc = Date.UTC(
      v.year,
      v.month - 1,
      v.day,
      v.hour === 24 ? 0 : v.hour,
      v.minute,
      v.second,
    );
    return zonedAsUtc - Math.floor(ms / 1000) * 1000;
  };

  const firstPass = utcMidnight - offsetMsAt(utcMidnight);
  return new Date(utcMidnight - offsetMsAt(firstPass)).toISOString();
}

export function getTodayInTimeZone(timeZone: string, now = new Date()): string {
  return new Intl.DateTimeFormat("en-CA", {
    timeZone,
    year: "numeric",
    month: "2-digit",
    day: "2-digit",
  }).format(now);
}

export function addDaysIso(isoDate: string, days: number): string {
  const [year, month, day] = isoDate.split("-").map(Number);
  return new Date(Date.UTC(year, month - 1, day + days))
    .toISOString()
    .slice(0, 10);
}

export function getZonedDateRangeBounds(
  fromDate: string,
  toDate: string,
  timeZone: string,
): { from: string; to: string } {
  return {
    from: getZonedDayStartIso(fromDate, timeZone),
    to: getZonedDayStartIso(addDaysIso(toDate, 1), timeZone),
  };
}

export function formatAppointmentDate(
  isoInstant: string,
  timeZone: string,
): string {
  return new Intl.DateTimeFormat("en-GB", {
    timeZone,
    day: "2-digit",
    month: "short",
    year: "numeric",
  }).format(new Date(isoInstant));
}

export function formatAppointmentTimeRange(
  startIso: string,
  endIso: string,
  timeZone: string,
): string {
  const timeFmt = new Intl.DateTimeFormat("en-GB", {
    timeZone,
    hour: "2-digit",
    minute: "2-digit",
    hour12: false,
  });
  const startDate = getTodayInTimeZone(timeZone, new Date(startIso));
  const endDate = getTodayInTimeZone(timeZone, new Date(endIso));
  const startTime = timeFmt.format(new Date(startIso));
  const endTime = timeFmt.format(new Date(endIso));

  return startDate === endDate
    ? `${startTime} - ${endTime}`
    : `${startTime} - ${formatAppointmentDate(endIso, timeZone)}, ${endTime}`;
}

export function formatAppointmentDateTime(
  isoInstant: string,
  timeZone: string,
): string {
  return new Intl.DateTimeFormat("en-GB", {
    timeZone,
    day: "2-digit",
    month: "short",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
    hour12: false,
  }).format(new Date(isoInstant));
}
