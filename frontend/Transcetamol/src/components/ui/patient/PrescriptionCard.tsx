import { Pill } from "lucide-react";

interface PrescriptionCardProps {
  title: string;
  prescription: string;
  status: "active" | "expired";
  date: Date;
  days?: number;
  doctor: string;
  addStatus?: boolean;
}

export default function PrescriptionCard({
  title,
  prescription,
  status,
  date,
  days,
  doctor,
  addStatus,
}: PrescriptionCardProps) {
  return (
    <div className="flex justify-between border-b-2 border-stone-200 py-3">
      <div className="flex gap-3">
        <div
          className={`flex h-10 w-10 shrink-0 items-center justify-center rounded-xl ${status === "active" ? "bg-primary/20" : "bg-gray-200"}`}
        >
          <Pill
            className={`h-4 w-4 ${status === "active" ? "fill-primary/60" : "fill-gray-400"}`}
          />
        </div>
        <div className="flex flex-col">
          <p className="font-bold">{title}</p>
          <span className="text-sm text-gray-400">{prescription}</span>
        </div>
      </div>
      {days !== undefined && days > 0 && (
        <div className="flex flex-col items-center">
          <span className="text-sm font-semibold text-gray-500">Days left</span>
          <span className="text-primary text-sm">{days}</span>
        </div>
      )}
      <div className="flex items-center gap-6">
        <div className="text-right">
          <p className="text-sm font-semibold">{doctor}</p>
          <span className="text-sm text-gray-400">
            {date.toLocaleDateString()}
          </span>
        </div>
        {addStatus && (
          <span
            className={`rounded-full px-2 py-2 text-xs font-semibold ${status === "active" ? "bg-primary/20 text-primary" : "bg-gray-200 text-gray-400"}`}
          >
            {status.toUpperCase()}
          </span>
        )}
      </div>
    </div>
  );
}
