import { Mail } from "lucide-react";
import Button from "./Button";

interface VerifyEmailSuccessProps {
  email: string;
  onResend: () => void;
  isResending: boolean;
  cooldown: number;
  resendMessage: string | null;
  onLogin: () => void;
}

export default function VerifyEmailSuccess({
  email,
  onResend,
  isResending,
  cooldown,
  resendMessage,
  onLogin,
}: VerifyEmailSuccessProps) {
  return (
    <div className="flex flex-col items-center text-center">
      <div className="bg-primary/10 text-primary mb-6 flex h-16 w-16 items-center justify-center rounded-full">
        <Mail className="h-8 w-8" />
      </div>

      <h2 className="font-heading text-ink mb-2 text-2xl font-bold">
        Verify your email
      </h2>

      {resendMessage && (
        <p className="text-primary mb-4 text-sm font-medium">
          {resendMessage}
        </p>
      )}

      <p className="text-ink/70 mb-6 text-sm leading-relaxed">
        An email with instructions to verify your email address has been sent to{" "}
        {email}.
      </p>

      <p className="text-ink/60 mb-6 text-sm leading-relaxed">
        Haven't received a verification code in your email?{" "}
        <button
          type="button"
          onClick={onResend}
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

      <Button
        variant="primary"
        type="button"
        className="mt-2 w-full py-3.5"
        onClick={onLogin}
      >
        Go to Login
      </Button>
    </div>
  );
}
