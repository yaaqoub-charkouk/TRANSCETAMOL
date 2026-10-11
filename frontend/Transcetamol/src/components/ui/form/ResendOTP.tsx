import { useEffect, useState } from "react";
import { secureFetch } from "../../../services/api";
import Button, { type ButtonProps } from "../Button";
import { toast } from "react-toastify";

interface ResendOTPProps {
  props?: ButtonProps;
  phoneNumber: string;
  cooldownSeconds?: number;
}

export default function ResendOTP({
  phoneNumber,
  cooldownSeconds = 60,
  props,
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
      await secureFetch("/user/users/me/phone-verification/send", {
        method: "POST",
        body: JSON.stringify({ phoneNumber: phoneNumber }),
      });
      toast.success("Code sent successfully");
      setCooldown(cooldownSeconds);
    } catch {
      toast.error("Failed to send code, try again later!");
    } finally {
      setIsResending(false);
    }
  };

  return (
    <Button
      type="button"
      variant="primary"
      onClick={handleResend}
      disabled={isResending || cooldown > 0}
      size="sm"
      {...props}
    >
      {isResending
        ? "Sending..."
        : cooldown > 0
          ? `Resend in ${cooldown}s`
          : "Send code"}
    </Button>
  );
}
