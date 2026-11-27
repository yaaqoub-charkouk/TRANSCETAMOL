import AllergySeverityBadge from "./AllergySeverityBadge";
import { ShieldAlert } from "lucide-react";
import type { AllergyResponse } from "../../types/medical";
import { formatDate, formatLabel } from "../../utils/formatDisplay";
import DashboardCard from "./DashboardCard";

const clinicalStatusStyles = {
  ACTIVE: "bg-secondary text-primary",
  RESOLVED: "bg-gray-100 text-gray-700",
} satisfies Record<AllergyResponse["clinicalStatus"], string>;

const verificationStyles = {
  SUSPECTED: "bg-amber-50 text-amber-800",
  CONFIRMED: "bg-secondary text-primary",
} satisfies Record<AllergyResponse["verificationStatus"], string>;

export default function AllergyCard({ allergy }: { allergy: AllergyResponse }) {
  return (
    <DashboardCard className="space-y-4">
      <div className="flex items-start justify-between gap-3">
        <div className="flex min-w-0 items-center gap-3">
          <span className="bg-secondary text-primary inline-flex h-10 w-10 shrink-0 items-center justify-center rounded-xl">
            <ShieldAlert size={20} aria-hidden="true" />
          </span>
          <div className="min-w-0">
            <h4 className="font-heading text-lg wrap-break-word">
              {allergy.allergen}
            </h4>
            <p className="text-sm text-gray-500">
              {formatLabel(allergy.allergyType)}
            </p>
          </div>
        </div>
        <AllergySeverityBadge severity={allergy.severity} />
      </div>
      <dl className="grid grid-cols-2 gap-3 text-sm">
        <div>
          <dt className="text-gray-500">Clinical status</dt>
          <dd
            className={`mt-1 w-fit rounded-full px-2 py-0.5 text-xs font-semibold ${clinicalStatusStyles[allergy.clinicalStatus]}`}
          >
            {formatLabel(allergy.clinicalStatus)}
          </dd>
        </div>
        <div>
          <dt className="text-gray-500">Verification</dt>
          <dd
            className={`mt-1 w-fit rounded-full px-2 py-0.5 text-xs font-semibold ${verificationStyles[allergy.verificationStatus]}`}
          >
            {formatLabel(allergy.verificationStatus)}
          </dd>
        </div>
        {allergy.reaction && (
          <div className="col-span-2">
            <dt className="text-gray-500">Reaction</dt>
            <dd>{allergy.reaction}</dd>
          </div>
        )}
        {allergy.discoveredAt && (
          <div className="col-span-2">
            <dt className="text-gray-500">Date discovered</dt>
            <dd>
              <time dateTime={allergy.discoveredAt}>
                {formatDate(allergy.discoveredAt)}
              </time>
            </dd>
          </div>
        )}
        {allergy.notes && (
          <div className="col-span-2">
            <dt className="text-gray-500">Notes</dt>
            <dd className="wrap-break-word whitespace-pre-line">
              {allergy.notes}
            </dd>
          </div>
        )}
      </dl>
    </DashboardCard>
  );
}
