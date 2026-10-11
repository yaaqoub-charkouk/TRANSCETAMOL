import z from "zod";

export const UpdatePasswordSchema = z
  .object({
    "password-new": z
      .string()
      .min(8, "Password is too short")
      .regex(/[A-Z]/, "Password must contain at least one uppercase letter")
      .regex(/[a-z]/, "Password must contain at least one lowercase letter")
      .regex(/\d/, "Password must contain at least one number")
      .regex(
        /[^A-Za-z0-9]/,
        "Password must contain at least one special character",
      ),
    "password-confirm": z.string().min(1, "Confirm Password is too short"),
  })
  .refine(
    (data) =>
      data["password-new"] &&
      data["password-confirm"].length > 0 &&
      data["password-new"] === data["password-confirm"],
    {
      message: "Passwords do not match",
      path: ["password-confirm"],
    },
  );

export type UpdatePasswordInput = z.infer<typeof UpdatePasswordSchema>;

export const PASSWORD_RULES = [
  { label: "At least 8 characters", test: (v: string) => v.length >= 8 },
  { label: "One uppercase letter", test: (v: string) => /[A-Z]/.test(v) },
  { label: "One lowercase letter", test: (v: string) => /[a-z]/.test(v) },
  { label: "One number", test: (v: string) => /\d/.test(v) },
  {
    label: "One special character",
    test: (v: string) => /[^A-Za-z0-9]/.test(v),
  },
] as const;
