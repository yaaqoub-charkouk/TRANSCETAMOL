import z from "zod";
import { PreferredLanguage, type User } from "../types";
import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";
import { useUpdateUser } from "../hooks/useUser";
import Button from "../components/ui/Button";

const UserProfileSchema = z.object({
  firstName: z.string().min(3, "First name must be at least 3 characters long"),
  lastName: z.string().min(3, "Last name must be at least 3 characters long"),
  phoneNumber: z
    .string()
    .min(7, "Phone number must be at least 7 characters long")
    .optional()
    .or(z.literal("")),
  addressLine: z
    .string()
    .min(5, "Address must be at least 5 characters long")
    .optional()
    .or(z.literal("")),
  city: z
    .string()
    .min(2, "City must be at least 2 characters long")
    .optional()
    .or(z.literal("")),
  postalCode: z
    .string()
    .min(3, "Postal code must be at least 3 characters long")
    .optional()
    .or(z.literal("")),
  country: z
    .string()
    .min(2, "Country must be at least 2 characters long")
    .optional()
    .or(z.literal("")),
  preferredLanguage: z.enum([
    PreferredLanguage.EN,
    PreferredLanguage.FR,
    PreferredLanguage.AR,
  ]),
  timezone: z.string(),
});

export type UserProfileFormValues = z.infer<typeof UserProfileSchema>;

export default function UserProfileForm({ profile }: { profile: User }) {
  const {
    register,
    handleSubmit,
    reset,
    formState: { isDirty, dirtyFields, errors, isSubmitting },
  } = useForm<UserProfileFormValues>({
    resolver: zodResolver(UserProfileSchema),
    defaultValues: {
      firstName: profile.firstName,
      lastName: profile.lastName,
      phoneNumber: profile.phoneNumber ?? "",
      addressLine: profile.addressLine ?? "",
      city: profile.city ?? "",
      postalCode: profile.postalCode ?? "",
      country: profile.country ?? "",
      preferredLanguage: profile.preferredLanguage ?? PreferredLanguage.EN,
      timezone:
        profile.timezone ?? Intl.DateTimeFormat().resolvedOptions().timeZone,
    },
  });

  const { mutate: updateUser, isPending, error: updateError } = useUpdateUser();

  const onSubmit = (data: UserProfileFormValues) => {
    const payload: Partial<UserProfileFormValues> = {};

    for (const key of Object.keys(
      dirtyFields,
    ) as (keyof UserProfileFormValues)[]) {
      payload[key] = data[key] as never;
    }
    updateUser(payload, {
      onSuccess: (updatedUser) => {
        reset({
          firstName: updatedUser.firstName,
          lastName: updatedUser.lastName,
          phoneNumber: updatedUser.phoneNumber ?? "",
          addressLine: updatedUser.addressLine ?? "",
          city: updatedUser.city ?? "",
          postalCode: updatedUser.postalCode ?? "",
          country: updatedUser.country ?? "",
          preferredLanguage:
            updatedUser.preferredLanguage ?? PreferredLanguage.EN,
          timezone:
            updatedUser.timezone ??
            Intl.DateTimeFormat().resolvedOptions().timeZone,
        });
      },
    });
  };
  //TODO: add the inputs fields
  return (
    <form onSubmit={handleSubmit(onSubmit)} className="w-full space-y-6">
      <div className="flex items-center justify-between">
        <h2 className="font-heading text-primary/80 text-2xl font-bold">
          Personal Information
        </h2>
      </div>

      <div className="flex items-center gap-3">
        {isDirty && (
          <Button type="button" variant="secondary" onClick={() => reset()}>
            Cancel
          </Button>
        )}
        <Button
          variant="primary"
          type="submit"
          disabled={!isDirty || isPending}
        >
          {isPending ? "Saving..." : "Save Changes"}
        </Button>
      </div>
    </form>
  );
}
