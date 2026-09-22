import { zodResolver } from "@hookform/resolvers/zod";
import type { UserProfileInput } from "./BasicProfileForm";
import { useForm } from "react-hook-form";
import { useState, useEffect } from "react";
import { useNavigate } from "react-router";
import Select from "../components/ui/Select";
import z from "zod";
import { ConsultationMode } from "../types";
import Input from "../components/ui/Input";
import clsx from "clsx";
import { secureFetch } from "../services/api";
import { useSpecialties } from "../hooks/useSpecialties";

interface DoctorProfileFormProps {
  id: string;
  basicData: UserProfileInput;
  doctorData?: Partial<DoctorProfileInput>;
  onSave?: (data: Partial<DoctorProfileInput>) => void;
  setIsSubmitting: (isSubmitting: boolean) => void;
}

const DoctorProfileSchema = z.object({
  specialty_id: z.string().uuid("Please select a valid specialty"),
  office_address: z.string().min(5, "Address must be at least 5 characters"),
  license_number: z.string().min(1, "License number is required"),
  years_experience: z
    .number({ error: "Years of experience must be a number" })
    .nonnegative("Years of experience must be 0 or more"),
  consultation_mode: z.enum(Object.values(ConsultationMode)),
  biography: z.string().min(200, "Biography must be at least 200 characters"),
});

export type DoctorProfileInput = z.infer<typeof DoctorProfileSchema>;

// const SpecialtyOptions = tempSpecialties.map((specialty) => (
//   <option key={specialty} value={specialty}>
//     {specialty}
//   </option>
// ));

const ConsultationModeOptions = Object.values(ConsultationMode).map(
  (consultationMode) => (
    <option key={consultationMode} value={consultationMode}>
      {consultationMode[0] +
        consultationMode.slice(1).toLowerCase().replaceAll("_", " ")}
    </option>
  ),
);

export default function DoctorProfileForm({
  id,
  basicData,
  doctorData,
  onSave,
  setIsSubmitting,
}: DoctorProfileFormProps) {
  const navigate = useNavigate();
  const [error, setError] = useState<string | null>(null);
  const {
    register,
    handleSubmit,
    getValues,
    formState: { errors },
  } = useForm<DoctorProfileInput>({
    resolver: zodResolver(DoctorProfileSchema),
    defaultValues: { ...doctorData },
  });
  // Save values when the component unmounts
  useEffect(() => {
    return () => {
      onSave?.(getValues());
    };
  }, [getValues, onSave]);

  const {
    data: specialties,
    isLoading,
    error: specialtiesError,
  } = useSpecialties();

  const SpecialtyOptions = specialties?.map((specialty) => (
    <option key={specialty.id} value={specialty.id}>
      {specialty.name}
    </option>
  ));

  const onSubmit = async (data: DoctorProfileInput) => {
    setIsSubmitting(true);
    setError(null);

    const finalPayLoad = {
      ...basicData,
      ...data,
    };

    try {
      // TODO: should it be doctors or just users
      await secureFetch("/user/doctors/me/complete-profile", {
        method: "PUT",
        body: JSON.stringify(finalPayLoad),
      });
      navigate("/doctor/dashboard");
    } catch (error: unknown) {
      if (error instanceof Error) {
        setError(error.message);
      } else {
        setError("An unexpected error occurred.");
      }
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <form
      id={id}
      onSubmit={handleSubmit(onSubmit)}
      className="flex flex-col gap-6"
    >
      {error && (
        <div className="rounded-lg border border-red-200 bg-red-50 p-3 text-sm text-red-600">
          {error}
        </div>
      )}
      <Select
        label="Specialty*"
        disabled={isLoading || !!specialtiesError}
        {...register("specialty_id")}
        error={errors.specialty_id?.message}
      >
        {isLoading ? (
          <option value="" disabled>
            Loading specialties...
          </option>
        ) : specialtiesError ? (
          <option value="" disabled>
            Error fetching specialties
          </option>
        ) : (
          <>
            <option value="" disabled>
              Select specialty
            </option>
            {SpecialtyOptions}
          </>
        )}
      </Select>
      <div className="grid grid-cols-1 gap-2.5 sm:grid-cols-2 md:grid-cols-3">
        <Input
          label="Office Address*"
          type="text"
          {...register("office_address")}
          error={errors.office_address?.message}
        />
        <Input
          label="License Number*"
          type="text"
          {...register("license_number")}
          error={errors.license_number?.message}
        />
        <Input
          label="Years of Experience*"
          type="number"
          min={0}
          {...register("years_experience", { valueAsNumber: true })}
          error={errors.years_experience?.message}
        />
      </div>
      <Select
        label="Consultation Mode*"
        {...register("consultation_mode")}
        error={errors.consultation_mode?.message}
      >
        <option value="" disabled>
          Select consultation mode
        </option>
        {ConsultationModeOptions}
      </Select>
      <div className="flex flex-col gap-3">
        <label className="text-ink/60 block text-sm font-semibold">
          Biography*
        </label>
        <textarea
          {...register("biography")}
          placeholder="Tell us about your professional experience and qualifications..."
          className={clsx(
            "focus:ring-primary/80 bg-canvas text-ink placeholder:text-ink/30 border-border block h-32 w-full rounded-lg border px-4 py-3 text-sm shadow-sm focus:outline-none",
            errors.biography?.message
              ? "border-red-500 focus:border-red-500"
              : "focus:border-primary",
          )}
        />
        {errors.biography?.message && (
          <p className="text-sm text-red-600">{errors.biography.message}</p>
        )}
      </div>
    </form>
  );
}
