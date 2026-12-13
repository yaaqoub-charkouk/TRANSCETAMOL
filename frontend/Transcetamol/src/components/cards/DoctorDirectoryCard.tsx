import type { ReactNode } from "react";
import { ArrowRight, Star } from "lucide-react";
import type {
  DoctorPublicResponse,
  MyDoctorsResponse,
} from "../../types/medical";
import { formatDate, formatLabel } from "../../utils/formatDisplay";
import Button from "../ui/Button";
import DashboardCard from "./DashboardCard";
import DoctorAvatar from "./DoctorAvatar";
import DoctorPracticeDetails from "./DoctorPracticeDetails";

const statusStyles = {
  ACTIVE: "bg-primary/20 text-primary",
  REFERRED: "bg-amber-100 text-amber-800",
  ENDED: "bg-gray-200 text-gray-600",
} satisfies Record<MyDoctorsResponse["status"], string>;

interface DoctorDirectoryCardProps {
  doctor: DoctorPublicResponse;
  relationship?: Pick<
    MyDoctorsResponse,
    "primaryDoctor" | "status" | "assignedAt"
  >;
  onViewProfile?: () => void;
  friendAction?: ReactNode;
}

export default function DoctorDirectoryCard({
  doctor,
  relationship,
  onViewProfile,
  friendAction,
}: DoctorDirectoryCardProps) {
  return (
    <DashboardCard className="border-border/70 flex h-full min-w-0 flex-col gap-4 border transition-shadow hover:shadow-md">
      <div className="flex flex-wrap items-start justify-between gap-3">
        <div className="flex min-w-0 items-start gap-3">
          <DoctorAvatar doctor={doctor} />
          <div className="min-w-0">
            <h3 className="font-heading text-lg font-semibold wrap-break-word">
              Dr. {doctor.firstName} {doctor.lastName}
            </h3>
            <p className="text-sm text-gray-500">{doctor.specialtyName}</p>
            {relationship?.primaryDoctor && (
              <span className="text-primary mt-1 inline-flex items-center gap-1 text-xs font-semibold">
                <Star size={14} aria-hidden="true" />
                {relationship.status === "ENDED"
                  ? "Former primary doctor"
                  : "Primary doctor"}
              </span>
            )}
          </div>
        </div>
        {relationship && (
          <span
            className={`rounded-full px-3 py-1 text-xs font-semibold ${statusStyles[relationship.status]}`}
          >
            {formatLabel(relationship.status)}
          </span>
        )}
      </div>

      <DoctorPracticeDetails doctor={doctor} />

      <footer className="mt-auto flex flex-wrap items-center justify-between gap-3 border-t border-stone-200 pt-3">
        {relationship && (
          <span className="text-sm text-gray-500">
            Assigned on{" "}
            <time dateTime={relationship.assignedAt}>
              {formatDate(relationship.assignedAt)}
            </time>
          </span>
        )}
        <div className="ml-auto flex flex-wrap items-center gap-2">
          {friendAction}
          {onViewProfile && (
            <Button
              type="button"
              variant="secondary"
              size="sm"
              className="gap-2"
              onClick={onViewProfile}
            >
              View profile <ArrowRight size={16} aria-hidden="true" />
            </Button>
          )}
        </div>
      </footer>
    </DashboardCard>
  );
}
