import { useEffect, useRef, useState } from "react";
import { secureFetch } from "../../../services/api";
import Button from "../Button";
import { toast } from "react-toastify";

interface ResendOTPProps {
  phoneNumber: string;
  cooldownSeconds?: number;
  onVerifyStart: () => Promise<boolean>;
  onCodeSent: () => void;
  onAlreadyVerified: (phoneNumber: string) => void;
}

export default function ResendOTP({
  phoneNumber,
  cooldownSeconds = 60,
  onVerifyStart,
  onCodeSent,
  onAlreadyVerified,
}: ResendOTPProps) {
  const [isResending, setIsResending] = useState(false);
  const [cooldown, setCooldown] = useState(0);

  const sendingRef = useRef(false);

  useEffect(() => {
    if (cooldown <= 0) return;
    const timer = setInterval(() => setCooldown((prev) => prev - 1), 1000);
    return () => clearInterval(timer);
  }, [cooldown]);

  const handleResend = async () => {
    if (sendingRef.current || !phoneNumber || cooldown > 0) return;

    sendingRef.current = true;
    setIsResending(true);
    try {
      const valid = await onVerifyStart();
      if (!valid) return;

      const response = await secureFetch(
        "/user/users/me/phone-verification/send",
        {
          method: "POST",
          body: JSON.stringify({ phoneNumber: phoneNumber }),
        },
      );

      if (response.status == "ALREADY_VERIFIED") {
        onAlreadyVerified(phoneNumber);
        toast.info("Your phone number is already verified");
        return;
      }
      setCooldown(cooldownSeconds);
      onCodeSent();
      toast.success(response.message || "Code sent successfully");
    } catch {
      toast.error("Failed to send code! Please try again later");
    } finally {
      sendingRef.current = false;
      setIsResending(false);
    }
  };

  return (
    <Button
      type="button"
      variant="primary"
      disabled={isResending || cooldown > 0}
      size="sm"
      onClick={() => handleResend()}
    >
      {isResending
        ? "Sending..."
        : cooldown > 0
          ? `Resend in ${cooldown}s`
          : "Send code"}
    </Button>
  );
}
