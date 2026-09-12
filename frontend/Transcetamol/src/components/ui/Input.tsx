import { type InputHTMLAttributes, forwardRef, useId, useState } from "react";
import { Eye, EyeOff } from "lucide-react";
import { countries } from "countries-list";
import { getFlagEmoji } from "../../utils/getFlagEmoji";

const dialOptions = Object.entries(countries)
  .map(([code, c]) => ({
    code,
    dialCode: `+${c.phone}`,
    flag: getFlagEmoji(code),
    name: c.name,
  }))
  .sort((a, b) => a.name.localeCompare(b.name));

const fmtPhone = (d: string) => {
  const s = d.replace(/\D/g, "").slice(0, 15);
  if (s.length <= 3) return s;
  if (s.length <= 6) return `${s.slice(0, 3)} ${s.slice(3)}`;
  if (s.length <= 9) return `${s.slice(0, 3)} ${s.slice(3, 6)} ${s.slice(6)}`;
  if (s.length <= 12) return `${s.slice(0, 3)} ${s.slice(3, 6)} ${s.slice(6, 9)} ${s.slice(9)}`;
  return `${s.slice(0, 3)} ${s.slice(3, 6)} ${s.slice(6, 9)} ${s.slice(9, 12)} ${s.slice(12)}`;
};

export interface InputProps extends InputHTMLAttributes<HTMLInputElement> {
  label?: string;
  error?: string;
}

const baseBorder = (err?: string) =>
  err
    ? "border-red-500 focus:border-red-500"
    : "border-border hover:border-primary focus:border-primary";

const labelCls = (err?: string) =>
  `bg-canvas pointer-events-none absolute top-1/2 left-3 -translate-y-1/2 px-1 text-sm transition-all
   peer-not-placeholder-shown:-top-2.5 peer-not-placeholder-shown:translate-y-0 peer-not-placeholder-shown:bg-white peer-not-placeholder-shown:text-xs
   peer-focus:-top-2.5 peer-focus:translate-y-0 peer-focus:bg-white peer-focus:text-xs peer-focus:font-medium
   ${err ? "text-red-500 peer-focus:text-red-500" : "text-ink/60 peer-focus:text-primary"}`;

const ErrorMsg = ({ id, msg }: { id: string; msg: string }) => (
  <span id={id} className="mt-1.5 block text-xs font-medium text-red-500">
    {msg}
  </span>
);

const Input = forwardRef<HTMLInputElement, InputProps>(
  ({ label, error, className = "", type, ...props }, ref) => {
    const [showPassword, setShowPassword] = useState(false);
    const [dialCode, setDialCode] = useState("+212");
    const [localNumber, setLocalNumber] = useState("");

    const fallbackId = useId();
    const id = props.id || fallbackId;
    const isPassword = type === "password";
    const isTel = type === "tel";
    const isDate = type === "date";

    const emitTelChange = (code: string, num: string) =>
      props.onChange?.({
        target: {
          value: code + num.replace(/\s/g, ""),
          name: props.name ?? "",
        },
        type: "change",
      } as React.ChangeEvent<HTMLInputElement>);

    if (isTel) {
      return (
        <div className="relative w-full">
          {label && (
            <label
              htmlFor={id}
              className={`pointer-events-none absolute -top-2.5 left-3 bg-white px-1 text-xs font-medium transition-colors ${error ? "text-red-500" : "text-ink/60"}`}
            >
              {label}
            </label>
          )}
          <div
            className={`bg-canvas flex w-full overflow-hidden rounded-xl border transition-colors ${
              error
                ? "border-red-500"
                : "border-border hover:border-primary focus-within:border-primary"
            }`}
          >
            <select
              value={dialCode}
              onChange={(e) => {
                setDialCode(e.target.value);
                emitTelChange(e.target.value, localNumber);
              }}
              className="bg-canvas text-ink border-border w-24 shrink-0 cursor-pointer border-r px-2 py-3 text-sm outline-none"
            >
              {dialOptions.map((o) => (
                <option key={o.code} value={o.dialCode}>
                  {o.flag} {o.dialCode}
                </option>
              ))}
            </select>
            <input
              ref={ref}
              id={id}
              placeholder=""
              inputMode="numeric"
              pattern="[0-9\s]*"
              aria-invalid={!!error}
              aria-describedby={error ? `${id}-error` : undefined}
              value={localNumber}
              name={props.name}
              onBlur={props.onBlur}
              onChange={(e) => {
                const fmt = fmtPhone(e.target.value);
                setLocalNumber(fmt);
                emitTelChange(dialCode, fmt);
              }}
              className={`bg-canvas text-ink flex-1 px-4 py-3 text-sm outline-none ${className}`}
            />
          </div>
          {error && <ErrorMsg id={`${id}-error`} msg={error} />}
        </div>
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
            className={`peer bg-canvas text-ink w-full rounded-xl border px-4 py-3 text-sm transition-colors outline-none ${isPassword ? "pr-10" : ""} ${baseBorder(error)} ${className}`}
            {...props}
          />
          <label htmlFor={id} className={labelCls(error)}>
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
