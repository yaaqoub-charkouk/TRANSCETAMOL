import {
  CalendarDays,
  Clock,
  FolderOpen,
  MoreHorizontal,
  UserMinus,
} from "lucide-react";
import { useEffect, useRef, useState } from "react";
import { Link } from "react-router";
import type { FamilyRequest, ResponsibleChild } from "../../../types/family";
import { formatDashboardDate, formatLabel } from "../../../utils/formatDisplay";
import DashboardCard from "../../cards/DashboardCard";
import Avatar from "../../ui/Avatar";
import { formatChildName } from "./formatChildName";

export interface ChildRowProps {
  child: ResponsibleChild;
  pendingRemoval?: FamilyRequest;
  onRequestRemoval?: (child: ResponsibleChild) => void;
}

export default function ChildRow({
  child,
  pendingRemoval,
  onRequestRemoval,
}: ChildRowProps) {
  const [menuOpen, setMenuOpen] = useState(false);
  const menuRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (!menuOpen) return;

    const handleMouseDown = (event: MouseEvent) => {
      if (menuRef.current && !menuRef.current.contains(event.target as Node)) {
        setMenuOpen(false);
      }
    };
    const handleKeyDown = (event: KeyboardEvent) => {
      if (event.key === "Escape") setMenuOpen(false);
    };

    document.addEventListener("mousedown", handleMouseDown);
    document.addEventListener("keydown", handleKeyDown);
    return () => {
      document.removeEventListener("mousedown", handleMouseDown);
      document.removeEventListener("keydown", handleKeyDown);
    };
  }, [menuOpen]);

  const displayName = formatChildName(
    child.patientFirstName,
    child.patientLastName,
  );
  const removalDisabled = Boolean(pendingRemoval) || !onRequestRemoval;

  return (
    <DashboardCard className="border-border space-y-4 border p-5">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div className="flex min-w-0 items-center gap-3.5">
          <Avatar
            firstName={child.patientFirstName ?? ""}
            lastName={child.patientLastName ?? ""}
            alt={displayName}
            className="h-12 w-12 text-base"
          />
          <div className="min-w-0 space-y-1">
            <div className="flex flex-wrap items-center gap-2">
              <h2 className="font-heading text-ink truncate text-base font-bold">
                {displayName}
              </h2>
              <span className="bg-primary/10 text-primary rounded-full px-2.5 py-0.5 text-xs font-semibold">
                {formatLabel(child.relationship)}
              </span>
            </div>
            <p className="text-ink/55 text-xs">
              Linked since {formatDashboardDate(child.assignedAt)}
            </p>
          </div>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          <Link
            to={`/patient/family/${child.patientId}/folder`}
            className="border-border hover:border-primary/40 hover:bg-primary/5 text-ink inline-flex items-center gap-2 rounded-2xl border bg-white px-3.5 py-2 text-xs font-semibold transition-colors"
          >
            <FolderOpen
              size={15}
              aria-hidden="true"
              className="text-primary shrink-0"
            />
            Medical folder
          </Link>

          <button
            type="button"
            disabled
            title="Available once appointments page is ready"
            className="border-border text-ink/45 inline-flex cursor-not-allowed items-center gap-2 rounded-2xl border bg-stone-50 px-3.5 py-2 text-xs font-semibold"
          >
            <CalendarDays size={15} aria-hidden="true" className="shrink-0" />
            Appointments
          </button>

          <div ref={menuRef} className="relative">
            <button
              type="button"
              aria-label={`More actions for ${displayName}`}
              aria-haspopup="menu"
              aria-expanded={menuOpen}
              onClick={() => setMenuOpen((prev) => !prev)}
              className="border-border hover:bg-canvas text-ink/70 inline-flex h-9 w-9 cursor-pointer items-center justify-center rounded-full border bg-white transition-colors"
            >
              <MoreHorizontal size={16} aria-hidden="true" />
            </button>

            {menuOpen && (
              <div
                role="menu"
                className="border-border absolute right-0 z-20 mt-2 w-48 rounded-2xl border bg-white p-1.5 shadow-lg"
              >
                <button
                  type="button"
                  role="menuitem"
                  disabled={removalDisabled}
                  onClick={() => {
                    setMenuOpen(false);
                    onRequestRemoval?.(child);
                  }}
                  className="text-status-severe-text hover:bg-status-severe-bg/50 disabled:text-ink/35 flex w-full cursor-pointer items-center gap-2 rounded-xl px-3 py-2 text-left text-xs font-semibold transition-colors disabled:cursor-not-allowed disabled:hover:bg-transparent"
                >
                  <UserMinus size={14} aria-hidden="true" />
                  {pendingRemoval ? "Removal pending" : "Request removal"}
                </button>
              </div>
            )}
          </div>
        </div>
      </div>

      {pendingRemoval && (
        <div className="bg-status-pending-bg text-status-pending-text flex items-center gap-2 rounded-2xl px-4 py-2.5 text-xs font-medium">
          <Clock size={14} aria-hidden="true" className="shrink-0" />
          <span>
            Removal request pending review · submitted{" "}
            {formatDashboardDate(pendingRemoval.submittedAt)}
          </span>
        </div>
      )}
    </DashboardCard>
  );
}
