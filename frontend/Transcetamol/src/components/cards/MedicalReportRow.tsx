import { Download, Eye, FileText } from "lucide-react";
import type { MedicalReportResponse } from "../../types/medical";
import { formatDate, formatLabel } from "../../utils/formatDisplay";
import Button from "../ui/Button";

export default function MedicalReportRow({
  report,
}: {
  report: MedicalReportResponse;
}) {
  return (
    <li className="flex flex-col gap-4 border-b border-stone-200 py-4 last:border-0 sm:flex-row sm:items-center sm:justify-between">
      <div className="flex min-w-0 items-start gap-3">
        <span className="bg-secondary text-primary inline-flex h-10 w-10 shrink-0 items-center justify-center rounded-xl">
          <FileText size={18} aria-hidden="true" />
        </span>
        <div className="min-w-0">
          <h4 className="font-semibold wrap-break-word">{report.title}</h4>
          <p className="mt-1 text-sm text-gray-500">
            {formatLabel(report.documentType)} ·{" "}
            <time dateTime={report.createdAt}>
              {formatDate(report.createdAt)}
            </time>
          </p>
          <p className="mt-1 text-sm break-all">{report.originalFileName}</p>
          {report.description && (
            <p className="mt-2 text-sm whitespace-pre-line">
              {report.description}
            </p>
          )}
        </div>
      </div>
      <div className="flex shrink-0 gap-2">
        <Button
          type="button"
          size="sm"
          variant="secondary"
          className="gap-2"
          disabled
        >
          <Eye size={16} aria-hidden="true" /> View
        </Button>
        <Button
          type="button"
          size="sm"
          variant="outline"
          className="gap-2"
          disabled
        >
          <Download size={16} aria-hidden="true" /> Download
        </Button>
      </div>
    </li>
  );
}
