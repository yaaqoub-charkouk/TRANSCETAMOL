import { ChevronLeft, ChevronRight } from "lucide-react";
import Button from "../../ui/Button";

export interface AppointmentPaginationProps {
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  itemLabel: { singular: string; plural: string };
  disabled?: boolean;
  onPageChange: (nextPage: number) => void;
}

function getVisiblePages(
  currentPage: number,
  totalPages: number,
): Array<number | "ellipsis"> {
  if (totalPages <= 5) {
    return Array.from({ length: totalPages }, (_, index) => index);
  }

  const pages: Array<number | "ellipsis"> = [0];
  const start = Math.max(1, currentPage - 1);
  const end = Math.min(totalPages - 2, currentPage + 1);

  if (start > 1) pages.push("ellipsis");
  for (let i = start; i <= end; i++) {
    pages.push(i);
  }
  if (end < totalPages - 2) pages.push("ellipsis");
  pages.push(totalPages - 1);

  return pages;
}

export default function AppointmentPagination({
  page,
  size,
  totalElements,
  totalPages,
  itemLabel,
  disabled = false,
  onPageChange,
}: AppointmentPaginationProps) {
  if (totalElements === 0) return null;

  const fromItem = page * size + 1;
  const toItem = Math.min((page + 1) * size, totalElements);
  const label = totalElements === 1 ? itemLabel.singular : itemLabel.plural;
  const visiblePages = getVisiblePages(page, totalPages);

  return (
    <div className="flex flex-wrap items-center justify-between gap-3 pt-1">
      <p className="text-ink/60 text-sm">
        {fromItem}-{toItem} of {totalElements} {label}
      </p>

      {totalPages > 1 && (
        <nav aria-label="Pagination" className="flex items-center gap-1.5">
          <Button
            type="button"
            variant="outline"
            size="xs"
            disabled={disabled || page <= 0}
            onClick={() => onPageChange(page - 1)}
            aria-label="Previous page"
            className="h-9 w-9 bg-white p-0"
          >
            <ChevronLeft size={16} aria-hidden="true" />
          </Button>

          {visiblePages.map((entry, index) =>
            entry === "ellipsis" ? (
              <span
                key={`ellipsis-${index}`}
                className="text-ink/40 px-1.5 text-sm"
                aria-hidden="true"
              >
                ...
              </span>
            ) : (
              <Button
                key={entry}
                type="button"
                variant={entry === page ? "primary" : "outline"}
                size="xs"
                disabled={disabled}
                aria-current={entry === page ? "page" : undefined}
                onClick={() => onPageChange(entry)}
                className={
                  entry === page
                    ? "h-9 min-w-9 text-sm"
                    : "h-9 min-w-9 bg-white text-sm"
                }
              >
                {entry + 1}
              </Button>
            ),
          )}

          <Button
            type="button"
            variant="outline"
            size="xs"
            disabled={disabled || page >= totalPages - 1}
            onClick={() => onPageChange(page + 1)}
            aria-label="Next page"
            className="h-9 w-9 bg-white p-0"
          >
            <ChevronRight size={16} aria-hidden="true" />
          </Button>
        </nav>
      )}
    </div>
  );
}
