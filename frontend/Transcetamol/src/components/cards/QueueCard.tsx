import { useEffect, useState } from "react";
import { ChevronLeft, ChevronRight, Clock3 } from "lucide-react";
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
    <DashboardCard className="border-primary/20 bg-primary/10! border">
      <div className="flex flex-col gap-5 lg:flex-row lg:items-center">
        <div className="flex min-w-0 flex-1 items-center gap-4">
          <div className="bg-primary/15 text-primary shrink-0 rounded-full p-3">
            <Clock3 size={24} />
          </div>
          {section.status === "UNAVAILABLE" ? (
            <p className="text-ink/60 text-sm">
              We couldn&apos;t load your queue. Please try again later.
            </p>
          ) : count === 0 ? (
            <p className="text-ink/60 text-sm">
              You have no queue entries to show.
            </p>
          ) : (
            <QueueEntry entry={entries[index]} />
          )}
        </div>
        {count > 1 && (
          <div className="flex shrink-0 items-center justify-end gap-2">
            <Button
              type="button"
              variant="secondary"
              size="sm"
              className="border-border text-primary h-10 w-10 rounded-full border bg-white p-0!"
              aria-label="Previous queue entry"
              disabled={index === 0}
              onClick={() => setActiveIndex(index - 1)}
            >
              <ChevronLeft size={24} strokeWidth={2.5} className="shrink-0" />
            </Button>
            <Button
              type="button"
              variant="secondary"
              size="sm"
              className="border-border text-primary h-10 w-10 rounded-full border bg-white p-0!"
              aria-label="Next queue entry"
              disabled={index === count - 1}
              onClick={() => setActiveIndex(index + 1)}
            >
              <ChevronRight size={24} strokeWidth={2.5} className="shrink-0" />
            </Button>
          </div>
        )}
      </div>
    </DashboardCard>
  );
}
