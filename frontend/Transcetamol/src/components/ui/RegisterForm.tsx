import Button from "./Button";
import Input from "./Input";
import { useAuthRole, type UserRole } from "../../context/AuthRoleContext";
import {
  Calendar,
  Loader2Icon,
  Stethoscope,
  User,
  type LucideIcon,
} from "lucide-react";
import z from "zod";
import { useForm } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { useState } from "react";
import { useAuth } from "../../context/AuthContext";

const RegistrationSchema = z
  .object({
    firstName: z.string().min(3, "First Name is required"),
    lastName: z.string().min(3, "Last Name is required"),
    email: z.string().email("Invalid email address"),
    password: z.string().min(8, "Password must be at least 8 characters long"),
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
// TODO: Add password regex for strength
export default function RegisterForm() {
  const { activeRole, setActiveRole } = useAuthRole();
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [serverError, setServerError] = useState<string | null>(null);
  const { login } = useAuth();

  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<RegistrationInput>({
    resolver: zodResolver(RegistrationSchema),
  });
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
            username: data.email, // dummy value for now
            email: data.email,
            password: data.password,
            firstName: data.firstName,
            lastName: data.lastName,
            phone: "0000000000", // dummy value for now
            role: activeRole.toUpperCase(),
            termsAccepted: data.terms,
          }),
        },
      );
      if (!response.ok) {
        throw new Error("Registration failed, Please try again later.");
      }
      login({ loginHint: data.email });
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
          />
          <Input
            label="Last name"
            type="text"
            {...register("lastName")}
            error={errors.lastName?.message}
          />
        </div>
        <Input
          label="Email address"
          type="email"
          {...register("email")}
          error={errors.email?.message}
        />
        <Input
          label="Password"
          type="password"
          {...register("password")}
          error={errors.password?.message}
        />
        <Input
          label="Confirm password"
          type="password"
          {...register("password-confirm")}
          error={errors["password-confirm"]?.message}
        />
        <div className="text-ink/60 mt-2 text-sm">
          <input
            type="checkbox"
            className="accent-primary mr-1"
            {...register("terms")}
          />
          <span>
            I agree to Transcetamol&apos;s{" "}
            <a href="/terms-of-service" className="text-primary underline">
              Terms and Services
            </a>{" "}
            and{" "}
            <a href="/privacy-policy" className="text-primary underline">
              Privacy Policy
            </a>
          </span>
        </div>
        {errors.terms?.message && (
          <span className="mt-1.5 block text-xs font-medium text-red-500">
            {errors.terms?.message}
          </span>
        )}
        <Button
          type="submit"
          variant="primary"
          className="mt-2 w-full py-3.5"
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
