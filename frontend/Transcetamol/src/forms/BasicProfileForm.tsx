import z from "zod";
import { Gender, PreferredLanguage } from "../types";
import { useForm, Controller } from "react-hook-form";
import { zodResolver } from "@hookform/resolvers/zod";
import { countries } from "countries-list";
import Input from "../components/ui/Input";
import Select from "../components/ui/Select";
import DatePicker from "../components/ui/form/DatePicker";
import { getFlagEmoji } from "../utils/getFlagEmoji";
import AvatarUpload from "../components/ui/form/AvatarUpload";

// Making flags emoji from the ISO code

const countryOptions = Object.entries(countries)
  .map(([code, country]) => ({
    code,
    name: country.name,
    emoji: getFlagEmoji(code),
  }))
  .sort((a, b) => a.name.localeCompare(b.name));

const UserProfileSchema = z.object({
  // phone_number: z.string().min(10, "Phone number must be at least 10 characters long"), // TODO: if we wont use it on the register form
  gender: z.enum([Gender.MALE, Gender.FEMALE], "Gender is required"),
  date_of_birth: z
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
  phone_number: z.string().refine((val) => {
    const digits = val.replace(/\D/g, "");
    return digits.length >= 7 && digits.length <= 15;
  }, "Phone number must be between 7 and 15 digits"),
  address_line: z
    .string()
    .min(5, "Address line must be at least 5 characters long"),
  city: z.string().min(2, "City must be at least 2 characters long"),
  postal_code: z.string().min(3, "Postal code is required"),
  country: z.string().min(2, "Country is required"),
  preferred_language: z.enum([
    PreferredLanguage.EN,
    PreferredLanguage.FR,
    PreferredLanguage.AR,
  ]),
  timezone: z.string(),
  profile_picture_id: z.instanceof(File).nullable().optional(),
});

export type UserProfileInput = z.infer<typeof UserProfileSchema>;

export default function BasicProfileForm({
  id,
  onNext,
  basicData,
}: {
  id: string;
  onNext: (data: UserProfileInput) => void;
  basicData?: UserProfileInput;
}) {
  const {
    register,
    handleSubmit,
    control,
    setValue,
    formState: { errors },
  } = useForm<UserProfileInput>({
    resolver: zodResolver(UserProfileSchema),
    defaultValues: {
      ...basicData,
      timezone: Intl.DateTimeFormat().resolvedOptions().timeZone,
      preferred_language: PreferredLanguage.EN,
    },
  });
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
      onSubmit={handleSubmit(onNext)}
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
          onChange={(file) => setValue("profile_picture_id", file)}
        />
      </div>
      <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
        <Select
          label="Gender*"
          {...register("gender")}
          error={errors.gender?.message}
        >
          <option value="">Select your gender</option>
          <option value={Gender.MALE}>Male</option>
          <option value={Gender.FEMALE}>Female</option>
        </Select>
        <Select
          label="Preferred Language"
          {...register("preferred_language")}
          defaultValue={PreferredLanguage.EN}
        >
          <option value={PreferredLanguage.EN}>English</option>
          <option value={PreferredLanguage.FR}>French</option>
          <option value={PreferredLanguage.AR}>Arabic</option>
        </Select>
      </div>
      <Input
        label="Phone Number*"
        type="tel"
        {...register("phone_number")}
        error={errors.phone_number?.message}
      />
      <Controller
        control={control}
        name="date_of_birth"
        render={({ field }) => (
          <DatePicker
            label="Date of Birth*"
            value={field.value}
            onChange={field.onChange}
            onBlur={field.onBlur}
            error={errors.date_of_birth?.message}
            toDate={new Date()}
          />
        )}
      />
      <Input
        label="Address*"
        type="text"
        {...register("address_line")}
        error={errors.address_line?.message}
      />
      <div className="grid grid-cols-3 gap-3">
        <Input
          label="City*"
          type="text"
          {...register("city")}
          error={errors.city?.message}
        />
        <Input
          label="Postal Code*"
          type="text"
          {...register("postal_code")}
          error={errors.postal_code?.message}
        />
        <Select
          label="Country*"
          {...register("country")}
          error={errors.country?.message}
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
