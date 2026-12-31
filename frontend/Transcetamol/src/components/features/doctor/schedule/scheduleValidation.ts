import type {
  ConfiguredDoctorSchedule,
  DayOfWeek,
  DoctorSchedulePayload,
  WeeklyAvailabilityItem,
} from "../../../../types/schedule";
import type { AvailabilityExceptionDraft } from "./AvailabilityExceptionsCard";
import type {
  SchedulePolicyDraft,
  SchedulePolicyErrors,
} from "./SchedulePolicyCard";
import type { WeeklyScheduleDraft } from "./WeeklyAvailabilityCard";

const ALL_DAYS: DayOfWeek[] = [
  "MONDAY",
  "TUESDAY",
  "WEDNESDAY",
  "THURSDAY",
  "FRIDAY",
  "SATURDAY",
  "SUNDAY",
];

const DEFAULT_WORKDAYS: DayOfWeek[] = [
  "MONDAY",
  "TUESDAY",
  "WEDNESDAY",
  "THURSDAY",
  "FRIDAY",
];

export interface ScheduleFormDrafts {
  policy: SchedulePolicyDraft;
  weekly: WeeklyScheduleDraft;
  exceptions: AvailabilityExceptionDraft[];
}

export interface ScheduleValidationErrors {
  policy: SchedulePolicyErrors;
  dayErrors: Partial<Record<DayOfWeek, string>>;
  weeklyError?: string;
  exceptionsError?: string;
}

function emptyWeeklyDraft(): WeeklyScheduleDraft {
  return {
    MONDAY: [],
    TUESDAY: [],
    WEDNESDAY: [],
    THURSDAY: [],
    FRIDAY: [],
    SATURDAY: [],
    SUNDAY: [],
  };
}

function toMinutes(time: string): number {
  const [hours, minutes] = time.split(":").map(Number);
  return hours * 60 + minutes;
}

function parseRequiredNumber(raw: string): number {
  return raw.trim() === "" ? Number.NaN : Number(raw);
}

function hasOverlappingExceptions(
  exceptions: AvailabilityExceptionDraft[],
): boolean {
  const byDate = new Map<string, AvailabilityExceptionDraft[]>();
  for (const item of exceptions) {
    const list = byDate.get(item.exceptionDate) ?? [];
    list.push(item);
    byDate.set(item.exceptionDate, list);
  }
  for (const list of byDate.values()) {
    if (list.length < 2) continue;
    const sorted = [...list].sort((a, b) =>
      a.startTime.localeCompare(b.startTime),
    );
    for (let i = 1; i < sorted.length; i++) {
      if (sorted[i - 1].endTime > sorted[i].startTime) {
        return true;
      }
    }
  }
  return false;
}

export function createInitialScheduleDrafts(
  configured: ConfiguredDoctorSchedule | null,
): ScheduleFormDrafts {
  if (!configured) {
    const weekly = emptyWeeklyDraft();
    for (const day of DEFAULT_WORKDAYS) {
      weekly[day] = [
        { id: crypto.randomUUID(), startTime: "09:00", endTime: "17:00" },
      ];
    }
    return {
      policy: {
        timeZone:
          Intl.DateTimeFormat().resolvedOptions().timeZone ||
          "Africa/Casablanca",
        slotDurationMinutes: "30",
        lateGraceMinutes: "10",
      },
      weekly,
      exceptions: [],
    };
  }

  const weekly = emptyWeeklyDraft();
  for (const item of configured.weeklyAvailability) {
    weekly[item.dayOfWeek].push({
      id: crypto.randomUUID(),
      startTime: item.startTime,
      endTime: item.endTime,
    });
  }
  for (const day of ALL_DAYS) {
    weekly[day].sort((a, b) => a.startTime.localeCompare(b.startTime));
  }

  const exceptions = [...configured.availabilityExceptions]
    .sort((a, b) => a.exceptionDate.localeCompare(b.exceptionDate))
    .map((item) => ({ ...item, id: crypto.randomUUID() }));

  return {
    policy: {
      timeZone: configured.policy.timeZone,
      slotDurationMinutes: String(configured.policy.slotDurationMinutes),
      lateGraceMinutes: String(configured.policy.lateGraceMinutes),
    },
    weekly,
    exceptions,
  };
}

export function validateAndBuildSchedulePayload(drafts: ScheduleFormDrafts): {
  payload: DoctorSchedulePayload | null;
  errors: ScheduleValidationErrors;
} {
  const errors: ScheduleValidationErrors = { policy: {}, dayErrors: {} };

  const timeZone = drafts.policy.timeZone.trim();
  const slotDuration = parseRequiredNumber(drafts.policy.slotDurationMinutes);
  const lateGrace = parseRequiredNumber(drafts.policy.lateGraceMinutes);

  if (!timeZone) {
    errors.policy.timeZone = "Time zone is required";
  }
  if (
    !Number.isInteger(slotDuration) ||
    slotDuration < 5 ||
    slotDuration > 240
  ) {
    errors.policy.slotDurationMinutes =
      "Enter a whole number between 5 and 240";
  }
  if (!Number.isInteger(lateGrace) || lateGrace < 0 || lateGrace > 120) {
    errors.policy.lateGraceMinutes = "Enter a whole number between 0 and 120";
  }

  const weeklyAvailability: WeeklyAvailabilityItem[] = [];
  for (const day of ALL_DAYS) {
    const shifts = drafts.weekly[day];
    if (shifts.length === 0) continue;

    const sorted = [...shifts].sort((a, b) =>
      a.startTime.localeCompare(b.startTime),
    );
    for (let i = 0; i < sorted.length; i++) {
      const current = sorted[i];
      if (!current.startTime || !current.endTime) {
        errors.dayErrors[day] =
          "Enter both start and end times for every shift.";
        break;
      }
      if (current.startTime >= current.endTime) {
        errors.dayErrors[day] = "Start time must be earlier than end time.";
        break;
      }
      if (
        Number.isInteger(slotDuration) &&
        slotDuration >= 5 &&
        toMinutes(current.endTime) - toMinutes(current.startTime) < slotDuration
      ) {
        errors.dayErrors[day] =
          `Each shift must be at least ${slotDuration} minutes long.`;
        break;
      }
      if (i > 0 && sorted[i - 1].endTime > current.startTime) {
        errors.dayErrors[day] = "Shifts on this day cannot overlap.";
        break;
      }
      weeklyAvailability.push({
        dayOfWeek: day,
        startTime: current.startTime,
        endTime: current.endTime,
      });
    }
  }

  if (weeklyAvailability.length === 0) {
    errors.weeklyError = "Enable at least one working day and shift.";
  }

  if (drafts.exceptions.length === 0) {
    errors.exceptionsError = "Add at least one date exception."; // Todo: whether we should allow a 0 exception days.
  } else if (hasOverlappingExceptions(drafts.exceptions)) {
    errors.exceptionsError = "Exceptions on the same date cannot overlap.";
  }

  const hasErrors =
    Object.keys(errors.policy).length > 0 ||
    Object.keys(errors.dayErrors).length > 0 ||
    Boolean(errors.weeklyError) ||
    Boolean(errors.exceptionsError);

  if (hasErrors) {
    return { payload: null, errors };
  }

  return {
    payload: {
      policy: {
        timeZone,
        slotDurationMinutes: slotDuration,
        lateGraceMinutes: lateGrace,
      },
      weeklyAvailability,
      availabilityExceptions: drafts.exceptions.map(
        ({ exceptionDate, type, startTime, endTime, reason }) => ({
          exceptionDate,
          type,
          startTime,
          endTime,
          reason,
        }),
      ),
    },
    errors,
  };
}
