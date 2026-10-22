import { useRef, useState } from "react";
import { checkOTP } from "../../../utils/phoneUtils";
import Input from "../Input";
import Button from "../Button";

export default function OTPVerificationCard({
  isProfileSettingForm = false,
  onVerified,
  phoneNumber,
}: {
  isProfileSettingForm?: boolean;
  onVerified?: () => void;
  phoneNumber: string;
}) {
  const length = 6;
  const [otp, setOtp] = useState<string[]>(Array(length).fill(""));
  const [isChecking, setIsChecking] = useState<boolean>(false);

  const checkingRef = useRef(false);
  const inputRefs = useRef<HTMLInputElement[]>([]);

  const handleChange = (
    index: number,
    e: React.ChangeEvent<HTMLInputElement>,
  ) => {
    if (checkingRef.current) return;

    const value = e.target.value;

    if (!/^[0-9]?$/.test(value)) return;

    const newOtp = [...otp];
    newOtp[index] = value;
    setOtp(newOtp);

    if (value && index < length - 1) {
      inputRefs.current[index + 1]?.focus();
    }
    if (newOtp.every((digit) => digit !== "")) {
      handleSubmit(newOtp.join(""));
    }
  };

  const handleKeyDown = (
    index: number,
    e: React.KeyboardEvent<HTMLInputElement>,
  ) => {
    if (checkingRef.current || e.key !== "Backspace") return;

    e.preventDefault();
    if (otp[index]) {
      setOtp((prev) =>
        prev.map((digit, position) => (position === index ? "" : digit)),
      );
    } else if (index > 0) {
      inputRefs.current[index - 1]?.focus();
    }
  };

  const handleSubmit = async (otp: string) => {
    if (checkingRef.current || !/^\d{6}$/.test(otp)) return;

    checkingRef.current = true;
    setIsChecking(true);
    try {
      const verified = await checkOTP({ code: otp, phoneNumber });

      if (verified) {
        onVerified?.();
      }
    } finally {
      checkingRef.current = false;
      setIsChecking(false);
    }
  };

  return (
    <div className="flex items-center justify-center gap-4">
      {otp.map((digit, index) => (
        <div key={index} className="w-12">
          <Input
            type="text"
            inputMode="numeric"
            disabled={isChecking}
            aria-label={`Verification code digit ${index + 1}`}
            pattern="[0-9]*"
            maxLength={1}
            value={digit}
            ref={(el) => {
              inputRefs.current[index] = el!;
            }}
            onChange={(e) => handleChange(index, e)}
            onKeyDown={(e) => handleKeyDown(index, e)}
            isProfileSettingForm={isProfileSettingForm}
            className="h-14 text-center text-xl"
          />
        </div>
      ))}
      <Button
        variant="primary"
        type="button"
        onClick={() => handleSubmit(otp.join(""))}
        disabled={isChecking || otp.some((digit) => digit === "")}
      >
        {isChecking ? "Verifying..." : "Verify"}
      </Button>
    </div>
  );
}
