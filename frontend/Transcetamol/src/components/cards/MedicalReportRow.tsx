import { Download, Eye, FileText } from "lucide-react";
import type { MedicalReportResponse } from "../../types/medical";
import { formatDate, formatLabel } from "../../utils/formatDisplay";
import Button from "../ui/Button";
import { useEffect, useRef, useState } from "react";
import { fetchFile } from "../../hooks/useProfilePicture";
import { toast } from "react-toastify";

export default function MedicalReportRow({
  report,
}: {
  report: MedicalReportResponse;
}) {
  const [isFetching, setIsFetching] = useState(false);
  const [previewError, setPreviewError] = useState(false);
  const [previewUrl, setPreviewUrl] = useState<string | null>(null);
  const dialogRef = useRef<HTMLDialogElement>(null);

  useEffect(() => {
    if (!previewUrl) return;
    return () => setPreviewUrl(null);
  }, [previewUrl]);

  const handleFetch = async (type: string) => {
    if (!dialogRef.current || isFetching) return;
    try {
      setIsFetching(true);
      setPreviewError(false);
      const blob = await fetchFile(report.fileId);
      const url = URL.createObjectURL(blob);
      if (type === "download") {
        const link = document.createElement("a");
        link.href = url;
        link.download = report.originalFileName;
        link.click();
        toast.success("File downloaded successfully");
      } else {
        const dialog = dialogRef?.current;
        dialog.showModal();
        if (dialog.open) {
          const pdf = blob.slice(0, blob.size, "application/pdf");
          const pdfUrl = URL.createObjectURL(pdf);
          setPreviewUrl(pdfUrl);
        }
      }
      URL.revokeObjectURL(url);
    } catch (error) {
      setPreviewError(true);
      console.error(error);
      toast.error("Failed to fetch file");
    } finally {
      setIsFetching(false);
    }
  };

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
      <div
        className="flex shrink-0 gap-2"
        onClick={() => dialogRef.current?.close()}
      >
        <Button
          type="button"
          size="sm"
          variant="secondary"
          className="gap-2"
          disabled={isFetching || report.contentType !== "application/pdf"}
          onClick={() => handleFetch("view")}
        >
          <Eye size={16} aria-hidden="true" /> View
        </Button>
        <dialog
          ref={dialogRef}
          aria-label={report.title}
          onClose={() => setPreviewUrl(null)}
          className="m-auto w-11/12 max-w-4xl rounded-xl p-4 backdrop:bg-black/50"
        >
          <div className="mb-4 flex items-center justify-between gap-4">
            <h2 className="font-heading text-lg">{report.title}</h2>
            <Button
              variant="outline"
              size="sm"
              type="button"
              onClick={() => dialogRef.current?.close()}
            >
              Close
            </Button>
          </div>
          {isFetching && <p role="status">Loading...</p>}
          {previewError && <p role="alert">Could&apos;t load this report</p>}
          {previewUrl && (
            <iframe
              src={previewUrl}
              title={report.title}
              className="h-[70vh] w-full rounded-lg"
            />
          )}
        </dialog>
        <Button
          type="button"
          size="sm"
          variant="outline"
          className="gap-2"
          onClick={() => handleFetch("download")}
          disabled={isFetching}
        >
          <Download size={16} aria-hidden="true" /> Download
        </Button>
      </div>
    </li>
  );
}
