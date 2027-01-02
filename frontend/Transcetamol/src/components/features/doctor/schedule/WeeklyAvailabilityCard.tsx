import { CalendarDays, Copy, Plus, Trash2 } from "lucide-react";
import type { DayOfWeek } from "../../../../types/schedule";
import DashboardCard from "../../../cards/DashboardCard";
import Button from "../../../ui/Button";
import TimePicker from "../../../ui/form/TimePicker";

export interface WeeklyShiftDraft {
  id: string;
  startTime: string;
  endTime: string;
}

export type WeeklyScheduleDraft = Record<DayOfWeek, WeeklyShiftDraft[]>;

const DAYS: { key: DayOfWeek; label: string }[] = [
  { key: "MONDAY", label: "Monday" },
  { key: "TUESDAY", label: "Tuesday" },
  { key: "WEDNESDAY", label: "Wednesday" },
  { key: "THURSDAY", label: "Thursday" },
  { key: "FRIDAY", label: "Friday" },
  { key: "SATURDAY", label: "Saturday" },
  { key: "SUNDAY", label: "Sunday" },
];

function createShift(startTime = "09:00", endTime = "17:00"): WeeklyShiftDraft {
  return { id: crypto.randomUUID(), startTime, endTime };
}

function toMinutes(time: string): number {
  const [hours, minutes] = time.split(":").map(Number);
  return hours * 60 + minutes;
}

function formatMinutes(totalMinutes: number): string {
  const hours = Math.floor(totalMinutes / 60);
  const minutes = totalMinutes % 60;
  return `${String(hours).padStart(2, "0")}:${String(minutes).padStart(2, "0")}`;
}

const MIN_SHIFT_MINUTES = 15;
const MAX_END_MINUTES = 23 * 60 + 45;

function getNextShiftTimes(existing: WeeklyShiftDraft[]): {
  startTime: string;
  endTime: string;
} | null {
  if (existing.length === 0) {
    return { startTime: "09:00", endTime: "17:00" };
  }
  const latestEnd = Math.max(
    ...existing.map((shift) => toMinutes(shift.endTime)),
  );
  let nextStart = latestEnd + 60;
  if (nextStart + MIN_SHIFT_MINUTES > MAX_END_MINUTES) {
    nextStart = latestEnd;
  }
  if (nextStart + MIN_SHIFT_MINUTES > MAX_END_MINUTES) {
    return null;
  }
  const nextEnd = Math.min(nextStart + 120, MAX_END_MINUTES);
  return {
    startTime: formatMinutes(nextStart),
    endTime: formatMinutes(nextEnd),
  };
}

export interface WeeklyAvailabilityCardProps {
  schedule: WeeklyScheduleDraft;
  dayErrors: Partial<Record<DayOfWeek, string>>;
  weeklyError?: string;
  disabled: boolean;
  onChange: (next: WeeklyScheduleDraft) => void;
}

export default function WeeklyAvailabilityCard({
  schedule,
  dayErrors,
  weeklyError,
  disabled,
  onChange,
}: WeeklyAvailabilityCardProps) {
  const toggleDay = (day: DayOfWeek) => {
    const isWorking = schedule[day].length > 0;
    onChange({
      ...schedule,
      [day]: isWorking ? [] : [createShift()],
    });
  };

  const addShift = (day: DayOfWeek) => {
    const existing = schedule[day];
    const nextShift = getNextShiftTimes(existing);
    if (!nextShift) return;
    onChange({
      ...schedule,
      [day]: [...existing, createShift(nextShift.startTime, nextShift.endTime)],
    });
  };

  const updateShift = (
    day: DayOfWeek,
    shiftId: string,
    field: "startTime" | "endTime",
    value: string,
  ) => {
    onChange({
      ...schedule,
      [day]: schedule[day].map((shift) =>
        shift.id === shiftId ? { ...shift, [field]: value } : shift,
      ),
    });
  };

  const removeShift = (day: DayOfWeek, shiftId: string) => {
    onChange({
      ...schedule,
      [day]: schedule[day].filter((shift) => shift.id !== shiftId),
    });
  };

  const applyDayToAll = (sourceDay: DayOfWeek) => {
    const sourceShifts = schedule[sourceDay];
    if (sourceShifts.length === 0) return;
    const next = { ...schedule };
    for (const { key } of DAYS) {
      if (key === sourceDay) continue;
      next[key] = sourceShifts.map((shift) =>
        createShift(shift.startTime, shift.endTime),
      );
    }
    onChange(next);
  };

  return (
    <DashboardCard className="space-y-5">
      <div className="flex items-center gap-3">
        <span className="bg-secondary text-primary inline-flex h-10 w-10 shrink-0 items-center justify-center rounded-2xl">
          <CalendarDays size={18} aria-hidden="true" />
        </span>
        <div>
          <h2 className="font-heading text-ink text-lg font-bold">
            Weekly working hours
          </h2>
          <p className="text-ink/55 text-xs">
            Enable the days you work and add one or more shifts per day.
            Unchecked days are marked off.
          </p>
        </div>
      </div>

      {weeklyError && (
        <p role="alert" className="text-sm font-medium text-red-600">
          {weeklyError}
        </p>
      )}

      <ul className="divide-border divide-y">
        {DAYS.map(({ key, label }) => {
          const shifts = schedule[key];
          const isWorking = shifts.length > 0;
          const dayError = dayErrors[key];
          const canAddShift = getNextShiftTimes(shifts) !== null;

          return (
            <li key={key} className="py-3.5 first:pt-0 last:pb-0">
              <div className="flex flex-col gap-3 sm:flex-row sm:items-start sm:justify-between">
                <label className="text-ink flex w-36 shrink-0 cursor-pointer items-center gap-2.5 pt-1.5 text-sm font-semibold">
                  <input
                    type="checkbox"
                    checked={isWorking}
                    disabled={disabled}
                    onChange={() => toggleDay(key)}
                    className="accent-primary h-4 w-4 rounded"
                  />
                  {label}
                </label>

                <div className="min-w-0 flex-1 space-y-2">
                  {!isWorking ? (
                    <p className="text-ink/45 pt-1.5 text-sm">Day off</p>
                  ) : (
                    <>
                      {shifts.map((shift, index) => (
                        <div
                          key={shift.id}
                          className="flex flex-wrap items-center gap-2"
                        >
                          <TimePicker
                            ariaLabel={`${label} shift ${index + 1} start time`}
                            disabled={disabled}
                            value={shift.startTime}
                            onChange={(next) =>
                              updateShift(key, shift.id, "startTime", next)
                            }
                          />
                          <span className="text-ink/45 text-xs font-medium">
                            to
                          </span>
                          <TimePicker
                            ariaLabel={`${label} shift ${index + 1} end time`}
                            disabled={disabled}
                            value={shift.endTime}
                            onChange={(next) =>
                              updateShift(key, shift.id, "endTime", next)
                            }
                          />
                          <Button
                            type="button"
                            variant="dangerSoft"
                            size="xs"
                            disabled={disabled}
                            aria-label={`Remove ${label} shift ${index + 1}`}
                            onClick={() => removeShift(key, shift.id)}
                          >
                            <Trash2 size={13} aria-hidden="true" />
                          </Button>
                        </div>
                      ))}

                      <div className="flex flex-wrap items-center gap-2">
                        <Button
                          type="button"
                          variant="ghost"
                          size="xs"
                          disabled={disabled || !canAddShift}
                          onClick={() => addShift(key)}
                          className="text-primary gap-1 px-2"
                        >
                          <Plus size={13} aria-hidden="true" />
                          Add shift
                        </Button>
                        <Button
                          type="button"
                          variant="ghost"
                          size="xs"
                          disabled={disabled}
                          onClick={() => applyDayToAll(key)}
                          className="text-ink/60 hover:text-primary gap-1 px-2"
                        >
                          <Copy size={13} aria-hidden="true" />
                          Apply to all days
                        </Button>
                      </div>
                    </>
                  )}

                  {dayError && (
                    <p
                      role="alert"
                      className="text-xs font-medium text-red-600"
                    >
                      {dayError}
                    </p>
                  )}
                </div>
              </div>
            </li>
          );
        })}
      </ul>
    </DashboardCard>
  );
}
