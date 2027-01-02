import { Clock } from "lucide-react";
import { useMemo } from "react";
import DashboardCard from "../../../cards/DashboardCard";
import Input from "../../../ui/Input";
import Select from "../../../ui/Select";

const FALLBACK_TIMEZONES = [
  "Africa/Casablanca",
  "UTC",
  "Europe/Paris",
  "Europe/London",
  "Europe/Madrid",
  "America/New_York",
  "America/Toronto",
  "Asia/Dubai",
];

export interface SchedulePolicyDraft {
  timeZone: string;
  slotDurationMinutes: string;
  lateGraceMinutes: string;
}

export interface SchedulePolicyErrors {
  timeZone?: string;
  slotDurationMinutes?: string;
  lateGraceMinutes?: string;
}

export interface SchedulePolicyCardProps {
  policy: SchedulePolicyDraft;
  errors: SchedulePolicyErrors;
  disabled: boolean;
  onChange: (next: SchedulePolicyDraft) => void;
}

export default function SchedulePolicyCard({
  policy,
  errors,
  disabled,
  onChange,
}: SchedulePolicyCardProps) {
  const timeZones = useMemo(() => {
    const supported =
      typeof Intl.supportedValuesOf === "function"
        ? Intl.supportedValuesOf("timeZone")
        : FALLBACK_TIMEZONES;
    if (policy.timeZone && !supported.includes(policy.timeZone)) {
      return [policy.timeZone, ...supported];
    }
    return supported;
  }, [policy.timeZone]);

  return (
    <DashboardCard className="space-y-5">
      <div className="flex items-center gap-3">
        <span className="bg-secondary text-primary inline-flex h-10 w-10 shrink-0 items-center justify-center rounded-2xl">
          <Clock size={18} aria-hidden="true" />
        </span>
        <div>
          <h2 className="font-heading text-ink text-lg font-bold">
            Schedule policy
          </h2>
          <p className="text-ink/55 text-xs">
            Controls your working time zone, consultation slot length, and late
            arrival grace window.
          </p>
        </div>
      </div>

      <div className="grid grid-cols-1 gap-4 md:grid-cols-3">
        <Select
          label="Time zone *"
          isProfileSettingForm
          disabled={disabled}
          value={policy.timeZone}
          error={errors.timeZone}
          onChange={(event) =>
            onChange({ ...policy, timeZone: event.target.value })
          }
        >
          {timeZones.map((zone) => (
            <option key={zone} value={zone}>
              {zone}
            </option>
          ))}
        </Select>

        <Input
          label="Slot duration (minutes) *"
          type="number"
          min={5}
          max={240}
          step={5}
          isProfileSettingForm
          disabled={disabled}
          value={policy.slotDurationMinutes}
          error={errors.slotDurationMinutes}
          onChange={(event) =>
            onChange({ ...policy, slotDurationMinutes: event.target.value })
          }
        />

        <Input
          label="Late grace period (minutes) *"
          type="number"
          min={0}
          max={120}
          step={1}
          isProfileSettingForm
          disabled={disabled}
          value={policy.lateGraceMinutes}
          error={errors.lateGraceMinutes}
          onChange={(event) =>
            onChange({ ...policy, lateGraceMinutes: event.target.value })
          }
        />
      </div>
    </DashboardCard>
  );
}
