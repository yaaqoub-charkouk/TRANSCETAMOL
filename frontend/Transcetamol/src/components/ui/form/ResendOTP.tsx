import { useEffect, useState } from "react";
import { secureFetch } from "../../../services/api";
import Button from "../Button";
import { toast } from "react-toastify";

interface ResendOTPProps {
  phoneNumber: string;
  cooldownSeconds?: number;
  onVerifyStart: () => Promise<boolean>;
}

export default function ResendOTP({
  phoneNumber,
  cooldownSeconds = 60,
  onVerifyStart,
}: ResendOTPProps) {
  const [isResending, setIsResending] = useState(false);
  const [cooldown, setCooldown] = useState(0);

  useEffect(() => {
    if (cooldown <= 0) return;
    const timer = setInterval(() => setCooldown((prev) => prev - 1), 1000);
    return () => clearInterval(timer);
  }, [cooldown]);

  const handleResend = async () => {
    if (!phoneNumber || cooldown > 0) return;
    setIsResending(true);
    try {
      const response = await secureFetch(
        "/user/users/me/phone-verification/send",
        {
          method: "POST",
          body: JSON.stringify({ phoneNumber: phoneNumber }),
        },
      );

      if (response.status == "ALREADY_VERIFIED") {
        toast.info("Your phone number is already verified");
        setCooldown(cooldownSeconds * 0);
        return;
      }
      toast.success(response.message || "Code sent successfully");
      // setCooldown(cooldownSeconds);
    } catch {
      toast.error("Failed to send code! Please try again later");
      // setCooldown(cooldownSeconds);
    } finally {
      setIsResending(false);
    }
  };

  return (
    <Button
      type="button"
      variant="primary"
      disabled={isResending || cooldown > 0}
      size="sm"
      onClick={async () => {
        const shouldProceed = await onVerifyStart();
        if (!shouldProceed) return;
        await handleResend();
      }}
    >
      {isResending
        ? "Sending..."
        : cooldown > 0
          ? `Resend in ${cooldown}s`
          : "Send code"}
    </Button>
  );
}
