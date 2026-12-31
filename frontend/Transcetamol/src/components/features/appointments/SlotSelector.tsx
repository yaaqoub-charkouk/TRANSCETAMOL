import clsx from "clsx";
import { AlertCircle, CalendarClock, Globe } from "lucide-react";
import { useMemo, useState } from "react";
import { useDoctorAvailableSlots } from "../../../hooks/useDoctorAppointments";
import type { AvailableSlot } from "../../../types/appointment";
import {
  addDaysIso,
  formatAppointmentDate,
  formatAppointmentTimeRange,
  getTodayInTimeZone,
  resolveSafeTimeZone,
} from "../../../utils/appointmentTime";
import Button from "../../ui/Button";
import Pending from "../../ui/Pending";
import DateRangePicker, {
  type IsoDateRange,
} from "../../ui/form/DateRangePicker";

export interface SlotSelectorProps {
  doctorId: string;
  timeZone: string;
  selectedSlotId: string | null;
  onSelectSlot: (slot: AvailableSlot | null) => void;
  excludeSlotId?: string;
  minStartMs?: number;
  enabled?: boolean;
}

export default function SlotSelector({
  doctorId,
  timeZone,
  selectedSlotId,
  onSelectSlot,
  excludeSlotId,
  minStartMs,
  enabled = true,
}: SlotSelectorProps) {
  const safeTimeZone = resolveSafeTimeZone(timeZone);
  const [initialToday] = useState(() => getTodayInTimeZone(safeTimeZone));
  const [range, setRange] = useState<IsoDateRange>(() => ({
    from: initialToday,
    to: addDaysIso(initialToday, 6),
  }));

  const slotsQuery = useDoctorAvailableSlots({
    doctorId,
    from: range.from,
    to: range.to,
    enabled: enabled && Boolean(range.from && range.to),
  });

  const displayTimeZone = resolveSafeTimeZone(
    slotsQuery.data?.timeZone ?? safeTimeZone,
  );

  const groupedSlots = useMemo(() => {
    const slots = slotsQuery.data?.slots ?? [];
    const eligible = slots.filter((slot) => {
      if (slot.status !== "AVAILABLE") return false;
      if (excludeSlotId && slot.id === excludeSlotId) return false;
      if (minStartMs && new Date(slot.startTime).getTime() <= minStartMs) {
        return false;
      }
      return true;
    });

    const groups = new Map<
      string,
      { dateKey: string; label: string; slots: AvailableSlot[] }
    >();
    for (const slot of eligible) {
      const dateKey = getTodayInTimeZone(
        displayTimeZone,
        new Date(slot.startTime),
      );
      let group = groups.get(dateKey);
      if (!group) {
        group = {
          dateKey,
          label: formatAppointmentDate(slot.startTime, displayTimeZone),
          slots: [],
        };
        groups.set(dateKey, group);
      }
      group.slots.push(slot);
    }
    return Array.from(groups.values());
  }, [slotsQuery.data?.slots, excludeSlotId, minStartMs, displayTimeZone]);

  const minDate = useMemo(
    () => new Date(`${initialToday}T00:00:00`),
    [initialToday],
  );

  const handleRangeChange = (next: IsoDateRange) => {
    setRange(next);
    onSelectSlot(null);
  };

  return (
    <div className="space-y-4">
      <div className="flex flex-col gap-3 sm:flex-row sm:items-end sm:justify-between">
        <div className="w-full sm:max-w-xs">
          <DateRangePicker
            label="Date range"
            value={range}
            onChange={handleRangeChange}
            fromDate={minDate}
            placeholder="Select date range"
          />
        </div>
        <p className="text-ink/55 flex items-center gap-1.5 text-xs font-medium">
          <Globe size={14} aria-hidden="true" />
          Times in {displayTimeZone}
        </p>
      </div>

      {!range.from || !range.to ? (
        <div className="border-border bg-canvas/50 text-ink/60 rounded-2xl border p-6 text-center text-sm">
          Choose a date range to view available slots.
        </div>
      ) : slotsQuery.isPending ? (
        <div className="border-border rounded-2xl border p-4">
          <Pending rows={3} label="Loading available slots" className="p-0" />
        </div>
      ) : slotsQuery.isError ? (
        <div className="border-border flex flex-col items-center gap-2.5 rounded-2xl border p-6 text-center">
          <AlertCircle size={20} className="text-red-600" aria-hidden="true" />
          <p role="alert" className="text-ink text-sm font-semibold">
            Couldn't load available slots.
          </p>
          <Button
            type="button"
            variant="outline"
            size="sm"
            disabled={slotsQuery.isFetching}
            onClick={() => void slotsQuery.refetch()}
          >
            {slotsQuery.isFetching ? "Loading..." : "Retry"}
          </Button>
        </div>
      ) : slotsQuery.data === null ? (
        <div className="border-border bg-canvas/50 text-ink/65 rounded-2xl border p-6 text-center text-sm">
          No schedule is configured for this doctor yet.
        </div>
      ) : groupedSlots.length === 0 ? (
        <div className="border-border bg-canvas/50 flex flex-col items-center gap-2 rounded-2xl border p-6 text-center">
          <CalendarClock size={20} className="text-ink/40" aria-hidden="true" />
          <p className="text-ink/70 text-sm font-medium">
            No available slots in this date range.
          </p>
          <p className="text-ink/50 text-xs">
            Try another date range. Slots must start more than 1 hour from now.
          </p>
        </div>
      ) : (
        <div className="max-h-72 space-y-4 overflow-y-auto pr-1">
          {groupedSlots.map((group) => (
            <div key={group.dateKey} className="space-y-2">
              <h3 className="font-heading text-ink text-xs font-bold tracking-wide uppercase">
                {group.label}
              </h3>
              <div className="grid grid-cols-2 gap-2 sm:grid-cols-3">
                {group.slots.map((slot) => {
                  const isSelected = slot.id === selectedSlotId;
                  return (
                    <button
                      key={slot.id}
                      type="button"
                      aria-pressed={isSelected}
                      onClick={() => onSelectSlot(slot)}
                      className={clsx(
                        "cursor-pointer rounded-xl border px-3 py-2 text-xs font-semibold transition-colors",
                        isSelected
                          ? "border-primary bg-primary text-white shadow-xs"
                          : "border-border text-ink hover:border-primary/60 hover:bg-primary/5 bg-white",
                      )}
                    >
                      {formatAppointmentTimeRange(
                        slot.startTime,
                        slot.endTime,
                        displayTimeZone,
                      )}
                    </button>
                  );
                })}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
