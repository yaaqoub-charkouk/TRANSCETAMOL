import z from "zod";
import { Gender, PreferredLanguage } from "../types";
import { useForm, Controller, useWatch } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import Input from "../components/ui/Input";
import Select from "../components/ui/Select";
import DatePicker from "../components/ui/form/DatePicker";
import AvatarUpload from "../components/ui/form/AvatarUpload";
import { getCountriesSorted } from "../utils/getCountriesSorted";
import { useState, useEffect } from "react";
import { CheckCheckIcon } from "lucide-react";
import ResendOTP from "../components/ui/form/ResendOTP";
import OTPVerificationCard from "../components/ui/form/OTPVerificationCard";
// import { toast } from "react-toastify";
import { useProfilePicture } from "../hooks/useProfilePicture";
import { useAuth } from "../context/AuthContext";

const countryOptions = getCountriesSorted();

const UserProfileSchema = z.object({
  gender: z.enum([Gender.MALE, Gender.FEMALE], "Gender is required"),
  dateOfBirth: z
    .string()
    .refine((val) => !isNaN(Date.parse(val)), "Invalid date of birth")
    .refine((val) => {
      const birthDate = new Date(val);
      const today = new Date();
      const age = today.getFullYear() - birthDate.getFullYear();
      if (age < 18) return false;
      if (age === 18) {
        const monthDiff = today.getMonth() - birthDate.getMonth();
        const dayDiff = today.getDate() - birthDate.getDate();
        if (monthDiff < 0 || (monthDiff === 0 && dayDiff < 0)) {
          return false;
        }
      }
      return true;
    }, "You must be at least 18 years old"),
  phoneNumber: z.string().refine((val) => {
    const digits = val.replace(/\D/g, "");
    return digits.length >= 7 && digits.length <= 15;
  }, "Phone number must be between 7 and 15 digits"),
  addressLine: z
    .string()
    .min(5, "Address line must be at least 5 characters long"),
  city: z.string().min(2, "City must be at least 2 characters long"),
  postalCode: z.string().min(3, "Postal code is required"),
  country: z.string().min(2, "Country is required"),
  preferredLanguage: z.enum([
    PreferredLanguage.EN,
    PreferredLanguage.FR,
    PreferredLanguage.AR,
  ]),
  timezone: z.string(),
  profilePicture: z.instanceof(File).nullable().optional(),
});

export type UserProfileInput = z.infer<typeof UserProfileSchema>;

export default function BasicProfileForm({
  id,
  onNext,
  basicData,
  isPhoneVerified,
  onPhoneVerified,
}: {
  id: string;
  onNext: (data: UserProfileInput) => void;
  basicData?: UserProfileInput;
  isPhoneVerified: boolean;
  onPhoneVerified: (phoneNumber: string) => void;
}) {
  const [isVerifyingPhone, setIsVerifyingPhone] = useState(false);
  const [avatarPreview, setAvatarPreview] = useState<string | undefined>(
    undefined,
  );
  const { user } = useAuth();
  const { data: profilePicture } = useProfilePicture(
    user?.profilePictureId ?? "",
  );
  const displayedPicture = avatarPreview ?? profilePicture;

  const {
    register,
    handleSubmit,
    control,
    setValue,
    trigger,
    formState: { errors },
  } = useForm<UserProfileInput>({
    resolver: zodResolver(UserProfileSchema),
    defaultValues: {
      ...basicData,
      timezone: Intl.DateTimeFormat().resolvedOptions().timeZone,
      preferredLanguage: PreferredLanguage.EN,
    },
  });

  const phoneNumber = useWatch({ control, name: "phoneNumber" });

  useEffect(() => {
    if (basicData?.profilePicture instanceof File) {
      const reader = new FileReader();
      reader.onloadend = () => setAvatarPreview(reader.result as string);
      reader.readAsDataURL(basicData.profilePicture);
    }
  }, [basicData?.profilePicture]);

  const savedDigits = (basicData?.phoneNumber ?? "").replace(/\D/g, "");
  const currentDigits = (phoneNumber ?? "").replace(/\D/g, "");
  const isCurrentPhoneVerified =
    isPhoneVerified && currentDigits === savedDigits;
  // const onSubmit = async (data: UserProfileInput) => {
  //   setIsSubmitting(true);
  //   setError(null);
  //   try {
  //     const response = await fetch(
  //       `${import.meta.env.VITE_API_GATEWAY_URL}/api/patients`,
  //       {
  //         method: "PUT",
  //         headers: { "Content-Type": "application/json" },
  //         body: JSON.stringify(data),
  //       },
  //     );
  //     if (!response.ok) {
  //       throw new Error("Failed to update profile, Please try again.");
  //     }
  //     <Navigate to="/dashboard" />;
  //   } catch (error: unknown) {
  //     if (error instanceof Error) {
  //       setError(error.message);
  //     } else {
  //       setError("An unexpected error occurred.");
  //     }
  //   } finally {
  //     setIsSubmitting(false);
  //   }
  // };
  return (
    <form
      id={id}
      onSubmit={handleSubmit((data) => {
        // TODO: uncomment this after dev
        // if (!isCurrentPhoneVerified) {
        //   toast.error("Please verify your phone number before continuing");
        //   return;
        // }
        onNext(data);
      })}
      className="mb-6 flex flex-col gap-6"
    >
      {/* {error && (
        <div className="rounded-lg border border-red-200 bg-red-50 p-3 text-sm text-red-600">
          {error}
        </div>
      )} */}
      <div className="flex flex-col items-center justify-center">
        <label className="text-ink/60 mb-2 text-sm font-semibold">
          Upload Profile Picture
        </label>
        <AvatarUpload
          className="border-border h-24 w-24 cursor-pointer border hover:bg-gray-50"
          src={displayedPicture}
          onChange={(file) => {
            setValue("profilePicture", file);
          }}
        />
      </div>
      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
        <Select
          label="Gender*"
          {...register("gender")}
          error={errors.gender?.message}
          aria-invalid={!!errors.gender}
          aria-describedby={
            errors.gender?.message ? `${errors.gender?.message}` : undefined
          }
        >
          <option value="">Select your gender</option>
          <option value={Gender.MALE}>Male</option>
          <option value={Gender.FEMALE}>Female</option>
        </Select>
        <Select
          label="Preferred Language"
          {...register("preferredLanguage")}
          defaultValue={PreferredLanguage.EN}
          error={errors.preferredLanguage?.message}
          aria-invalid={!!errors.preferredLanguage}
          aria-describedby={
            errors.preferredLanguage?.message
              ? `${errors.preferredLanguage?.message}`
              : undefined
          }
        >
          <option value={PreferredLanguage.EN}>English</option>
          <option value={PreferredLanguage.FR}>French</option>
          <option value={PreferredLanguage.AR}>Arabic</option>
        </Select>
      </div>
      <div className="flex w-full flex-col gap-3">
        <div className="flex w-full items-start gap-4">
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
              />
            )}
          />

          {isCurrentPhoneVerified ? (
            <div className="flex shrink-0 items-center gap-2 rounded-lg p-2 pt-3">
              <CheckCheckIcon className="text-primary/80 text-xl" />
              <p className="text-ink/80 text-sm">Verified</p>
            </div>
          ) : (
            <div className="shrink-0 pt-2">
              <ResendOTP
                phoneNumber={phoneNumber ?? ""}
                onCodeSent={() => setIsVerifyingPhone(true)}
                onAlreadyVerified={(verifiedPhone) => {
                  onPhoneVerified(verifiedPhone);
                  setIsVerifyingPhone(false);
                }}
                onVerifyStart={() => trigger("phoneNumber")}
              />
            </div>
          )}
        </div>
        {isVerifyingPhone && !isCurrentPhoneVerified && (
          <OTPVerificationCard
            key={phoneNumber ?? ""}
            phoneNumber={phoneNumber ?? ""}
            onVerified={() => {
              onPhoneVerified(phoneNumber ?? "");
              setIsVerifyingPhone(false);
            }}
          />
        )}
      </div>
      <Controller
        control={control}
        name="dateOfBirth"
        render={({ field }) => (
          <DatePicker
            label="Date of Birth*"
            value={field.value}
            onChange={field.onChange}
            onBlur={field.onBlur}
            error={errors.dateOfBirth?.message}
            toDate={new Date()}
          />
        )}
      />
      <Input
        label="Address*"
        type="text"
        {...register("addressLine")}
        error={errors.addressLine?.message}
        aria-invalid={!!errors.addressLine}
        aria-describedby={
          errors.addressLine?.message
            ? `${errors.addressLine?.message}`
            : undefined
        }
      />
      <div className="grid grid-cols-3 gap-3">
        <Input
          label="City*"
          type="text"
          {...register("city")}
          error={errors.city?.message}
          aria-invalid={!!errors.city}
          aria-describedby={
            errors.city?.message ? `${errors.city?.message}` : undefined
          }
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
        />
        <Select
          label="Country*"
          {...register("country")}
          error={errors.country?.message}
          aria-invalid={!!errors.country}
          aria-describedby={
            errors.country?.message ? `${errors.country?.message}` : undefined
          }
        >
          <option value="">Select country</option>
          {countryOptions.map((c) => (
            <option key={c.code} value={c.name}>
              {c.emoji} {c.name}
            </option>
          ))}
        </Select>
      </div>

      <input type="hidden" {...register("timezone")} />
      {/* <Button
        type="button"
        variant="primary"
        className="mt-4 w-full py-3.5"
        onClick={() => onNext(data)}
        disabled={isSubmitting}
      >
        {isSubmitting ? "Saving profile..." : "Complete Profile"}
      </Button> */}
    </form>
  );
}
