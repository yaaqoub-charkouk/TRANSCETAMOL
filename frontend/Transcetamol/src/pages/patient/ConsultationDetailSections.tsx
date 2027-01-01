import { formatDate, formatLabel } from "../../utils/formatDisplay";
import {
  ClipboardList,
  FileText,
  Stethoscope,
  StickyNote,
  type LucideIcon,
} from "lucide-react";
import DashboardCard from "../../components/cards/DashboardCard";
import type {
  ClinicalAssessmentResponse,
  ConsultationDetailsResponse,
  DiagnosisResponse,
  PrescriptionDetailsResponse,
} from "../../types/medical";

function SectionHeading({
  icon: Icon,
  title,
}: {
  icon: LucideIcon;
  title: string;
}) {
  return (
    <h3 className="font-heading flex items-center gap-3 text-xl">
      <span className="bg-secondary text-primary inline-flex h-9 w-9 shrink-0 items-center justify-center rounded-xl">
        <Icon size={20} aria-hidden="true" />
      </span>
      {title}
    </h3>
  );
}

function Field({
  label,
  value,
}: {
  label: string;
  value: string | number | null;
}) {
  if (value === null || value === "") return null;
  return (
    <div>
      <dt className="text-sm font-semibold">{label}</dt>
      <dd className="text-ink/75 text-sm wrap-break-word whitespace-pre-line">
        {value}
      </dd>
    </div>
  );
}

export function ClinicalAssessmentCard({
  assessment,
}: {
  assessment: ClinicalAssessmentResponse | null;
}) {
  return (
    <DashboardCard className="space-y-3">
      <SectionHeading icon={ClipboardList} title="Clinical assessment" />
      {assessment &&
      (assessment.subjectiveNotes ||
        assessment.objectiveFindings ||
        assessment.assessmentSummary) ? (
        <dl className="space-y-3">
          <Field label="Subjective notes" value={assessment.subjectiveNotes} />
          <Field
            label="Objective findings"
            value={assessment.objectiveFindings}
          />
          <Field
            label="Assessment summary"
            value={assessment.assessmentSummary}
          />
        </dl>
      ) : (
        <p>No clinical assessment recorded.</p>
      )}
    </DashboardCard>
  );
}

export function DiagnosesCard({
  diagnoses,
}: {
  diagnoses: DiagnosisResponse[];
}) {
  return (
    <DashboardCard className="min-w-0 flex-1 space-y-3">
      <SectionHeading icon={Stethoscope} title="Diagnoses" />
      {diagnoses.length ? (
        <ul className="divide-y divide-stone-200">
          {diagnoses.map((d) => (
            <li key={d.id} className="space-y-2 py-3">
              <div className="flex flex-wrap items-center gap-2">
                <h4 className="font-semibold">{d.label}</h4>
                {d.primary && (
                  <span className="bg-secondary text-primary rounded-full px-2 py-1 text-xs">
                    Primary
                  </span>
                )}
              </div>
              <p className="text-sm">
                {[
                  formatLabel(d.status),
                  d.severity && formatLabel(d.severity),
                  d.code,
                ]
                  .filter(Boolean)
                  .join(", ")}
              </p>
              {d.description && (
                <p className="text-sm wrap-break-word whitespace-pre-line">
                  {d.description}
                </p>
              )}
            </li>
          ))}
        </ul>
      ) : (
        <p>No diagnoses recorded.</p>
      )}
    </DashboardCard>
  );
}

export function ConsultationPrescriptionCard({
  prescription,
}: {
  prescription: PrescriptionDetailsResponse | null;
}) {
  return (
    <section id="prescription" className="min-w-0 flex-1 scroll-mt-20">
      <DashboardCard className="space-y-3">
        <SectionHeading icon={FileText} title="Prescription" />
        {prescription ? (
          <>
            <p>
              {formatLabel(prescription.status)}
              {prescription.validUntil &&
                " - Valid until " + formatDate(prescription.validUntil)}
            </p>
            {prescription.generalInstructions && (
              <p className="text-sm wrap-break-word whitespace-pre-line">
                {prescription.generalInstructions}
              </p>
            )}
            {prescription.items.length ? (
              <ul className="divide-y divide-stone-200">
                {prescription.items.map((item) => (
                  <li
                    key={item.id}
                    className="space-y-2 border-t border-stone-200 py-3"
                  >
                    <h4 className="font-semibold">{item.label}</h4>
                    <p className="text-ink/70 text-sm">
                      {formatLabel(item.type)}
                    </p>
                    <dl className="space-y-2">
                      <Field label="Details" value={item.details} />
                      <Field
                        label="Dosage"
                        value={[item.dosage, item.dosageUnit]
                          .filter(Boolean)
                          .join(" ")}
                      />
                      <Field label="Frequency" value={item.frequency} />
                      <Field label="Duration" value={item.duration} />
                      <Field label="Route" value={item.route} />
                      <Field label="Quantity" value={item.quantity} />
                      <Field label="Instructions" value={item.instructions} />
                      <Field label="Priority" value={item.priority} />
                    </dl>
                  </li>
                ))}
              </ul>
            ) : (
              <p>No items recorded in this prescription.</p>
            )}
          </>
        ) : (
          <p>No prescription recorded.</p>
        )}
      </DashboardCard>
    </section>
  );
}

export function DoctorNoteCard({
  note,
}: {
  note: ConsultationDetailsResponse["doctorNote"];
}) {
  if (!note?.content) return null;

  return (
    <DashboardCard className="space-y-3">
      <SectionHeading icon={StickyNote} title="Doctor note" />
      <p className="text-ink/75 text-sm wrap-break-word whitespace-pre-line">
        {note.content}
      </p>
    </DashboardCard>
  );
}
