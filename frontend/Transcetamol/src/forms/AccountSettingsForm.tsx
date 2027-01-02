import DashboardCard from "../components/cards/DashboardCard";
import z from "zod";
import type { User } from "../types";
import {
  PASSWORD_RULES,
  UpdatePasswordSchema,
} from "../utils/passwordUpdateSchema";
import { useUpdateEmail, useUpdatePassword } from "../hooks/useUser";
import { useForm, useWatch } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import Button from "../components/ui/Button";
import { useState } from "react";
import { CircleCheck, CircleX, Edit3, ShieldCheck } from "lucide-react";
import Input from "../components/ui/Input";
import ResendEmail from "../components/ui/form/ResendEmail";
import { useAuth } from "../context/AuthContext";
import TwoFactor from "../components/auth/TwoFactor";

const emailChangeSchema = z.object({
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
});

type emailChangeInput = z.infer<typeof emailChangeSchema>;

const AccountPasswordSchema = UpdatePasswordSchema.extend({
  currentPassword: z
    .string()
    .min(8, "Password must be at least 8 characters long")
    .regex(/[A-Z]/, "Password must contain at least one uppercase letter")
    .regex(/[a-z]/, "Password must contain at least one lowercase letter")
    .regex(/\d/, "Password must contain at least one number")
    .regex(
      /[^A-Za-z0-9]/,
      "Password must contain at least one special character",
    ),
});

type AccountPasswordInput = z.infer<typeof AccountPasswordSchema>;

export default function AccountSettingsForm({ profile }: { profile: User }) {
  const [isEditingEmail, setIsEditingEmail] = useState(false);
  const [pendingEmail, setPendingEmail] = useState<string | null>(null);
  const [isEditingPassword, setIsEditingPassword] = useState(false);

  const { user } = useAuth();
  const userId = user?.id;
  const userName = user?.username;

  const {
    register,
    handleSubmit,
    reset: resetEmail,
    formState: { errors, isDirty },
  } = useForm<emailChangeInput>({
    resolver: zodResolver(emailChangeSchema),
    defaultValues: {
      email: profile.email,
      password: "",
    },
  });

  const {
    register: registerPass,
    handleSubmit: handleSubmitPass,
    reset: resetPassword,
    control: controlPass,
    formState: { errors: errorsPass, isDirty: isDirtyPass },
  } = useForm<AccountPasswordInput>({
    resolver: zodResolver(AccountPasswordSchema),
    defaultValues: {
      "password-new": "",
      "password-confirm": "",
      currentPassword: "",
    },
  });

  const {
    mutate: updateEmail,
    isPending: isUpdatingEmail,
    error: updateEmailError,
  } = useUpdateEmail();

  const {
    mutate: updatePassword,
    isPending: isUpdatingPassword,
    error: updatePasswordError,
  } = useUpdatePassword();

  const newPassword =
    useWatch({
      control: controlPass,
      name: "password-new",
    }) || "";

  const onSubmitEmail = (data: emailChangeInput) => {
    const payload = {
      email: data.email,
      password: data.password,
      userId: userId!,
      userName: userName!,
    };
    updateEmail(payload, {
      onSuccess: () => {
        setPendingEmail(data.email);
        setIsEditingEmail(false);
        resetEmail({ email: profile.email, password: "" });
      },
    });
  };

  const onSubmitPassword = (data: AccountPasswordInput) => {
    const payload = {
      "password-new": data["password-new"],
      "password-confirm": data["password-confirm"],
      currentPassword: data.currentPassword,
      userId: userId!,
      userName: userName!,
    };
    updatePassword(payload, {
      onSuccess: () => {
        setIsEditingPassword(false);
        resetPassword({
          "password-new": "",
          "password-confirm": "",
          currentPassword: "",
        });
      },
    });
  };

  return (
    <DashboardCard className="border-border border">
      <div className="mb-3 flex items-center gap-3">
        <div className="bg-primary/10 text-primary rounded-xl p-2.5">
          <ShieldCheck size={22} />
        </div>

        <h2 className="font-heading text-ink text-xl font-bold">
          Account &amp; Security
        </h2>
      </div>

      <div className="divide-border divide-y">
        <form
          className="flex w-full flex-wrap items-center justify-between gap-4 py-5"
          onSubmit={handleSubmit(onSubmitEmail)}
        >
          {isEditingEmail ? (
            <div className="w-full md:max-w-xs">
              <Input
                label="Email"
                {...register("email")}

                autoComplete="email"
                aria-invalid={!!errors.email}
                aria-describedby={errors.email?.message}
                error={errors.email?.message || updateEmailError?.message}
                isProfileSettingForm={true}
              />
            </div>
          ) : (
            <div className="min-w-0 space-y-1">
              <p className="text-ink text-sm font-semibold">Email Address</p>
              <p className="text-ink/70 text-sm wrap-anywhere">
                {profile.email}
              </p>
            </div>
          )}
          {pendingEmail !== null ? (
            <div className="mb-6 flex w-full flex-col items-start gap-4">
              <p className="text-sm font-medium text-gray-500">
                Please verify your email address: {pendingEmail}
              </p>
              <ResendEmail userId={profile.id!} />
            </div>
          ) : isEditingEmail ? (
            <>
              <div className="w-full md:max-w-xs">
                <Input
                  label="Password"
                  type="password"
                  {...register("password")}
                  autoComplete="password"
                  aria-invalid={!!errors.password}
                  aria-describedby={errors.password?.message}
                  error={errors.password?.message}
                  isProfileSettingForm={true}
                />
              </div>
              <div className="flex gap-2">
                <Button
                  variant="primary"
                  size="sm"
                  type="submit"
                  disabled={!isDirty || isUpdatingEmail}
                >
                  {isUpdatingEmail ? "Saving..." : "Save"}
                </Button>
                <Button
                  variant="secondary"
                  size="sm"
                  type="button"
                  disabled={isUpdatingEmail}
                  onClick={() => {
                    setIsEditingEmail(false);
                    resetEmail({ email: profile.email, password: "" });
                  }}
                >
                  Cancel
                </Button>
              </div>
            </>
          ) : (
            <Button
              variant="outline"
              size="sm"
              type="button"
              onClick={() => setIsEditingEmail(true)}
            >
              <Edit3 className="me-2 h-4 w-4" />
              Edit email
            </Button>
          )}
        </form>
        <form
          className="flex w-full flex-wrap items-center justify-between gap-4 py-5"
          onSubmit={handleSubmitPass(onSubmitPassword)}
        >
          {isEditingPassword ? (
            <div className="flex w-full flex-col gap-6">
              <div className="flex w-full flex-wrap items-end gap-4">
                <div className="w-full md:max-w-xs">
                  <Input
                    label="Password"
                    type="password"
                    {...registerPass("currentPassword")}
                    autoComplete="currentPassword"
                    aria-invalid={!!errorsPass.currentPassword}
                    aria-describedby={errorsPass.currentPassword?.message}
                    error={
                      errorsPass.currentPassword?.message ||
                      updatePasswordError?.message
                    }
                    isProfileSettingForm={true}
                  />
                </div>
                <div className="w-full md:max-w-xs">
                  <Input
                    label="New Password"
                    type="password"
                    {...registerPass("password-new")}
                    autoComplete="password-new"
                    aria-invalid={!!errorsPass["password-new"]}
                    aria-describedby={errorsPass["password-new"]?.message}
                    error={
                      errorsPass["password-new"]?.message ||
                      updatePasswordError?.message
                    }
                    isProfileSettingForm={true}
                  />
                </div>
                <div className="w-full md:max-w-xs">
                  <Input
                    label="Confirm Password"
                    type="password"
                    {...registerPass("password-confirm")}
                    autoComplete="password-confirm"
                    aria-invalid={!!errorsPass["password-confirm"]}
                    aria-describedby={errorsPass["password-confirm"]?.message}
                    error={
                      errorsPass["password-confirm"]?.message ||
                      updatePasswordError?.message
                    }
                    isProfileSettingForm={true}
                  />
                </div>
                <div className="flex gap-2">
                  <Button
                    variant="primary"
                    size="sm"
                    type="submit"
                    disabled={!isDirtyPass || isUpdatingPassword}
                  >
                    {isUpdatingPassword ? "Saving..." : "Save"}
                  </Button>
                  <Button
                    variant="secondary"
                    size="sm"
                    type="button"
                    disabled={isUpdatingPassword}
                    onClick={() => {
                      setIsEditingPassword(false);
                      resetPassword();
                    }}
                  >
                    Cancel
                  </Button>
                </div>
              </div>
              <ul className="flex w-fit flex-col gap-1.5 rounded-xl bg-slate-50 px-4 py-3 text-start">
                {PASSWORD_RULES.map((rule) => {
                  const passed = rule.test(newPassword);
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
            </div>
          ) : (
            <>
              <div className="space-y-1">
                <p className="text-ink text-sm font-semibold">Password</p>
                <p className="text-ink/60 tracking-widest">••••••••</p>
              </div>
              <Button
                variant="outline"
                size="sm"
                type="button"
                onClick={() => setIsEditingPassword(true)}
              >
                <Edit3 className="me-2 h-4 w-4" />
                Edit password
              </Button>
            </>
          )}
        </form>
        <TwoFactor />
      </div>
    </DashboardCard>
  );
}
