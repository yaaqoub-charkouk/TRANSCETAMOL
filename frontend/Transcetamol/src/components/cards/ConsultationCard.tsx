import { formatDate } from "../../utils/formatDisplay";
import { ArrowRight } from "lucide-react";
import ConsultationModeLabel from "./ConsultationModeLabel";
import { useNavigate } from "react-router";
import type { ConsultationResponse } from "../../types/medical";
import Button from "../ui/Button";
import DoctorAvatar from "./DoctorAvatar";

const statusStyles = {
  OPEN: "bg-primary/20 text-primary",
  CLOSED: "bg-gray-200 text-gray-600",
} satisfies Record<ConsultationResponse["status"], string>;

export default function ConsultationCard({
  consultation,
  fromTab = "consultations",
  fromPath,
  onSelectConsultation,
}: {
  consultation: ConsultationResponse;
  fromTab?: "overview" | "consultations";
  fromPath?: string;
  onSelectConsultation?: (consultationId: string) => void;
}) {
  const navigate = useNavigate();
  const { doctor, status, mode, startedAt, chiefComplaint } = consultation;
  const detailBasePath = fromPath?.startsWith("/doctor")
    ? "/doctor/consultations"
    : "/patient/medical-folder/consultations";

  return (
    <article className="flex min-w-0 flex-col gap-4 rounded-2xl border border-stone-200 p-4">
      <div className="flex min-w-0 items-start gap-3">
        <DoctorAvatar doctor={doctor} />
        <div className="min-w-0">
          <h4 className="font-bold">
            Dr. {doctor.firstName} {doctor.lastName}
          </h4>
          <p className="text-sm text-gray-500">{doctor.specialty}</p>
        </div>
      </div>
      {chiefComplaint && (
        <p className="text-sm wrap-break-word">
          Reason for visit: {chiefComplaint}
        </p>
      )}
      <div className="mt-auto flex items-center justify-between gap-3">
        <div className="text-sm text-gray-500">
          <time dateTime={startedAt}>{formatDate(startedAt)}</time>
          <p>
            <ConsultationModeLabel mode={mode} />
          </p>
        </div>
        <span
          className={`rounded-full px-2 py-2 text-xs font-semibold ${statusStyles[status]}`}
        >
          {status}
        </span>
      </div>
      <Button
        type="button"
        variant="secondary"
        size="sm"
        className="gap-2 self-start"
        onClick={() => {
          if (onSelectConsultation) {
            onSelectConsultation(consultation.id);
            return;
          }
          navigate(`${detailBasePath}/${consultation.id}`, {
            state: { fromTab, fromPath },
          });
        }}
      >
        View details <ArrowRight size={16} aria-hidden="true" />
      </Button>
    </article>
  );
}
