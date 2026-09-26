import VerifyEmailSuccess from "./VerifyEmailSuccess";
import { useAuthRole, type UserRole } from "../../context/AuthRoleContext";
import {
  Calendar,
  CircleCheck,
  CircleX,
  Loader2Icon,
  Stethoscope,
  User,
  type LucideIcon,
} from "lucide-react";
import z from "zod";
import { useForm, useWatch } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { useEffect, useState } from "react";
import { useAuth } from "../../context/AuthContext";
import Input from "../ui/Input";
import Button from "../ui/Button";

const RegistrationSchema = z
  .object({
    firstName: z.string().min(3, "First Name is required"),
    lastName: z.string().min(3, "Last Name is required"),
    email: z.string().email("Invalid email address"),
    password: z
      .string()
      .min(8, "Password must be at least 8 characters long")
      .regex(/[A-Z]/, "Password must contain at least one uppercase letter")
      .regex(/[a-z]/, "Password must contain at least one lowercase letter")
      .regex(/\d/, "Password must contain at least one number")
      .regex(
        /[^A-Za-z0-9]/,
        "Password must contain at least one special character",
      ),
    "password-confirm": z.string(),
    terms: z.literal(true, {
      error: () => ({ message: "You must agree to the terms and policy" }),
    }),
  })
  .refine((data) => data.password === data["password-confirm"], {
    message: "Passwords do not match",
    path: ["password-confirm"],
  });

type RegistrationInput = z.infer<typeof RegistrationSchema>;

const PASSWORD_RULES = [
  { label: "At least 8 characters", test: (v: string) => v.length >= 8 },
  { label: "One uppercase letter", test: (v: string) => /[A-Z]/.test(v) },
  { label: "One lowercase letter", test: (v: string) => /[a-z]/.test(v) },
  { label: "One number", test: (v: string) => /\d/.test(v) },
  {
    label: "One special character",
    test: (v: string) => /[^A-Za-z0-9]/.test(v),
  },
] as const;

export default function RegisterForm() {
  const { activeRole, setActiveRole } = useAuthRole();
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [isSuccess, setIsSuccess] = useState(false);
  const [serverError, setServerError] = useState<string | null>(null);

  const [userId, setUserId] = useState<string | null>(null);
  const [isResending, setIsResending] = useState(false);
  const [resendMessage, setResendMessage] = useState<string | null>(null);
  const [cooldown, setCooldown] = useState(0);

  const { login } = useAuth();

  const {
    register,
    handleSubmit,
    getValues,
    control,
    formState: { errors },
  } = useForm<RegistrationInput>({
    resolver: zodResolver(RegistrationSchema),
  });
  const passwordValue = useWatch({
    control,
    name: "password",
    defaultValue: "",
  });

  useEffect(() => {
    if (cooldown <= 0) return;
    const timer = setInterval(() => setCooldown((prev) => prev - 1), 1000);
    return () => clearInterval(timer);
  }, [cooldown]);

  const onSubmit = async (data: RegistrationInput) => {
    setIsSubmitting(true);
    setServerError(null);
    try {
      const response = await fetch(
        import.meta.env.VITE_API_GATEWAY_URL + "/api/registration/register",
        {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify({
            //Todo: remove username and make a phone field
            username: data.email,
            email: data.email,
            password: data.password,
            firstName: data.firstName,
            lastName: data.lastName,
            role: activeRole.toUpperCase(),
            termsAccepted: data.terms,
          }),
        },
      );
      if (!response.ok) {
        throw new Error(
          JSON.parse((await response.json()).message).errorMessage,
        );
      }
      const resData = await response.json();
      if (!resData.userId) {
        throw new Error(`Registration failed: ${resData.message}`);
      }
      setUserId(resData.userId);

      await fetch(
        `${import.meta.env.VITE_API_GATEWAY_URL}/api/registration/send-email-verification/${resData.userId}`,
      );
      // const kcUrl = import.meta.env.VITE_KEYCLOAK_URL;
      // const realm = import.meta.env.VITE_KEYCLOAK_REALM;
      // const clientId = import.meta.env.VITE_KEYCLOAK_CLIENT_ID;
      // window.location.href = `${kcUrl}/realms/${realm}/login-actions/required-action?execution=VERIFY_EMAIL&client_id=${clientId}`;
      // try {
      //   login({ loginHint: data.email, action: "VERIFY_EMAIL" });
      // } catch (error) {
      //   console.log("Failed to login after registration", error);
      // }
      setIsSuccess(true);
    } catch (error: unknown) {
      if (error instanceof Error) {
        setServerError(error.message);
      } else {
        setServerError("An unknown error occurred during registration");
      }
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleResend = async () => {
    if (!userId || cooldown > 0) return;
    setIsResending(true);
    setResendMessage(null);
    try {
      await fetch(
        `${import.meta.env.VITE_API_GATEWAY_URL}/api/registration/send-email-verification/${userId}`,
      );
      setResendMessage("Verification email has been resent!");
      setCooldown(60);
    } catch {
      setResendMessage(
        "Failed to resend verification email. Please try again later.",
      );
    } finally {
      setIsResending(false);
    }
  };

  const roles: { id: UserRole; label: string; icon: LucideIcon }[] = [
    { id: "patient", label: "Patient", icon: User },
    { id: "doctor", label: "Doctor", icon: Stethoscope },
    { id: "secretary", label: "Secretary", icon: Calendar },
  ];
  if (isSuccess) {
    return (
      <VerifyEmailSuccess
        email={getValues("email")}
        onResend={handleResend}
        isResending={isResending}
        cooldown={cooldown}
        resendMessage={resendMessage}
        onLogin={() => login({ loginHint: getValues("email") })}
      />
    );
  }
  return (
    <>
      <div className="mb-8 flex flex-col items-center text-center">
        <h2 className="font-heading text-ink mb-2 text-2xl font-bold">
          Create your account
        </h2>
        <p className="text-ink/60 text-sm">Choose your role to get started</p>
      </div>
      <form className="flex flex-col gap-5" onSubmit={handleSubmit(onSubmit)}>
        {serverError && (
          <div className="rounded-lg border border-red-200 bg-red-50 p-3 text-sm text-red-600">
            {serverError}
          </div>
        )}
        <div className="grid grid-cols-3 gap-2">
          {roles.map(({ id, label, icon: Icon }) => (
            <button
              key={id}
              type="button"
              onClick={() => setActiveRole(id)}
              className={`flex flex-col items-center justify-center gap-1.5 rounded-xl border p-3 transition-colors ${activeRole === id ? "border-primary bg-primary/10 text-primary" : "border-border hover:border-primary/50 text-ink/60"}`}
            >
              <Icon className="h-5 w-5" strokeWidth={2} />
              <span className="text-sm font-bold tracking-wider">{label}</span>
            </button>
          ))}
        </div>
        <div className="grid grid-cols-2 gap-4">
          <Input
            label="First name"
            type="text"
            {...register("firstName")}
            error={errors.firstName?.message}
            aria-invalid={!!errors.firstName}
            aria-describedby={
              errors.firstName?.message ? `${errors.firstName?.message}` : undefined
            }
          />
          <Input
            label="Last name"
            type="text"
            {...register("lastName")}
            error={errors.lastName?.message}
            aria-invalid={!!errors.lastName}
            aria-describedby={
              errors.lastName?.message ? `${errors.lastName?.message}` : undefined
            }
          />
        </div>
        <Input
          label="Email address"
          type="email"
          {...register("email")}
          error={errors.email?.message}
          aria-invalid={!!errors.email}
          aria-describedby={
            errors.email?.message ? `${errors.email?.message}` : undefined
          }
        />
        <Input
          label="Password"
          type="password"
          {...register("password")}
          error={errors.password?.message}
          aria-invalid={!!errors.password}
          aria-describedby={
            errors.password?.message ? `${errors.password?.message}` : undefined
          }
        />
        <Input
          label="Confirm password"
          type="password"
          {...register("password-confirm")}
          error={errors["password-confirm"]?.message}
          aria-invalid={!!errors["password-confirm"]}
          aria-describedby={
            errors["password-confirm"]?.message ? `${errors["password-confirm"]?.message}` : undefined
          }
        />
        <ul className="flex flex-col gap-1.5 rounded-xl bg-slate-50 px-4 py-3 text-left">
          {PASSWORD_RULES.map((rule) => {
            const passed = rule.test(passwordValue);
            return (
              <li
                key={rule.label}
                className={`flex items-center gap-2 text-xs font-medium transition-colors ${
                  passed ? "text-primary" : "text-slate-400"
                }`}
              >
                {passed ? (
                  <CircleCheck className="stroke-primary h-3.5 w-3.5 shrink-0" />
                ) : (
                  <CircleX className="h-3.5 w-3.5 shrink-0 stroke-red-500" />
                )}
                {rule.label}
              </li>
            );
          })}
        </ul>
        <div className="text-ink/60 mt-2 text-sm">
          <input
            id="terms"
            type="checkbox"
            className="accent-primary mr-1"
            aria-invalid={Boolean(errors.terms)}
            aria-describedby={errors.terms ? "terms-error" : undefined}
            {...register("terms")}
          />
          <label htmlFor="terms">
            I agree to Transcetamol&apos;s{" "}
            <a
              href="/terms-of-service"
              target="_blank"
              rel="noopener noreferrer"
              className="text-primary underline"
            >
              Terms of Service
              <span className="sr-only"> (opens in a new tab)</span>
            </a>{" "}
            and{" "}
            <a
              href="/privacy-policy"
              target="_blank"
              rel="noopener noreferrer"
              className="text-primary underline"
            >
              Privacy Policy
              <span className="sr-only"> (opens in a new tab)</span>
            </a>
          </label>
        </div>
        {errors.terms?.message && (
          <span
            id="terms-error"
            className="mt-1.5 block text-xs font-medium text-red-500"
          >
            {errors.terms?.message}
          </span>
        )}
        <Button
          type="submit"
          variant="primary"
          className="mt-2 w-full gap-2 py-3.5"
          disabled={isSubmitting}
        >
          {isSubmitting ? (
            <>
              <Loader2Icon className="text-ink/30 h-5 w-5 animate-spin" />
              Creating account...
            </>
          ) : (
            "Get started"
          )}
        </Button>
        <p className="text-ink/60 mt-4 text-center text-sm">
          Already have an account?{" "}
          <button
            type="button"
            onClick={() => {
              login();
            }}
            className="text-primary cursor-pointer text-sm font-bold underline"
          >
            Log in
          </button>
        </p>
      </form>
    </>
  );
}
