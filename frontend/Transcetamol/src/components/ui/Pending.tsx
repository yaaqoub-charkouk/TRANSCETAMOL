import clsx from "clsx";

interface PendingProps {
  rows?: number;
  label?: string;
  className?: string;
}

export default function Pending({
  rows = 3,
  label = "Loading...",
  className,
}: PendingProps) {
  return (
    <div
      role="status"
      aria-busy="true"
      aria-label={label}
      className={clsx("space-y-2 p-2", className)}
    >
      {Array.from({ length: rows }).map((_, index) => (
        <div key={index} className="flex items-center gap-3 p-1">
          <div className="bg-canvas h-10 w-10 shrink-0 animate-pulse rounded-full" />
          <div className="flex-1 space-y-1.5">
            <div className="bg-canvas h-3.5 w-2/3 animate-pulse rounded-full" />
            <div className="bg-canvas h-3 w-1/3 animate-pulse rounded-full" />
          </div>
        </div>
      ))}
    </div>
  );
}
