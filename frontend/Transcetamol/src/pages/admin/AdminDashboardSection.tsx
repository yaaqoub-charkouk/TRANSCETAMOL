import type { ReactNode } from "react";
import DashboardCard from "../../components/cards/DashboardCard";
import Pending from "../../components/ui/Pending";
import Button from "../../components/ui/Button";

interface Props {
  title: string;
  description: string;
  loading: boolean;
  error: boolean;
  fetching: boolean;
  onRetry: () => void;
  children: ReactNode;
}

export default function AdminDashboardSection({
  title,
  description,
  loading,
  error,
  fetching,
  onRetry,
  children,
}: Props) {
  return (
    <DashboardCard className="flex flex-col gap-4">
      <header>
        <h2 className="font-heading text-ink text-lg font-bold">{title}</h2>
        <p className="mt-1 text-sm text-gray-500">{description}</p>
      </header>
      {loading ? (
        <Pending rows={3} label={`Loading ${title.toLowerCase()}`} />
      ) : error ? (
        <section className="space-y-3">
          <p role="alert" className="text-sm text-gray-500">
            Couldn&apos;t load {title.toLowerCase()}.
          </p>
          <Button
            type="button"
            variant="outline"
            size="sm"
            disabled={fetching}
            onClick={onRetry}
          >
            Retry
          </Button>
        </section>
      ) : (
        children
      )}
    </DashboardCard>
  );
}
