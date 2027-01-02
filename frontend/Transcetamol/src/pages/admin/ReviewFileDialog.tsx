import { Eye } from "lucide-react";
import { useEffect, useState } from "react";
import Button from "../../components/ui/Button";
import Dialog from "../../components/ui/Dialog";
import Pending from "../../components/ui/Pending";
import { secureResponse } from "../../services/api";

export function ReviewFile({ path, title }: { path: string; title: string }) {
  const [open, setOpen] = useState(false);
  const [attempt, setAttempt] = useState(0);
  const [preview, setPreview] = useState<{
    url: string;
    type: string;
  } | null>(null);
  const [failed, setFailed] = useState(false);

  useEffect(() => {
    if (!open) return;
    const controller = new AbortController();
    let objectUrl = "";

    secureResponse(path, { signal: controller.signal })
      .then((response) => response.blob())
      .then((blob) => {
        if (controller.signal.aborted) return;
        objectUrl = URL.createObjectURL(blob);
        setPreview({ url: objectUrl, type: blob.type });
      })
      .catch(() => {
        if (!controller.signal.aborted) {
          setFailed(true);
        }
      });

    return () => {
      controller.abort();
      if (objectUrl) {
        URL.revokeObjectURL(objectUrl);
      }
    };
  }, [path, open, attempt]);

  const handleOpen = () => {
    setFailed(false);
    setPreview(null);
    setOpen(true);
  };

  const handleRetry = () => {
    setFailed(false);
    setPreview(null);
    setAttempt((prev) => prev + 1);
  };

  return (
    <>
      <Button
        type="button"
        size="sm"
        variant="outline"
        className="gap-2 bg-white"
        onClick={handleOpen}
      >
        <Eye size={16} aria-hidden="true" />
        View file
      </Button>

      <Dialog
        open={open}
        onClose={() => setOpen(false)}
        title={title}
        size="full"
      >
        {failed ? (
          <section className="space-y-3">
            <p role="alert" className="text-status-severe-text text-sm">
              Couldn&apos;t open this file. Please try again.
            </p>
            <Button
              type="button"
              size="sm"
              variant="outline"
              onClick={handleRetry}
            >
              Retry
            </Button>
          </section>
        ) : !preview ? (
          <Pending rows={3} label="Loading file preview" />
        ) : preview.type === "application/pdf" ? (
          <iframe
            title={title}
            src={preview.url}
            className="border-border h-144 w-full rounded-2xl border"
          />
        ) : ["image/jpeg", "image/png", "image/webp"].includes(preview.type) ? (
          <img
            alt={title}
            src={preview.url}
            className="mx-auto max-h-144 rounded-2xl object-contain"
          />
        ) : (
          <a
            className="text-primary text-sm font-semibold underline"
            href={preview.url}
            download={title}
          >
            Download file
          </a>
        )}
      </Dialog>
    </>
  );
}
