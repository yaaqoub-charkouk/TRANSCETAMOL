import { useEffect, useState } from "react";
import { ArrowLeft, ArrowRight } from "lucide-react";
import type {
  DashboardQueueData,
  DashboardSection,
} from "../../pages/patient/PatientDashboardTypes";
import DashboardCard from "./DashboardCard";
import QueueEntry from "./QueueEntry";
import Button from "../ui/Button";

type QueueCardProps = { section: DashboardSection<DashboardQueueData> };

export default function QueueCard({ section }: QueueCardProps) {
  const [activeIndex, setActiveIndex] = useState(0);
  const entries = section.data?.entries ?? [];
  const count = entries.length;
  const index = Math.max(0, Math.min(activeIndex, count - 1));

  useEffect(() => {
    if (count < 2) return;
    const timer = setTimeout(() => setActiveIndex((index + 1) % count), 8000);
    return () => clearTimeout(timer);
  }, [index, count]);

  return (
    <DashboardCard className="bg-primary! p-3! sm:px-4!">
      <div className="flex items-center justify-between gap-3">
        <h3 className="font-heading text-xl font-bold text-white">Queue</h3>
        {count > 1 && (
          <div className="flex items-center gap-2">
            <Button
              variant="secondary"
              size="sm"
              type="button"
              className="h-10 w-10 border border-white/75 bg-white p-0 text-teal-900 shadow-sm hover:bg-teal-100 disabled:border-white/40 disabled:bg-transparent disabled:text-white"
              aria-label="Previous queue entry"
              disabled={index === 0}
              onClick={() => setActiveIndex(index - 1)}
            >
              <ArrowLeft className="h-4 w-4 shrink-0" />
            </Button>
            <Button
              variant="secondary"
              size="sm"
              type="button"
              className="h-10 w-10 border border-white/75 bg-white p-0 text-teal-900 shadow-sm hover:bg-teal-100 disabled:border-white/40 disabled:bg-transparent disabled:text-white"
              aria-label="Next queue entry"
              disabled={index === count - 1}
              onClick={() => setActiveIndex(index + 1)}
            >
              <ArrowRight className="h-4 w-4 shrink-0" />
            </Button>
          </div>
        )}
      </div>
      <div className="mt-2">
        {section.status === "UNAVAILABLE" ? (
          <p className="text-sm text-white/80">
            We couldn&apos;t load your queue. Please try again later.
          </p>
        ) : count === 0 ? (
          <p className="text-sm text-white/80">
            You have no queue entries to show.
          </p>
        ) : (
          <QueueEntry entry={entries[index]} />
        )}
      </div>
    </DashboardCard>
  );
}
