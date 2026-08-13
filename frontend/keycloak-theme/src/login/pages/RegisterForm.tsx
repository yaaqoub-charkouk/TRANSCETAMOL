import Button from "../../components/ui/Button";
import Input from "../../components/ui/Input";
import type { UserRole } from "../AuthRoleContext";
import type { KcContext } from "../KcContext";
import { Calendar, Stethoscope, User, type LucideIcon } from "lucide-react";

interface RegisterFormProps {
  activeRole: UserRole;
  onRoleChange: (role: UserRole) => void;
  kcContext: Extract<KcContext, { pageId: "register.ftl" }>;
}

export default function RegisterForm({
  activeRole,
  onRoleChange,
  kcContext,
}: RegisterFormProps) {
  const roles: { id: UserRole; label: string; icon: LucideIcon }[] = [
    { id: "patient", label: "Patient", icon: User },
    { id: "doctor", label: "Doctor", icon: Stethoscope },
    { id: "secretary", label: "Secretary", icon: Calendar },
  ];
  return (
    <>
      <div className="mb-8 flex flex-col items-center text-center">
        <h2 className="font-heading text-ink mb-2 text-2xl font-bold">
          Create your account
        </h2>
        <p className="text-ink/60 text-sm">Choose your role to get started</p>
      </div>
      <form
        className="flex flex-col gap-5"
        method="POST"
        action={kcContext.url.registrationAction}
      >
        <div className="grid grid-cols-3 gap-2">
          {roles.map(({ id, label, icon: Icon }) => (
            <button
              key={id}
              type="button"
              onClick={() => onRoleChange(id)}
              className={`flex flex-col items-center justify-center gap-1.5 rounded-xl border p-3 transition-colors ${activeRole === id ? "border-primary bg-primary/10 text-primary" : "border-border hover:border-primary/50 text-ink/60"}`}
            >
              <Icon className="h-5 w-5" strokeWidth={2} />
              <span className="text-sm font-bold tracking-wider">{label}</span>
            </button>
          ))}
        </div>
        <div className="grid grid-cols-2 gap-4">
          <Input label="First name" name="firstName" type="text" />
          <Input label="Last name" name="lastName" type="text" />
        </div>
        <Input label="Email address" name="email" type="email" />
        <Input label="Password" name="password" type="password" />
        <Input
          label="Confirm password"
          name="password-confirm"
          type="password"
        />
        <div className="text-ink/60 mt-2 text-sm">
          <input type="checkbox" name="terms" className="accent-primary mr-1" />
          I agree to Transcetamol&apos;s{" "}
          <a href="/terms-of-service" className="text-primary underline">
            Terms and Services
          </a>{" "}
          and{" "}
          <a href="/privacy-policy" className="text-primary underline">
            Privacy Policy
          </a>
        </div>
        <Button type="submit" variant="primary" className="mt-2 w-full py-3.5">
          Get started
        </Button>
        <p className="text-ink/60 mt-4 text-center text-sm">
          Already have an account?{" "}
          <a
            href={kcContext.url.loginUrl}
            className="text-primary text-sm font-bold underline"
          >
            Log in
          </a>
        </p>
      </form>
    </>
  );
}
