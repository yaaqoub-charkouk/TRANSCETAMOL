import { AlertCircle, FileText, Lock, X } from "lucide-react";
import { useEffect } from "react";
import { ApiError } from "../../../services/api";
import type {
  AiSource,
  AllergyResponse,
  ConsultationDetailsResponse,
  MedicalFolderOverviewResponse,
  MedicalReportResponse,
  PrescriptionDetailsResponse,
  TreatmentResponse,
  VaccinationResponse,
} from "../../../types/medical";
import { formatDate, formatLabel } from "../../../utils/formatDisplay";
import AllergyCard from "../../cards/AllergyCard";
import AllergySeverityBadge from "../../cards/AllergySeverityBadge";
import MedicalReportRow from "../../cards/MedicalReportRow";
import TreatmentCard from "../../cards/TreatmentCard";
import VaccinationCard from "../../cards/VaccinationCard";
import Button from "../../ui/Button";
import Pending from "../../ui/Pending";

export type AiSourceDetail =
  | { category: "ALLERGIES"; data: AllergyResponse }
  | { category: "CONSULTATIONS"; data: ConsultationDetailsResponse }
  | { category: "PRESCRIPTIONS"; data: PrescriptionDetailsResponse }
  | { category: "TREATMENTS"; data: TreatmentResponse }
  | { category: "VACCINATIONS"; data: VaccinationResponse }
  | { category: "REPORTS"; data: MedicalReportResponse }
  | { category: "OVERVIEW"; data: MedicalFolderOverviewResponse };

export interface AiSourceDetailDrawerProps {
  source: AiSource | null;
  detail: AiSourceDetail | undefined;
  isPending: boolean;
  error: unknown;
  isFetching: boolean;
  onRetry: () => void;
  onClose: () => void;
}

function DetailRow({
  label,
  value,
}: {
  label: string;
  value: string | null | undefined;
}) {
  if (!value) return null;
  return (
    <div className="space-y-0.5">
      <dt className="text-ink/50 text-xs font-semibold uppercase">{label}</dt>
      <dd className="text-ink text-sm leading-relaxed wrap-break-word">
        {value}
      </dd>
    </div>
  );
}

function DetailBody({ detail }: { detail: AiSourceDetail }) {
  switch (detail.category) {
    case "ALLERGIES":
      return <AllergyCard allergy={detail.data} />;

    case "TREATMENTS":
      return <TreatmentCard view="full" {...detail.data} />;

    case "VACCINATIONS":
      return <VaccinationCard view="history" vaccination={detail.data} />;

    case "REPORTS":
      return (
        <div className="space-y-4">
          <div className="border-border bg-canvas/60 rounded-2xl border p-4">
            <p className="text-ink/60 text-xs font-medium">
              Metadata only — the AI assistant referenced this report&apos;s
              metadata.
            </p>
          </div>
          <ul className="list-none">
            <MedicalReportRow report={detail.data} />
          </ul>
        </div>
      );

    case "PRESCRIPTIONS": {
      const p = detail.data;
      return (
        <div className="space-y-5">
          <div className="flex items-center justify-between gap-3">
            <h3 className="font-heading text-ink text-lg font-bold">
              Prescription
            </h3>
            <span className="bg-primary/10 text-primary shrink-0 rounded-full px-3 py-1 text-xs font-semibold">
              {formatLabel(p.status)}
            </span>
          </div>
          <dl className="space-y-3.5">
            <DetailRow label="Issued" value={formatDate(p.createdAt)} />
            <DetailRow
              label="Valid until"
              value={p.validUntil ? formatDate(p.validUntil) : null}
            />
            <DetailRow
              label="General instructions"
              value={p.generalInstructions}
            />
          </dl>
          {p.items.length > 0 && (
            <div className="space-y-2.5">
              <p className="text-ink/50 text-xs font-semibold uppercase">
                Items ({p.items.length})
              </p>
              <ul className="space-y-2.5">
                {p.items.map((item) => (
                  <li
                    key={item.id}
                    className="border-border bg-canvas/50 rounded-2xl border p-3.5 text-sm"
                  >
                    <p className="text-ink font-semibold">{item.label}</p>
                    <p className="text-ink/60 mt-0.5 text-xs">
                      {[
                        item.dosage &&
                          `${item.dosage}${item.dosageUnit ? ` ${item.dosageUnit}` : ""}`,
                        item.frequency,
                        item.duration,
                      ]
                        .filter(Boolean)
                        .join(" · ") || formatLabel(item.type)}
                    </p>
                    {item.instructions && (
                      <p className="text-ink/75 mt-1.5 text-xs">
                        {item.instructions}
                      </p>
                    )}
                  </li>
                ))}
              </ul>
            </div>
          )}
        </div>
      );
    }

    case "CONSULTATIONS": {
      const c = detail.data;
      return (
        <div className="space-y-5">
          <div className="flex items-center justify-between gap-3">
            <h3 className="font-heading text-ink text-lg font-bold">
              Dr. {c.doctor.firstName} {c.doctor.lastName}
            </h3>
            <span className="bg-primary/10 text-primary shrink-0 rounded-full px-3 py-1 text-xs font-semibold">
              {formatLabel(c.status)}
            </span>
          </div>
          <dl className="space-y-3.5">
            <DetailRow label="Specialty" value={c.doctor.specialty} />
            <DetailRow label="Mode" value={formatLabel(c.mode)} />
            <DetailRow label="Date" value={formatDate(c.startedAt)} />
            <DetailRow label="Chief complaint" value={c.chiefComplaint} />
            <DetailRow
              label="Assessment"
              value={c.clinicalAssessment?.assessmentSummary}
            />
            <DetailRow label="Doctor note" value={c.doctorNote?.content} />
          </dl>
          {c.diagnoses.length > 0 && (
            <div className="space-y-2">
              <p className="text-ink/50 text-xs font-semibold uppercase">
                Diagnoses
              </p>
              <ul className="space-y-2">
                {c.diagnoses.map((d) => (
                  <li
                    key={d.id}
                    className="border-border bg-canvas/50 rounded-xl border px-3.5 py-2.5 text-sm"
                  >
                    <p className="text-ink font-semibold">{d.label}</p>
                    <p className="text-ink/60 text-xs">
                      {formatLabel(d.status)}
                      {d.severity ? ` · ${formatLabel(d.severity)}` : ""}
                    </p>
                  </li>
                ))}
              </ul>
            </div>
          )}
        </div>
      );
    }

    case "OVERVIEW": {
      const o = detail.data;
      return (
        <div className="space-y-5">
          <div className="grid grid-cols-2 gap-3">
            <div className="border-border bg-canvas/50 rounded-2xl border p-3.5">
              <p className="text-ink/50 text-xs font-semibold uppercase">
                Active treatments
              </p>
              <p className="font-heading text-ink mt-1 text-2xl font-bold">
                {o.activeTreatmentsCount}
              </p>
            </div>
            <div className="border-border bg-canvas/50 rounded-2xl border p-3.5">
              <p className="text-ink/50 text-xs font-semibold uppercase">
                Active allergies
              </p>
              <p className="font-heading text-ink mt-1 text-2xl font-bold">
                {o.activeAllergiesCount}
              </p>
            </div>
          </div>

          {o.activeAllergies.length > 0 && (
            <div className="space-y-2">
              <p className="text-ink/50 text-xs font-semibold uppercase">
                Allergies
              </p>
              <ul className="space-y-2">
                {o.activeAllergies.map((a) => (
                  <li
                    key={a.id}
                    className="border-border flex items-center justify-between rounded-xl border bg-white px-3.5 py-2.5 text-sm"
                  >
                    <span className="text-ink font-medium">{a.allergen}</span>
                    <AllergySeverityBadge severity={a.severity} />
                  </li>
                ))}
              </ul>
            </div>
          )}

          {o.activeTreatments.length > 0 && (
            <div className="space-y-1">
              <p className="text-ink/50 text-xs font-semibold uppercase">
                Treatments
              </p>
              {o.activeTreatments.map(({ id, ...preview }) => (
                <TreatmentCard key={id} view="compact" {...preview} />
              ))}
            </div>
          )}

          {o.nextVaccination && (
            <div className="space-y-1">
              <p className="text-ink/50 text-xs font-semibold uppercase">
                Next vaccination
              </p>
              <VaccinationCard
                view="overview"
                vaccination={o.nextVaccination}
              />
            </div>
          )}
        </div>
      );
    }
  }
}

export default function AiSourceDetailDrawer({
  source,
  detail,
  isPending,
  error,
  isFetching,
  onRetry,
  onClose,
}: AiSourceDetailDrawerProps) {
  useEffect(() => {
    if (!source) return;
    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === "Escape") onClose();
    };
    window.addEventListener("keydown", handleKeyDown);
    return () => window.removeEventListener("keydown", handleKeyDown);
  }, [source, onClose]);

  if (!source) return null;

  const status = error instanceof ApiError ? error.status : null;
  const isForbidden = status === 403;
  const isNotFound = status === 404;

  return (
    <div
      className="fixed inset-0 z-50 flex justify-end bg-black/30 backdrop-blur-xs"
      onClick={onClose}
    >
      <aside
        role="dialog"
        aria-modal="true"
        aria-label={source.label}
        onClick={(e) => e.stopPropagation()}
        className="flex h-full w-full max-w-md flex-col bg-white shadow-xl"
      >
        <header className="border-border flex items-start justify-between gap-3 border-b px-6 py-4">
          <div className="flex min-w-0 items-center gap-3">
            <div className="bg-primary/10 text-primary flex h-10 w-10 shrink-0 items-center justify-center rounded-2xl">
              <FileText size={18} aria-hidden="true" />
            </div>
            <div className="min-w-0">
              <p className="text-ink/50 text-xs font-semibold uppercase">
                {formatLabel(source.category)}
              </p>
              <h2 className="font-heading text-ink truncate text-base font-bold">
                {source.label}
              </h2>
            </div>
          </div>
          <Button
            type="button"
            variant="ghost"
            size="sm"
            onClick={onClose}
            aria-label="Close source details"
            className="h-9 w-9 shrink-0 px-0 py-0"
          >
            <X size={18} aria-hidden="true" />
          </Button>
        </header>

        <div className="flex-1 overflow-y-auto p-6">
          {isPending ? (
            <Pending rows={5} label="Loading source details" className="p-0" />
          ) : error ? (
            <div className="flex flex-col items-center justify-center gap-3 py-12 text-center">
              <div className="bg-status-severe-bg text-status-severe-text flex h-11 w-11 items-center justify-center rounded-2xl">
                {isForbidden ? (
                  <Lock size={20} aria-hidden="true" />
                ) : (
                  <AlertCircle size={20} aria-hidden="true" />
                )}
              </div>
              <p
                role="alert"
                className="font-heading text-ink text-sm font-bold"
              >
                {isForbidden
                  ? "You don't have permission to view this record."
                  : isNotFound
                    ? "This medical record is no longer available."
                    : "Couldn't load this medical record."}
              </p>
              {!isForbidden && !isNotFound && (
                <Button size="sm" disabled={isFetching} onClick={onRetry}>
                  {isFetching ? "Loading..." : "Retry"}
                </Button>
              )}
            </div>
          ) : detail ? (
            <DetailBody detail={detail} />
          ) : null}
        </div>
      </aside>
    </div>
  );
}
