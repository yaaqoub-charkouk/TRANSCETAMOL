import {
  AlertTriangle,
  ChevronDown,
  ChevronRight,
  Droplet,
  FolderOpen,
  History,
  Pill,
  Plus,
} from "lucide-react";
import { type ReactNode, useState } from "react";
import {
  useMedicalFolder,
  useMedicalFolderOverview,
} from "../../../../hooks/useMedicalFolder";
import { useMedicalFolderPagination } from "../../../../hooks/usePagination";
import { useProfilePicture } from "../../../../hooks/useProfilePicture";
import type {
  ConsultationDetailsResponse,
  PatientMedicalFolderResponse,
} from "../../../../types/medical";
import { formatDashboardDate } from "../../../../utils/formatDisplay";
import AllergySeverityBadge from "../../../cards/AllergySeverityBadge";
import ConsultationModeLabel from "../../../cards/ConsultationModeLabel";
import Avatar from "../../../ui/Avatar";
import Button from "../../../ui/Button";
import Pending from "../../../ui/Pending";

function formatBloodType(
  folder: PatientMedicalFolderResponse | null | undefined,
): string | null {
  if (!folder?.bloodType || !folder.rhFactor) return null;
  const rh =
    folder.rhFactor === "POSITIVE"
      ? "+"
      : folder.rhFactor === "NEGATIVE"
        ? "-"
        : "";
  return `${folder.bloodType}${rh}`;
}

function CollapsibleSection({
  title,
  count,
  icon,
  action,
  open,
  onToggle,
  children,
}: {
  title: string;
  count?: number;
  icon: ReactNode;
  action?: ReactNode;
  open: boolean;
  onToggle: () => void;
  children: ReactNode;
}) {
  return (
    <section className="border-border border-t pt-4">
      <div className="flex items-center justify-between gap-2">
        <button
          type="button"
          onClick={onToggle}
          aria-expanded={open}
          className="text-ink hover:text-primary flex min-w-0 flex-1 cursor-pointer items-center gap-2 text-left text-xs font-bold tracking-wide uppercase transition-colors"
        >
          {open ? (
            <ChevronDown size={14} className="shrink-0" aria-hidden="true" />
          ) : (
            <ChevronRight size={14} className="shrink-0" aria-hidden="true" />
          )}
          {icon}
          <span className="truncate">{title}</span>
          {count !== undefined && (
            <span className="bg-canvas text-ink/70 rounded-full px-2 py-0.5 text-xs font-semibold">
              {count}
            </span>
          )}
        </button>
        {action}
      </div>
      {open && <div className="mt-3">{children}</div>}
    </section>
  );
}

export interface PatientContextPanelProps {
  consultation: ConsultationDetailsResponse;
  onOpenFolder: () => void;
  onAddAllergy: () => void;
  onSelectPreviousConsultation: (consultationId: string) => void;
}

export default function PatientContextPanel({
  consultation,
  onOpenFolder,
  onAddAllergy,
  onSelectPreviousConsultation,
}: PatientContextPanelProps) {
  const { patient } = consultation;
  const [allergiesOpen, setAllergiesOpen] = useState(true);
  const [treatmentsOpen, setTreatmentsOpen] = useState(true);
  const [historyOpen, setHistoryOpen] = useState(true);

  const { data: avatarSrc } = useProfilePicture(patient.profilePictureId);
  const folderQuery = useMedicalFolder(patient.id);
  const overviewQuery = useMedicalFolderOverview(true, patient.id);
  const consultationsQuery = useMedicalFolderPagination(
    "consultations",
    0,
    5,
    { field: "startedAt", direction: "desc" },
    patient.id,
  );

  const bloodType = formatBloodType(folderQuery.data);
  const allergies = overviewQuery.data?.activeAllergies ?? [];
  const treatments = overviewQuery.data?.activeTreatments ?? [];
  const previousConsultations = (consultationsQuery.data?.content ?? []).filter(
    (item) => item.id !== consultation.id,
  );

  return (
    <div className="space-y-5">
      <div className="space-y-3">
        <div className="flex items-center gap-3">
          <Avatar
            src={avatarSrc}
            firstName={patient.firstName}
            lastName={patient.lastName}
            alt={`${patient.firstName} ${patient.lastName}`}
            className="h-12 w-12 shrink-0 text-sm"
          />
          <div className="min-w-0">
            <h2 className="font-heading text-ink truncate text-base font-extrabold">
              {patient.firstName} {patient.lastName}
            </h2>
            <div className="text-ink/60 mt-0.5 flex flex-wrap items-center gap-2 text-xs font-medium">
              <ConsultationModeLabel mode={consultation.mode} />
              {bloodType && (
                <span className="bg-canvas border-border text-ink inline-flex items-center gap-1 rounded-full border px-2 py-0.5 font-semibold">
                  <Droplet
                    size={12}
                    className="text-red-500"
                    aria-hidden="true"
                  />
                  {bloodType}
                </span>
              )}
            </div>
          </div>
        </div>

        <Button
          type="button"
          variant="outline"
          size="sm"
          onClick={onOpenFolder}
          className="w-full gap-2"
        >
          <FolderOpen size={15} aria-hidden="true" />
          Open medical folder
        </Button>
      </div>

      <CollapsibleSection
        title="Active allergies"
        count={overviewQuery.data?.activeAllergiesCount}
        icon={
          <AlertTriangle
            size={14}
            className="shrink-0 text-amber-600"
            aria-hidden="true"
          />
        }
        action={
          <button
            type="button"
            onClick={onAddAllergy}
            aria-label="Add allergy"
            title="Add allergy"
            className="bg-secondary text-primary flex h-7 w-7 shrink-0 cursor-pointer items-center justify-center rounded-full transition hover:brightness-95"
          >
            <Plus size={15} aria-hidden="true" />
          </button>
        }
        open={allergiesOpen}
        onToggle={() => setAllergiesOpen((prev) => !prev)}
      >
        {overviewQuery.isLoading ? (
          <Pending rows={2} label="Loading active allergies" />
        ) : overviewQuery.isError ? (
          <div className="space-y-2 text-xs">
            <p className="text-red-600">Couldn&apos;t load allergies.</p>
            <Button
              type="button"
              size="sm"
              variant="outline"
              onClick={() => overviewQuery.refetch()}
            >
              Retry
            </Button>
          </div>
        ) : allergies.length > 0 ? (
          <ul className="space-y-2">
            {allergies.map((allergy) => (
              <li
                key={allergy.id}
                className="bg-canvas border-border flex items-center justify-between gap-2 rounded-xl border px-3 py-2 text-xs"
              >
                <span className="text-ink truncate font-semibold">
                  {allergy.allergen}
                </span>
                <AllergySeverityBadge severity={allergy.severity} />
              </li>
            ))}
          </ul>
        ) : (
          <p className="text-ink/55 text-xs">No active allergies recorded.</p>
        )}
      </CollapsibleSection>

      <CollapsibleSection
        title="Active treatments"
        count={overviewQuery.data?.activeTreatmentsCount}
        icon={
          <Pill
            size={14}
            className="text-primary shrink-0"
            aria-hidden="true"
          />
        }
        open={treatmentsOpen}
        onToggle={() => setTreatmentsOpen((prev) => !prev)}
      >
        {overviewQuery.isLoading ? (
          <Pending rows={2} label="Loading active treatments" />
        ) : overviewQuery.isError ? (
          <p className="text-xs text-red-600">Couldn&apos;t load treatments.</p>
        ) : treatments.length > 0 ? (
          <ul className="space-y-2">
            {treatments.map((treatment) => (
              <li
                key={treatment.id}
                className="bg-canvas border-border rounded-xl border px-3 py-2 text-xs"
              >
                <p className="text-ink font-semibold">{treatment.title}</p>
                {treatment.currentInstructions && (
                  <p className="text-ink/60 mt-0.5 line-clamp-2">
                    {treatment.currentInstructions}
                  </p>
                )}
              </li>
            ))}
          </ul>
        ) : (
          <p className="text-ink/55 text-xs">No active treatments recorded.</p>
        )}
      </CollapsibleSection>

      <CollapsibleSection
        title="Previous consultations"
        count={previousConsultations.length}
        icon={
          <History
            size={14}
            className="text-ink/60 shrink-0"
            aria-hidden="true"
          />
        }
        open={historyOpen}
        onToggle={() => setHistoryOpen((prev) => !prev)}
      >
        {consultationsQuery.isLoading ? (
          <Pending rows={2} label="Loading previous consultations" />
        ) : consultationsQuery.isError ? (
          <div className="space-y-2 text-xs">
            <p className="text-red-600">
              Couldn&apos;t load previous consultations.
            </p>
            <Button
              type="button"
              size="sm"
              variant="outline"
              onClick={() => consultationsQuery.refetch()}
            >
              Retry
            </Button>
          </div>
        ) : previousConsultations.length > 0 ? (
          <ul className="space-y-2">
            {previousConsultations.map((visit) => (
              <li key={visit.id}>
                <button
                  type="button"
                  onClick={() => onSelectPreviousConsultation(visit.id)}
                  className="bg-canvas border-border hover:border-primary w-full cursor-pointer rounded-xl border px-3 py-2 text-left transition-colors"
                >
                  <p className="text-ink/60 text-xs font-medium">
                    {formatDashboardDate(visit.startedAt)}
                  </p>
                  <p className="text-ink mt-0.5 line-clamp-1 text-xs font-semibold">
                    {visit.chiefComplaint || "No chief complaint"}
                  </p>
                  <p className="text-ink/55 mt-0.5 truncate text-xs">
                    Dr. {visit.doctor.firstName} {visit.doctor.lastName}
                  </p>
                </button>
              </li>
            ))}
          </ul>
        ) : (
          <p className="text-ink/55 text-xs">No previous consultations.</p>
        )}
      </CollapsibleSection>
    </div>
  );
}
