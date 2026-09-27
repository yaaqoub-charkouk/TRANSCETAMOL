import { useEffect, useState } from "react";

interface ResendEmailProps {
  userId: string;
  prompt?: string;
  cooldownSeconds?: number;
}

export default function ResendEmail({
  userId,
  prompt = "Haven't received a verification code in your email?",
  cooldownSeconds = 60,
}: ResendEmailProps) {
  const [isResending, setIsResending] = useState(false);
  const [message, setMessage] = useState<string | null>(null);
  const [cooldown, setCooldown] = useState(0);

  useEffect(() => {
    if (cooldown <= 0) return;
    const timer = setInterval(() => setCooldown((prev) => prev - 1), 1000);
    return () => clearInterval(timer);
  }, [cooldown]);

  const handleResend = async () => {
    if (!userId || cooldown > 0) return;
    setIsResending(true);
    setMessage(null);
    try {
      await fetch(
        `${import.meta.env.VITE_API_GATEWAY_URL}/api/registration/send-email-verification/${userId}`,
      );
      setMessage("Verification email has been resent!");
      setCooldown(cooldownSeconds);
    } catch {
      setMessage(
        "Failed to resend verification email. Please try again later.",
      );
    } finally {
      setIsResending(false);
    }
  };

  return (
    <div>
      {message && (
        <p
          className={`mb-2 text-sm font-medium ${
            message.includes("Failed") ? "text-red-500" : "text-primary"
          }`}
        >
          {message}
        </p>
      )}
      <p className="text-ink/60 text-sm leading-relaxed">
        {prompt}{" "}
        <button
          type="button"
          onClick={handleResend}
          disabled={isResending || cooldown > 0}
          className="text-primary font-bold hover:underline disabled:opacity-50"
        >
          {isResending
            ? "Resending..."
            : cooldown > 0
              ? `Resend in ${cooldown}s`
              : "Click here"}
        </button>{" "}
        to re-send the email.
      </p>
    </div>
  );
}
