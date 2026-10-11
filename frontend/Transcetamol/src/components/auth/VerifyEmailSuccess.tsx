import { Mail } from "lucide-react";
import Button from "../ui/Button";
import ResendEmail from "../ui/form/ResendEmail";

interface VerifyEmailSuccessProps {
  email: string;
  userId: string;
  onLogin: () => void;
}

export default function VerifyEmailSuccess({
  email,
  userId,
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

      <p className="text-ink/70 mb-6 text-sm leading-relaxed">
        An email with instructions to verify your email address has been sent to{" "}
        {email}.
      </p>

      <ResendEmail userId={userId} />

      <Button
        variant="primary"
        type="button"
        className="mt-6 w-full py-3.5"
        onClick={onLogin}
      >
        Go to Login
      </Button>
    </div>
  );
}
