import z from "zod";
import { Gender, PreferredLanguage, type User } from "../types";
import { zodResolver } from "@hookform/resolvers/zod";
import { useForm } from "react-hook-form";

const UserProfilePageSchema = z.object({
  firstName: z.string().min(3, "First name must be at least 3 characters long"),
  lastName: z.string().min(3, "Last name must be at least 3 characters long"),
  email: z.string().email("Invalid email address"),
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
  "password-confirm": z
    .string()
    .min(8, "Confirm Password must be at least 8 characters long"),
  phoneNumber: z
    .string()
    .min(7, "Phone number must be at least 7 characters long"),
  // gender: z.enum([Gender.MALE, Gender.FEMALE], "Gender is required"),
  // dateOfBirth: z
  //   .string()
  //   .refine((val) => !isNaN(Date.parse(val)), "Invalid date of birth")
  //   .refine((val) => {
  //     const birthDate = new Date(val);
  //     const today = new Date();
  //     const age = today.getFullYear() - birthDate.getFullYear();
  //     if (age < 18) return false;
  //     if (age === 18) {
  //       const monthDiff = today.getMonth() - birthDate.getMonth();
  //       const dayDiff = today.getDate() - birthDate.getDate();
  //       if (monthDiff < 0 || (monthDiff === 0 && dayDiff < 0)) {
  //         return false;
  //       }
  //     }
  //     return true;
  //   }, "You must be at least 18 years old"),
  addressLine: z.string().min(5, "Address must be at least 5 characters long"),
  city: z.string().min(2, "City must be at least 2 characters long"),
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
  profilePicture: z.instanceof(File).nullable(),
  profilePictureId: z.string(),
});

export type UserProfilePage = z.infer<typeof UserProfilePageSchema>;

export default function UserProfileForm({ profile }: { profile: User }) {
  const { register, handleSubmit, setValue } = useForm<UserProfilePage>({
    resolver: zodResolver(UserProfilePageSchema),
    defaultValues: {
      ...profile,
      timezone:
        profile?.timezone !== Intl.DateTimeFormat().resolvedOptions().timeZone
          ? profile?.timezone
          : Intl.DateTimeFormat().resolvedOptions().timeZone,
    },
  });

  const onSubmit = (data: UserProfilePage) => {
    console.log("DATA FROM USER PROFILE", data);
  };
  return (
    <>
      <div className="flex items-center justify-between">
        <h1 className="font-heading text-primary/80 text-3xl font-bold">
          User Profile
        </h1>
      </div>
    </>
  );
}
