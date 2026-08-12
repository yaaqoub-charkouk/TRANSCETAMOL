import { InputHTMLAttributes, forwardRef, useId } from "react";

export interface InputProps extends InputHTMLAttributes<HTMLInputElement> {
  label?: string;
  error?: string;
}

const Input = forwardRef<HTMLInputElement, InputProps>(
  ({ label, error, className = "", ...props }, ref) => {
    const fallbackId = useId();
    const id = props.id || fallbackId;

    return (
      <div className="relative w-full">
        <input
          id={id}
          ref={ref}
          placeholder=" "
          className={`peer bg-canvas text-ink w-full rounded-xl border px-4 py-3 text-sm transition-colors outline-none ${
            error
              ? "border-red-500 focus:border-red-500"
              : "border-border hover:border-primary focus:border-primary"
          } ${className}`}
          {...props}
        />
        <label
          htmlFor={id}
          className={`bg-canvas pointer-events-none absolute top-1/2 left-3 -translate-y-1/2 px-1 text-sm transition-all peer-not-placeholder-shown:-top-2.5 peer-not-placeholder-shown:translate-y-0 peer-not-placeholder-shown:bg-white peer-not-placeholder-shown:text-xs peer-focus:-top-2.5 peer-focus:translate-y-0 peer-focus:bg-white peer-focus:text-xs peer-focus:font-medium ${
            error
              ? "text-red-500 peer-focus:text-red-500"
              : "text-ink/60 peer-focus:text-primary"
          }`}
        >
          {label}
        </label>
        {error && (
          <span className="mt-1.5 block text-xs font-medium text-red-500">
            {error}
          </span>
        )}
      </div>
    );
  },
);

Input.displayName = "Input";

export default Input;
