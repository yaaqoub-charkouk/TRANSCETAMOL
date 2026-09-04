import {
  type SelectHTMLAttributes,
  forwardRef,
  useId,
} from "react";

export interface SelectProps extends SelectHTMLAttributes<HTMLSelectElement> {
  label?: string;
  error?: string;
  children: React.ReactNode;
}

const Select = forwardRef<HTMLSelectElement, SelectProps>(
  ({ label, error, className = "", children, ...props }, ref) => {
    const fallbackId = useId();
    const id = props.id || fallbackId;

    return (
      <div className="w-full">
        <div className="relative w-full">
          {label && (
            <label
              htmlFor={id}
              className={`pointer-events-none absolute -top-2.5 left-3 bg-white px-1 text-xs font-medium transition-colors ${
                error ? "text-red-500" : "text-ink/60"
              }`}
            >
              {label}
            </label>
          )}
          <select
            id={id}
            ref={ref}
            aria-invalid={!!error}
            aria-describedby={error ? `${id}-error` : undefined}
            className={`bg-canvas text-ink w-full appearance-none rounded-xl border px-4 py-3 text-sm transition-colors outline-none ${
              error
                ? "border-red-500 focus:border-red-500"
                : "border-border hover:border-primary focus:border-primary"
            } ${className}`}
            {...props}
          >
            {children}
          </select>
        </div>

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
  },
);

Select.displayName = "Select";

export default Select;
