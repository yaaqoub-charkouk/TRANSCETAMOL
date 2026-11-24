import { formatDate } from "../../utils/formatDisplay";
import { ArrowRight } from "lucide-react";
import { useNavigate } from "react-router";
import Button from "../ui/Button";
import type { PrescriptionResponse } from "../../types/medical";
import DoctorAvatar from "./DoctorAvatar";

const statusStyles = {
  DRAFT: "bg-amber-50 text-amber-800",
  FINAL: "bg-primary/20 text-primary",
  CANCELLED: "bg-red-50 text-red-600",
} satisfies Record<PrescriptionResponse["status"], string>;


export default function PrescriptionCard({
  prescription,
}: {
  prescription: PrescriptionResponse;
}) {
  const navigate = useNavigate();
  const { doctor, status, generalInstructions, createdAt, validUntil } =
    prescription;
  return (
    <div className="flex flex-wrap items-center justify-between gap-3 border-b-2 border-stone-200 py-3">
      <div className="flex min-w-0 items-start gap-3">
        <DoctorAvatar doctor={doctor} />
        <div className="min-w-0">
          <p className="font-bold">
            Dr. {doctor.firstName} {doctor.lastName}
          </p>
          <p className="text-sm text-gray-500">{doctor.specialty}</p>
          {generalInstructions && (
            <p className="mt-1 text-sm">{generalInstructions}</p>
          )}
        </div>
      </div>
      <div className="flex items-center gap-4">
        <div className="text-end text-sm text-gray-500">
          <p>Created {formatDate(createdAt)}</p>
          {validUntil && <p>Valid until {formatDate(validUntil)}</p>}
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
        className="gap-2"
        onClick={() =>
          navigate(
            `/patient/medical-folder/consultations/${prescription.consultationId}#prescription`,
            { state: { fromTab: "prescriptions" } },
          )
        }
      >
        View prescription <ArrowRight size={16} aria-hidden="true" />
      </Button>
    </div>
  );
}
