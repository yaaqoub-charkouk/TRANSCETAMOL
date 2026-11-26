import type { TreatmentResponse } from "../../types/medical";
import { formatDate } from "../../utils/formatDisplay";
import { Pill } from "lucide-react";

interface TreatmentCardProps {
  title: string;
  currentInstructions?: string | null;
  status: TreatmentResponse["status"];
  startDate: string;
  endDate?: string | null;
  description?: string | null;
  diagnosisLabel?: string | null;
  view?: "compact" | "full";
}

const statusStyles = {
  ACTIVE: {
    background: "bg-primary/20",
    text: "text-primary",
    icon: "fill-primary/60",
  },
  PAUSED: {
    background: "bg-amber-50",
    text: "text-amber-800",
    icon: "fill-amber-500",
  },
  COMPLETED: {
    background: "bg-gray-200",
    text: "text-gray-400",
    icon: "fill-gray-400",
  },
  CANCELLED: {
    background: "bg-red-50",
    text: "text-red-600",
    icon: "fill-red-500",
  },
};

export default function TreatmentCard({
  title,
  currentInstructions,
  status,
  startDate,
  endDate,
  description,
  diagnosisLabel,
  view = "compact",
}: TreatmentCardProps) {
  const style = statusStyles[status];
  return (
    <div className="flex justify-between border-b-2 border-stone-200 py-3">
      <div className="flex gap-3">
        <div
          className={`flex h-10 w-10 shrink-0 items-center justify-center rounded-xl ${style.background}`}
        >
          <Pill className={`h-4 w-4 ${style.icon}`} />
        </div>
        <div className="flex flex-col">
          <p className="font-bold">{title}</p>
          {view === "full" && description && (
            <p className="text-sm">{description}</p>
          )}
          {currentInstructions && (
            <span className="text-sm text-gray-400">{currentInstructions}</span>
          )}
          {view === "full" && diagnosisLabel && (
            <p className="text-sm">Diagnosis: {diagnosisLabel}</p>
          )}
        </div>
      </div>
      <div className="flex items-center gap-6">
        <div className="text-end">
          <p className="text-sm font-semibold">Started</p>
          <span className="text-sm text-gray-400">
            {formatDate(startDate)}
          </span>
          {view === "full" && endDate && (
            <p className="text-sm text-gray-400">
              Ended {formatDate(endDate)}
            </p>
          )}
        </div>
        {view === "full" && (
          <span
            className={`rounded-full px-2 py-2 text-xs font-semibold ${style.background} ${style.text}`}
          >
            {status}
          </span>
        )}
      </div>
    </div>
  );
}
