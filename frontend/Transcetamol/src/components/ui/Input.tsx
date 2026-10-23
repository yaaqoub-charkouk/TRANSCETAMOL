import { type InputHTMLAttributes, forwardRef, useId, useState } from "react";
import { Eye, EyeOff } from "lucide-react";
import { PhoneInput } from "./form/PhoneInput";

export interface InputProps extends InputHTMLAttributes<HTMLInputElement> {
  label?: string;
  error?: string;
  isProfileSettingForm?: boolean;
}

const baseBorder = (err?: string) =>
  err
    ? "border-red-500 focus:border-red-500"
    : "border-border hover:border-primary focus:border-primary";

const labelCls = (err?: string, isProfileSettingForm?: boolean) =>
  `pointer-events-none absolute top-1/2 left-3 -translate-y-1/2 px-1 text-sm transition-all
   peer-not-placeholder-shown:-top-2.5 peer-not-placeholder-shown:translate-y-0 peer-not-placeholder-shown:bg-white peer-not-placeholder-shown:text-xs
   peer-focus:-top-2.5 peer-focus:translate-y-0 peer-focus:bg-white peer-focus:text-xs peer-focus:font-medium
   ${err ? "text-red-500 peer-focus:text-red-500" : "text-ink/60 peer-focus:text-primary"} ${isProfileSettingForm ? "bg-white" : "bg-canvas"}`;

const ErrorMsg = ({ id, msg }: { id: string; msg: string }) => (
  <span id={id} className="mt-1.5 block text-xs font-medium text-red-500">
    {msg}
  </span>
);

const Input = forwardRef<HTMLInputElement, InputProps>(
  (
    { label, error, className = "", isProfileSettingForm, type, ...props },
    ref,
  ) => {
    const [showPassword, setShowPassword] = useState(false);
    const fallbackId = useId();
    const id = props.id || fallbackId;
    const isPassword = type === "password";
    const isTel = type === "tel";
    const isDate = type === "date";

    if (isTel) {
      return (
        <PhoneInput
          ref={ref}
          label={label}
          error={error}
          className={`${className} ${isProfileSettingForm ? "bg-white" : "bg-canvas"}`}
          id={id}
          {...props}
        />
      );
    }

    return (
      <div className="w-full">
        <div className="relative w-full">
          <input
            id={id}
            ref={ref}
            placeholder=" "
            aria-invalid={!!error}
            aria-describedby={error ? `${id}-error` : undefined}
            type={isPassword ? (showPassword ? "text" : "password") : type}
            onClick={
              isDate
                ? (e) => (e.currentTarget as HTMLInputElement).showPicker?.()
                : props.onClick
            }
            className={`peer text-ink w-full rounded-xl border px-4 py-3 text-sm transition-colors outline-none ${isPassword ? "pe-10" : ""} ${baseBorder(error)} ${isProfileSettingForm ? "bg-white" : "bg-canvas"} ${className}`}
            {...props}
          />
          <label htmlFor={id} className={labelCls(error, isProfileSettingForm)}>
            {label}
          </label>
          {isPassword && (
            <button
              type="button"
              onClick={() => setShowPassword(!showPassword)}
              className="text-ink/40 hover:text-ink/70 absolute top-1/2 right-3 -translate-y-1/2 transition-colors focus:outline-none"
              aria-label={showPassword ? "Hide password" : "Show password"}
            >
              {showPassword ? (
                <EyeOff className="h-4 w-4" strokeWidth={2} />
              ) : (
                <Eye className="h-4 w-4" strokeWidth={2} />
              )}
            </button>
          )}
        </div>
        {error && <ErrorMsg id={`${id}-error`} msg={error} />}
      </div>
    );
  },
);

Input.displayName = "Input";
export default Input;
