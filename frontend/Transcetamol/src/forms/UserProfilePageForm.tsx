import DashboardCard from "../components/cards/DashboardCard";
import z from "zod";
import { PreferredLanguage, type User } from "../types";
import { zodResolver } from "@hookform/resolvers/zod";
import { Controller, useForm, useWatch } from "react-hook-form";
import { useUpdateUser } from "../hooks/useUser";
import Button from "../components/ui/Button";
import Input from "../components/ui/Input";
import Select from "../components/ui/Select";
import { getCountriesSorted } from "../utils/getCountriesSorted";
import { useEffect, useState } from "react";
import { checkIsPhoneVerified } from "../utils/phoneUtils";
import { CheckCheckIcon, UserRound } from "lucide-react";
import ResendOTP from "../components/ui/form/ResendOTP";
import { toast } from "react-toastify";
import OTPVerificationCard from "../components/ui/form/OTPVerificationCard";
import ProfilePictureUpload from "./ProfilePictureUpload";
import { useQueryClient } from "@tanstack/react-query";
import { uploadProfilePicture } from "../utils/uploadProfilePicture";

const countryOptions = getCountriesSorted();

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
  profilePicture: z.instanceof(File).nullable().optional(),
});

export type UserProfileFormValues = z.infer<typeof UserProfileSchema>;

export default function UserProfileForm({ profile }: { profile: User }) {
  const [isPhoneVerified, setIsPhoneVerified] = useState(false);
  const [verifiedPhoneNumber, setVerifiedPhoneNumber] = useState(
    profile.phoneNumber ?? "",
  );
  const [isVerifyingPhone, setIsVerifyingPhone] = useState(false);
  const [isUploadingPicture, setIsUploadingPicture] = useState(false);
  const [pictureKey, setPictureKey] = useState(0);
  const queryClient = useQueryClient();

  useEffect(() => {
    checkIsPhoneVerified().then((isPhoneVerified) => {
      setIsPhoneVerified(isPhoneVerified);
    });
  }, []);

  const {
    register,
    handleSubmit,
    control,
    reset,
    trigger,
    setValue,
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
      profilePicture: null,
    },
  });

  const { mutate: updateUser, isPending, error: updateError } = useUpdateUser();

  const phoneNumber = useWatch({ control, name: "phoneNumber" });

  const verifiedDigits = verifiedPhoneNumber.replace(/\D/g, "");
  const currentDigits = (phoneNumber ?? "").replace(/\D/g, "");

  const isCurrentPhoneVerified =
    isPhoneVerified &&
    currentDigits.length > 0 &&
    currentDigits === verifiedDigits;

  const onSubmit = async (data: UserProfileFormValues) => {
    if (!isCurrentPhoneVerified) {
      toast.error("Please verify your phone number");
      return;
    }

    if (dirtyFields.profilePicture && data.profilePicture) {
      setIsUploadingPicture(true);
      try {
        await uploadProfilePicture(data.profilePicture);
        await queryClient.invalidateQueries({ queryKey: ["profilePicture"] });
        await queryClient.invalidateQueries({ queryKey: ["currentUser"] });
      } catch (error) {
        toast.error(
          error instanceof Error
            ? error.message
            : "Failed to upload profile picture",
        );
        return;
      } finally {
        setIsUploadingPicture(false);
      }
    }

    const payload: Partial<UserProfileFormValues> = {};

    for (const key of Object.keys(
      dirtyFields,
    ) as (keyof UserProfileFormValues)[]) {
      if (key === "profilePicture") continue;
      payload[key] = data[key] as never;
    }

    if (Object.keys(payload).length === 0) {
      reset({ ...data, profilePicture: null });
      setPictureKey((k) => k + 1);
      return;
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
          profilePicture: null,
        });
        setPictureKey((k) => k + 1);
      },
    });
    toast.success("Your personal information have been updated successfully.");
  };
  const handleCancel = () => {
    reset({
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
      profilePicture: null,
    });
    setPictureKey((k) => k + 1);
  };

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="w-full space-y-6">
      <ProfilePictureUpload
        key={pictureKey}
        profile={profile}
        onFileSelected={(file) =>
          setValue("profilePicture", file, { shouldDirty: true })
        }
      />
      <DashboardCard className="border-border space-y-6 border">
        <div className="flex items-center gap-3">
          <div className="bg-primary/10 text-primary rounded-xl p-2.5">
            <UserRound size={22} />
          </div>
          <div>
            <h2 className="font-heading text-ink text-xl font-bold">
              Personal Information
            </h2>
            <p className="text-ink/60 text-sm">
              Update your personal and contact details.
            </p>
          </div>
        </div>
        <div className="space-y-5">
          <div className="grid gap-4 sm:grid-cols-2">
            <Input
              label="First Name"
              type="text"
              {...register("firstName")}
              error={errors.firstName?.message}
              aria-invalid={!!errors.firstName}
              aria-describedby={
                errors.firstName?.message
                  ? `${errors.firstName?.message}`
                  : undefined
              }
              isProfileSettingForm={true}
            />
            <Input
              label="Last Name"
              type="text"
              {...register("lastName")}
              error={errors.lastName?.message}
              aria-invalid={!!errors.lastName}
              aria-describedby={
                errors.lastName?.message
                  ? `${errors.lastName?.message}`
                  : undefined
              }
              isProfileSettingForm={true}
            />
          </div>
          <div className="flex flex-col gap-4 sm:flex-row sm:items-end">
            <Controller
              control={control}
              name="phoneNumber"
              render={({ field, fieldState }) => (
                <Input
                  {...field}
                  value={field.value ?? ""}
                  label="Phone Number*"
                  type="tel"
                  error={fieldState.error?.message}
                  aria-invalid={!!errors.phoneNumber}
                  aria-describedby={
                    errors.phoneNumber?.message
                      ? `${errors.phoneNumber?.message}`
                      : undefined
                  }
                  isProfileSettingForm={true}
                />
              )}
            />
            {isCurrentPhoneVerified ? (
              <div className="flex items-center gap-2 rounded-lg p-2">
                <CheckCheckIcon className="text-primary/80 text-xl" />
                <p className="text-ink/80 text-sm">Phone Number Verified</p>
              </div>
            ) : (
              <ResendOTP
                phoneNumber={phoneNumber ?? ""}
                onAlreadyVerified={(verifiedPhone) => {
                  setVerifiedPhoneNumber(verifiedPhone);
                  setIsPhoneVerified(true);
                  setIsVerifyingPhone(false);
                }}
                onCodeSent={() => setIsVerifyingPhone(true)}
                onVerifyStart={() => trigger("phoneNumber")}
              />
            )}
          </div>
          <div className="flex items-center gap-4">
            {isVerifyingPhone && !isCurrentPhoneVerified && (
              <OTPVerificationCard
                key={phoneNumber ?? ""}
                isProfileSettingForm={true}
                phoneNumber={phoneNumber ?? ""}
                onVerified={() => {
                  setVerifiedPhoneNumber(phoneNumber ?? "");
                  setIsPhoneVerified(true);
                  setIsVerifyingPhone(false);
                }}
              />
            )}
          </div>
          <div className="grid gap-4 md:grid-cols-3">
            <Input
              label="Address Line*"
              type="text"
              {...register("addressLine")}
              error={errors.addressLine?.message}
              aria-invalid={!!errors.addressLine}
              aria-describedby={
                errors.addressLine?.message
                  ? `${errors.addressLine?.message}`
                  : undefined
              }
              isProfileSettingForm={true}
            />
            <Input
              label="City*"
              type="text"
              {...register("city")}
              error={errors.city?.message}
              aria-invalid={!!errors.city}
              aria-describedby={
                errors.city?.message ? `${errors.city?.message}` : undefined
              }
              isProfileSettingForm={true}
            />
            <Input
              label="Postal Code*"
              type="text"
              {...register("postalCode")}
              error={errors.postalCode?.message}
              aria-invalid={!!errors.postalCode}
              aria-describedby={
                errors.postalCode?.message
                  ? `${errors.postalCode?.message}`
                  : undefined
              }
              isProfileSettingForm={true}
            />
          </div>
          <div className="grid gap-4 sm:grid-cols-2">
            <Select
              label="Country*"
              {...register("country")}
              error={errors.country?.message}
              aria-invalid={!!errors.country}
              aria-describedby={
                errors.country?.message
                  ? `${errors.country?.message}`
                  : undefined
              }
              isProfileSettingForm={true}
            >
              <option value="">Select Country</option>
              {countryOptions.map((country) => (
                <option key={country.code} value={country.name}>
                  {country.emoji} {country.name}
                </option>
              ))}
            </Select>
            <Select
              label="Preferred Language*"
              {...register("preferredLanguage")}
              error={errors.preferredLanguage?.message}
              aria-invalid={!!errors.preferredLanguage}
              aria-describedby={
                errors.preferredLanguage?.message
                  ? `${errors.preferredLanguage?.message}`
                  : undefined
              }
              isProfileSettingForm={true}
            >
              <option value="">Select Preferred Language</option>
              <option value={PreferredLanguage.EN}>English</option>
              <option value={PreferredLanguage.FR}>French</option>
              <option value={PreferredLanguage.AR}>Arabic</option>
            </Select>
          </div>
          {/* <Controller
            control={control}
            name="dateOfBirth"
            render={({ field }) => {
              <DatePicker
                label="Date of Birth*"
                value={field.value}
                onChange={field.onChange}
                onBlur={field.onBlur}
                error={errors.dateOfBirth?.message}
                toDate={new Date()}
                aria-invalid={!!errors.dateOfBirth}
                aria-describedby={
                  errors.dateOfBirth?.message
                    ? `${errors.dateOfBirth?.message}`
                    : undefined
                }
              />;
            }}
          /> */}
        </div>
        <div className="flex flex-wrap items-center justify-end gap-3">
          {isDirty && (
            <Button
              type="button"
              variant="secondary"
              onClick={() => handleCancel()}
            >
              Cancel
            </Button>
          )}
          {updateError && (
            <p className="text-sm font-semibold text-red-600">
              {updateError.message}
            </p>
          )}
          <Button
            variant="primary"
            type="submit"
            disabled={
              !isDirty || isPending || isSubmitting || isUploadingPicture
            }
          >
            {isSubmitting || isUploadingPicture ? "Saving..." : "Save Changes"}
          </Button>
        </div>
      </DashboardCard>
    </form>
  );
}
