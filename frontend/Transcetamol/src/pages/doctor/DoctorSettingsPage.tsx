import {
  AlertCircle,
  CheckCircle2,
  RotateCcw,
  Save,
  Settings,
} from "lucide-react";
import { useState } from "react";
import { useSearchParams } from "react-router";
import DashboardCard from "../../components/cards/DashboardCard";
import AvailabilityExceptionsCard from "../../components/features/doctor/schedule/AvailabilityExceptionsCard";
import SchedulePolicyCard from "../../components/features/doctor/schedule/SchedulePolicyCard";
import {
  createInitialScheduleDrafts,
  validateAndBuildSchedulePayload,
  type ScheduleValidationErrors,
} from "../../components/features/doctor/schedule/scheduleValidation";
import WeeklyAvailabilityCard from "../../components/features/doctor/schedule/WeeklyAvailabilityCard";
import SecretaryManagementTab from "../../components/features/doctor/settings/SecretaryManagementTab";
import Button from "../../components/ui/Button";
import Pending from "../../components/ui/Pending";
import {
  useDoctorSchedule,
  useSaveDoctorSchedule,
} from "../../hooks/useDoctorSchedule";
import type { ConfiguredDoctorSchedule } from "../../types/schedule";

const EMPTY_ERRORS: ScheduleValidationErrors = { policy: {}, dayErrors: {} };

function DoctorScheduleEditor({
  initialSchedule,
  onReset,
}: {
  initialSchedule: ConfiguredDoctorSchedule | null;
  onReset: () => void;
}) {
  const initialDrafts = createInitialScheduleDrafts(initialSchedule);
  const [policy, setPolicy] = useState(initialDrafts.policy);
  const [weekly, setWeekly] = useState(initialDrafts.weekly);
  const [exceptions, setExceptions] = useState(initialDrafts.exceptions);
  const [errors, setErrors] = useState<ScheduleValidationErrors>(EMPTY_ERRORS);
  const [savedSlotsCount, setSavedSlotsCount] = useState<number | null>(null);

  const saveSchedule = useSaveDoctorSchedule();

  const handleSave = () => {
    setSavedSlotsCount(null);
    saveSchedule.reset();

    const { payload, errors: nextErrors } = validateAndBuildSchedulePayload({
      policy,
      weekly,
      exceptions,
    });
    setErrors(nextErrors);
    if (!payload) return;

    saveSchedule.mutate(payload, {
      onSuccess: (response) => {
        setSavedSlotsCount(response["number of slots"]);
      },
    });
  };

  return (
    <section className="space-y-6">
      {!initialSchedule && (
        <p className="border-primary/25 bg-secondary/50 text-ink rounded-2xl border px-4 py-3 text-sm">
          No schedule configured yet. Review the default hours below and save to
          generate your bookable appointment slots.
        </p>
      )}

      <SchedulePolicyCard
        policy={policy}
        errors={errors.policy}
        disabled={saveSchedule.isPending}
        onChange={(next) => {
          setPolicy(next);
          setSavedSlotsCount(null);
          setErrors((prev) => ({ ...prev, policy: {} }));
        }}
      />

      <WeeklyAvailabilityCard
        schedule={weekly}
        dayErrors={errors.dayErrors}
        weeklyError={errors.weeklyError}
        disabled={saveSchedule.isPending}
        onChange={(next) => {
          setWeekly(next);
          setSavedSlotsCount(null);
          setErrors((prev) => ({
            ...prev,
            dayErrors: {},
            weeklyError: undefined,
          }));
        }}
      />

      <AvailabilityExceptionsCard
        exceptions={exceptions}
        exceptionsError={errors.exceptionsError}
        disabled={saveSchedule.isPending}
        onChange={(next) => {
          setExceptions(next);
          setSavedSlotsCount(null);
          setErrors((prev) => ({ ...prev, exceptionsError: undefined }));
        }}
      />

      {saveSchedule.isError && (
        <p role="alert" className="text-sm font-medium text-red-600">
          {saveSchedule.error.message || "Couldn't save your schedule."}
        </p>
      )}

      {savedSlotsCount !== null && (
        <p
          role="status"
          className="bg-status-active-bg text-status-active-text flex items-center gap-2 rounded-2xl px-4 py-3 text-sm font-semibold"
        >
          <CheckCircle2 size={16} aria-hidden="true" />
          Schedule saved: {savedSlotsCount}{" "}
          {savedSlotsCount === 1 ? "slot" : "slots"} generated.
        </p>
      )}

      <footer className="flex flex-wrap items-center justify-end gap-3">
        <Button
          type="button"
          variant="outline"
          size="md"
          disabled={saveSchedule.isPending}
          onClick={onReset}
          className="gap-2"
        >
          <RotateCcw size={15} aria-hidden="true" />
          Reset
        </Button>
        <Button
          type="button"
          variant="primary"
          size="md"
          disabled={saveSchedule.isPending}
          onClick={handleSave}
          className="gap-2"
        >
          <Save size={15} aria-hidden="true" />
          {saveSchedule.isPending
            ? "Saving schedule..."
            : "Save schedule & generate slots"}
        </Button>
      </footer>
    </section>
  );
}

type SettingsTab = "schedule" | "secretaries";

export default function DoctorSettingsPage() {
  const [searchParams, setSearchParams] = useSearchParams();
  const scheduleQuery = useDoctorSchedule();
  const [resetCount, setResetCount] = useState(0);
  const activeTab: SettingsTab =
    searchParams.get("tab") === "secretaries" ? "secretaries" : "schedule";

  const handleTabChange = (nextTab: SettingsTab) => {
    setSearchParams(nextTab === "schedule" ? {} : { tab: "secretaries" }, {
      replace: true,
    });
  };

  const hasLoadedSchedule = scheduleQuery.data !== undefined;
  const configured = scheduleQuery.data ?? null;
  const showInitialLoading = !hasLoadedSchedule && scheduleQuery.isPending;
  const showInitialError = !hasLoadedSchedule && scheduleQuery.isError;
  const showRefreshError = hasLoadedSchedule && scheduleQuery.isError;

  return (
    <section className="mx-auto max-w-4xl space-y-6">
      <header className="flex flex-wrap items-start justify-between gap-4">
        <div className="flex items-center gap-3.5">
          <span
            aria-hidden="true"
            className="bg-primary/10 text-primary inline-flex h-12 w-12 shrink-0 items-center justify-center rounded-2xl"
          >
            <Settings size={22} />
          </span>
          <hgroup>
            <h1 className="font-heading text-ink text-2xl font-extrabold tracking-tight sm:text-3xl">
              Settings
            </h1>
            <p className="text-ink/60 text-sm">
              Manage your availability schedule and assigned secretaries.
            </p>
          </hgroup>
        </div>

        {activeTab === "schedule" && hasLoadedSchedule && (
          <span
            className={
              configured
                ? "bg-status-active-bg text-status-active-text rounded-full px-3 py-1 text-xs font-semibold"
                : "bg-status-pending-bg text-status-pending-text rounded-full px-3 py-1 text-xs font-semibold"
            }
          >
            {configured
              ? `${configured.policy.slotDurationMinutes} min (${configured.policy.timeZone})`
              : "Not configured yet"}
          </span>
        )}
      </header>

      <nav
        role="tablist"
        aria-label="Doctor settings sections"
        className="border-border flex flex-wrap items-center gap-2 border-b pb-3"
      >
        <Button
          id="settings-tab-schedule"
          type="button"
          role="tab"
          variant={activeTab === "schedule" ? "secondary" : "ghost"}
          size="sm"
          aria-selected={activeTab === "schedule"}
          aria-controls="settings-panel-schedule"
          onClick={() => handleTabChange("schedule")}
        >
          Availability &amp; Schedule
        </Button>

        <Button
          id="settings-tab-secretaries"
          type="button"
          role="tab"
          variant={activeTab === "secretaries" ? "secondary" : "ghost"}
          size="sm"
          aria-selected={activeTab === "secretaries"}
          aria-controls="settings-panel-secretaries"
          onClick={() => handleTabChange("secretaries")}
        >
          Secretary Management
        </Button>
      </nav>

      <section
        id="settings-panel-schedule"
        role="tabpanel"
        aria-labelledby="settings-tab-schedule"
        hidden={activeTab !== "schedule"}
        className="space-y-6"
      >
        {showInitialLoading ? (
          <DashboardCard>
            <Pending rows={4} label="Loading schedule settings" />
          </DashboardCard>
        ) : showInitialError ? (
          <DashboardCard className="space-y-4">
            <p role="alert" className="text-ink text-sm">
              Couldn&apos;t load your schedule settings.
            </p>
            <Button
              type="button"
              variant="outline"
              size="sm"
              disabled={scheduleQuery.isFetching}
              onClick={() => void scheduleQuery.refetch()}
            >
              Retry
            </Button>
          </DashboardCard>
        ) : (
          <>
            {showRefreshError && (
              <aside
                role="alert"
                className="flex flex-wrap items-center justify-between gap-3 rounded-2xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700"
              >
                <p className="flex items-center gap-2 font-medium">
                  <AlertCircle
                    size={16}
                    aria-hidden="true"
                    className="shrink-0"
                  />
                  Couldn&apos;t refresh your saved schedule. Your unsaved edits
                  are preserved.
                </p>
                <Button
                  type="button"
                  variant="dangerOutline"
                  size="xs"
                  disabled={scheduleQuery.isFetching}
                  onClick={() => void scheduleQuery.refetch()}
                >
                  {scheduleQuery.isFetching ? "Retrying..." : "Retry"}
                </Button>
              </aside>
            )}
            <DoctorScheduleEditor
              key={resetCount}
              initialSchedule={configured}
              onReset={() => setResetCount((count) => count + 1)}
            />
          </>
        )}
      </section>

      {activeTab === "secretaries" && (
        <section
          id="settings-panel-secretaries"
          role="tabpanel"
          aria-labelledby="settings-tab-secretaries"
        >
          <SecretaryManagementTab />
        </section>
      )}
    </section>
  );
}
