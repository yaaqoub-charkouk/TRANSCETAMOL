import { CalendarOff, Plus, Trash2 } from "lucide-react";
import { useState } from "react";
import type { AvailabilityExceptionItem } from "../../../../types/schedule";
import { formatDashboardDate } from "../../../../utils/formatDisplay";
import DashboardCard from "../../../cards/DashboardCard";
import Button from "../../../ui/Button";
import AvailabilityExceptionForm from "./AvailabilityExceptionForm";

export interface AvailabilityExceptionDraft extends AvailabilityExceptionItem {
  id: string;
}

function isFullDayClosed(item: AvailabilityExceptionItem): boolean {
  return (
    item.type === "CLOSED" &&
    item.startTime === "00:00" &&
    item.endTime === "23:59"
  );
}

function timesOverlap(
  a: Pick<AvailabilityExceptionItem, "startTime" | "endTime">,
  b: Pick<AvailabilityExceptionItem, "startTime" | "endTime">,
): boolean {
  return a.startTime < b.endTime && b.startTime < a.endTime;
}

export interface AvailabilityExceptionsCardProps {
  exceptions: AvailabilityExceptionDraft[];
  exceptionsError?: string;
  disabled: boolean;
  onChange: (next: AvailabilityExceptionDraft[]) => void;
}

export default function AvailabilityExceptionsCard({
  exceptions,
  exceptionsError,
  disabled,
  onChange,
}: AvailabilityExceptionsCardProps) {
  const [formOpen, setFormOpen] = useState(false);
  const [overlapError, setOverlapError] = useState<string | null>(null);

  const handleAddItems = (items: AvailabilityExceptionItem[]) => {
    for (const item of items) {
      const conflicts = exceptions.some(
        (existing) =>
          existing.exceptionDate === item.exceptionDate &&
          timesOverlap(existing, item),
      );
      if (conflicts) {
        setOverlapError(
          `Cannot add exception on ${formatDashboardDate(item.exceptionDate)}: it overlaps an existing exception on that date.`,
        );
        return;
      }
    }

    const existingKeys = new Set(
      exceptions.map(
        (item) =>
          `${item.exceptionDate}|${item.type}|${item.startTime}|${item.endTime}`,
      ),
    );
    const additions: AvailabilityExceptionDraft[] = [];
    for (const item of items) {
      const key = `${item.exceptionDate}|${item.type}|${item.startTime}|${item.endTime}`;
      if (!existingKeys.has(key)) {
        existingKeys.add(key);
        additions.push({ ...item, id: crypto.randomUUID() });
      }
    }
    const merged = [...exceptions, ...additions].sort((a, b) =>
      a.exceptionDate.localeCompare(b.exceptionDate),
    );
    setOverlapError(null);
    onChange(merged);
    setFormOpen(false);
  };

  const handleRemove = (id: string) => {
    setOverlapError(null);
    onChange(exceptions.filter((item) => item.id !== id));
  };

  return (
    <DashboardCard className="space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="flex items-center gap-3">
          <span className="bg-secondary text-primary inline-flex h-10 w-10 shrink-0 items-center justify-center rounded-2xl">
            <CalendarOff size={18} aria-hidden="true" />
          </span>
          <div>
            <h2 className="font-heading text-ink text-lg font-bold">
              Date exceptions
            </h2>
            <p className="text-ink/55 text-xs">
              Mark holidays, vacations, or special clinic hours for single dates
              or date ranges.
            </p>
          </div>
        </div>

        {!formOpen && (
          <Button
            type="button"
            variant="secondary"
            size="sm"
            disabled={disabled}
            onClick={() => setFormOpen(true)}
            className="gap-1.5"
          >
            <Plus size={15} aria-hidden="true" />
            Add exception
          </Button>
        )}
      </div>

      {(overlapError || exceptionsError) && (
        <p role="alert" className="text-sm font-medium text-red-600">
          {overlapError || exceptionsError}
        </p>
      )}

      {formOpen && (
        <AvailabilityExceptionForm
          disabled={disabled}
          onCancel={() => {
            setOverlapError(null);
            setFormOpen(false);
          }}
          onAdd={handleAddItems}
        />
      )}

      {exceptions.length > 0 ? (
        <ul className="space-y-2.5">
          {exceptions.map((item) => (
            <li
              key={item.id}
              className="border-border bg-canvas/50 flex flex-wrap items-center justify-between gap-3 rounded-2xl border px-4 py-3"
            >
              <div className="min-w-0 space-y-1">
                <div className="flex flex-wrap items-center gap-2">
                  <span className="font-heading text-ink text-sm font-bold">
                    {formatDashboardDate(item.exceptionDate)}
                  </span>
                  <span
                    className={
                      item.type === "CLOSED"
                        ? "bg-status-severe-bg text-status-severe-text rounded-full px-2.5 py-0.5 text-xs font-semibold"
                        : "bg-status-active-bg text-status-active-text rounded-full px-2.5 py-0.5 text-xs font-semibold"
                    }
                  >
                    {item.type === "CLOSED" ? "Closed" : "Special hours"}
                  </span>
                  <span className="text-ink/60 text-xs font-medium">
                    {isFullDayClosed(item)
                      ? "Full day"
                      : `${item.startTime} - ${item.endTime}`}
                  </span>
                </div>
                <p className="text-ink/75 text-sm wrap-break-word">
                  {item.reason}
                </p>
              </div>

              <Button
                type="button"
                variant="dangerSoft"
                size="xs"
                disabled={disabled}
                aria-label={`Remove exception on ${item.exceptionDate}`}
                onClick={() => handleRemove(item.id)}
              >
                <Trash2 size={13} aria-hidden="true" />
              </Button>
            </li>
          ))}
        </ul>
      ) : (
        !formOpen && (
          <p className="text-ink/55 text-sm">No date exceptions added yet.</p>
        )
      )}
    </DashboardCard>
  );
}
