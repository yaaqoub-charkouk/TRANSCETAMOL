import clsx from "clsx";
import { X } from "lucide-react";
import { type ReactNode, useEffect, useId, useRef } from "react";

const sizeClasses = {
  md: "max-w-md",
  lg: "max-w-lg",
  xl: "max-w-xl",
  "2xl": "max-w-3xl",
  full: "max-w-5xl",
} as const;

export interface DialogProps {
  open: boolean;
  onClose: () => void;
  title: string;
  description?: ReactNode;
  preventClose?: boolean;
  size?: keyof typeof sizeClasses;
  children: ReactNode;
}

export default function Dialog({
  open,
  onClose,
  title,
  description,
  preventClose = false,
  size = "lg",
  children,
}: DialogProps) {
  const titleId = useId();
  const dialogRef = useRef<HTMLDialogElement>(null);

  useEffect(() => {
    const dialog = dialogRef.current;
    if (!dialog) return;

    if (open && !dialog.open) {
      dialog.showModal();
    } else if (!open && dialog.open) {
      dialog.close();
    }
  }, [open]);

  const handleClose = () => {
    if (preventClose) return;
    onClose();
  };

  return (
    <dialog
      ref={dialogRef}
      aria-labelledby={titleId}
      onCancel={(event) => {
        event.preventDefault();
        handleClose();
      }}
      onClick={(event) => {
        if (event.target === event.currentTarget) {
          handleClose();
        }
      }}
      className={clsx(
        "backdrop:bg-ink/40 m-auto w-full rounded-3xl bg-transparent p-4 backdrop:backdrop-blur-xs",
        sizeClasses[size],
      )}
    >
      <div className="border-border max-h-dvh overflow-y-auto rounded-3xl border bg-white p-6 shadow-xl">
        <div className="flex items-start justify-between gap-4">
          <div>
            <h2
              id={titleId}
              className="font-heading text-ink text-lg font-extrabold tracking-tight"
            >
              {title}
            </h2>
            {description && (
              <p className="text-ink/60 mt-1 text-sm">{description}</p>
            )}
          </div>

          <button
            type="button"
            onClick={handleClose}
            disabled={preventClose}
            aria-label="Close dialog"
            className="text-ink/50 hover:bg-canvas hover:text-ink flex h-9 w-9 shrink-0 cursor-pointer items-center justify-center rounded-full transition-colors disabled:opacity-50"
          >
            <X size={18} aria-hidden="true" />
          </button>
        </div>

        <div className="mt-6">{children}</div>
      </div>
    </dialog>
  );
}
