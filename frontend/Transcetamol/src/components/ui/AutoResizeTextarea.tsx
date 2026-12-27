import clsx from "clsx";
import {
  type TextareaHTMLAttributes,
  useId,
  useLayoutEffect,
  useRef,
} from "react";

export interface AutoResizeTextareaProps extends TextareaHTMLAttributes<HTMLTextAreaElement> {
  label?: string;
  error?: string;
  minRows?: number;
}

export default function AutoResizeTextarea({
  label,
  minRows = 3,
  error,
  className,
  id: idProp,
  ...props
}: AutoResizeTextareaProps) {
  const textareaRef = useRef<HTMLTextAreaElement | null>(null);
  const fallbackId = useId();
  const id = idProp || fallbackId;

  useLayoutEffect(() => {
    const el = textareaRef.current;
    if (!el) return;
    el.style.height = "auto";
    el.style.height = `${el.scrollHeight}px`;
  }, [props.value]);

  return (
    <div className="w-full">
      {label && (
        <label
          htmlFor={id}
          className={clsx(
            "mb-1.5 block text-xs font-semibold",
            error ? "text-red-500" : "text-ink/70",
          )}
        >
          {label}
        </label>
      )}
      <textarea
        id={id}
        ref={textareaRef}
        rows={minRows}
        aria-invalid={!!error}
        aria-describedby={error ? `${id}-error` : undefined}
        className={clsx(
          "bg-canvas text-ink w-full resize-none overflow-hidden rounded-xl border px-4 py-3 text-sm transition-colors outline-none disabled:opacity-60",
          error
            ? "border-red-500 focus:border-red-500"
            : "border-border hover:border-primary focus:border-primary",
          className,
        )}
        {...props}
      />
      {error && (
        <span
          id={`${id}-error`}
          className="mt-1.5 block text-xs font-medium text-red-500"
        >
          {error}
        </span>
      )}
    </div>
  );
}
