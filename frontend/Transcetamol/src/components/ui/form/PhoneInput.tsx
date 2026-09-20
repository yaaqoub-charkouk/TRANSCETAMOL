import {
  type InputHTMLAttributes,
  forwardRef,
  useEffect,
  useId,
  useRef,
  useState,
} from "react";
import { countries } from "countries-list";
import { getFlagEmoji } from "../../../utils/getFlagEmoji";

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
  if (s.length <= 12)
    return `${s.slice(0, 3)} ${s.slice(3, 6)} ${s.slice(6, 9)} ${s.slice(9)}`;
  return `${s.slice(0, 3)} ${s.slice(3, 6)} ${s.slice(6, 9)} ${s.slice(9, 12)} ${s.slice(12)}`;
};

export interface PhoneInputProps extends InputHTMLAttributes<HTMLInputElement> {
  label?: string;
  error?: string;
}

const getInitialTelParts = (
  value: PhoneInputProps["value"] | PhoneInputProps["defaultValue"],
) => {
  const phone = typeof value === "string" ? value : "";
  const matchingDialCode = dialOptions
    .map((option) => option.dialCode)
    .sort((a, b) => b.length - a.length)
    .find((code) => phone.startsWith(code));

  return {
    dialCode: matchingDialCode ?? "+212",
    localNumber: fmtPhone(
      matchingDialCode ? phone.slice(matchingDialCode.length) : phone,
    ),
  };
};

const ErrorMsg = ({ id, msg }: { id: string; msg: string }) => (
  <span id={id} className="mt-1.5 block text-xs font-medium text-red-500">
    {msg}
  </span>
);

export const PhoneInput = forwardRef<HTMLInputElement, PhoneInputProps>(
  ({ label, error, className = "", ...props }, ref) => {
    const telInputRef = useRef<HTMLInputElement>(null);
    const fallbackId = useId();
    const id = props.id || fallbackId;

    const initialTelParts = getInitialTelParts(
      props.value ?? props.defaultValue,
    );
    const [dialCode, setDialCode] = useState(initialTelParts.dialCode);
    const [localNumber, setLocalNumber] = useState(initialTelParts.localNumber);

    useEffect(() => {
      if (localNumber || !telInputRef.current?.value) return;

      const restoredParts = getInitialTelParts(telInputRef.current.value);
      setDialCode(restoredParts.dialCode);
      setLocalNumber(restoredParts.localNumber);
    }, [localNumber]);

    const setTelInputRef = (element: HTMLInputElement | null) => {
      telInputRef.current = element;
      if (typeof ref === "function") {
        ref(element);
      } else if (ref) {
        ref.current = element;
      }
    };

    const emitTelChange = (code: string, num: string) =>
      props.onChange?.({
        target: {
          value: code + num.replace(/\s/g, ""),
          name: props.name ?? "",
        },
        type: "change",
      } as React.ChangeEvent<HTMLInputElement>);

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
            ref={setTelInputRef}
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
  },
);

PhoneInput.displayName = "PhoneInput";
