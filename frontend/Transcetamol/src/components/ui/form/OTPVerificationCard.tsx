import { useRef, useState } from "react";
import { checkOTP } from "../../../utils/phoneUtils";
import { toast } from "react-toastify";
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
  const inputRefs = useRef<HTMLInputElement[]>([]);

  const handleChange = (
    index: number,
    e: React.ChangeEvent<HTMLInputElement>,
  ) => {
    const value = e.target.value;

    if (!value.match(/^[0-9]$/)) return;

    const newOtp = [...otp];
    newOtp[index] = value.substring(value.length - 1);

    setOtp(newOtp);

    const otpComplete = newOtp.join("");
    if (otpComplete.length === length) {
      handleSubmit(otpComplete);
      return;
    }
    if (value && index < length - 1) {
      inputRefs.current[index + 1]?.focus();
    }
  };

  const handleKeyDown = (
    index: number,
    e: React.KeyboardEvent<HTMLInputElement>,
  ) => {
    if (e.key === "Backspace" && index > 0 && otp[index]) {
      inputRefs.current[index - 1]?.focus();
    }
    setOtp((prevOtp) => {
      const newOtp = [...prevOtp];
      newOtp[index] = "";
      return newOtp;
    });
  };
  const handleSubmit = async (otp: string) => {
    const response = await checkOTP({ code: otp, phoneNumber });
    console.log("OTP VERification card:", response);
    if (!response) {
      toast.error("Invalid OTP");
      return false;
    }
    toast.success("OTP verified successfully");
    onVerified?.();
    return true;
  };

  return (
    <div className="flex items-center justify-center gap-4">
      {otp.map((digit, index) => (
        <div key={index} className="w-12">
          <Input
            type="text"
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
        disabled={otp.join("").length !== length}
      >
        Verify
      </Button>
    </div>
  );
}
