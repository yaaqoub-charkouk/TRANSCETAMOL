import { zodResolver } from "@hookform/resolvers/zod";
import type { UserProfileInput } from "./BasicProfileForm";
import { useForm } from "react-hook-form";
import { useState, useEffect } from "react";
import { Navigate } from "react-router";
import Select from "../components/ui/Select";
import z from "zod";
import { BloodType, ConsultationMode } from "../types";
import Input from "../components/ui/Input";

interface DoctorProfileFormProps {
  id: string;
  basicData: UserProfileInput;
  doctorData?: Partial<DoctorProfileInput>;
  onSave?: (data: Partial<DoctorProfileInput>) => void;
  setIsSubmitting: (isSubmitting: boolean) => void;
}

const tempSpecialties = [
  "Dentist",
  "General Practitioner",
  "Surgeon",
  "Orthopedist",
  "Dermatologist",
  "Ophthalmologist",
  "ENT",
  "Cardiologist",
  "Neurologist",
  "Gynecologist",
  "Pediatrician",
  "Psychiatrist",
  "Urologist",
  "Anesthesiologist",
  "Radiologist",
  "Pathologist",
] as const;

const DoctorProfileSchema = z.object({
  specialty_id: z.enum(tempSpecialties, "Specialty is required"),
  license_number: z.string().min(1, "License number is required"),
  years_experience: z
    .number()
    .min(0, "Years of experience must be non-negative"),
  biography: z.string(),
  office_address: z.string(),
  consultation_mode: z.enum(Object.values(ConsultationMode)),
});

export type DoctorProfileInput = z.infer<typeof DoctorProfileSchema>;

const SpecialtyOptions = tempSpecialties.map((specialty) => (
  <option key={specialty} value={specialty}>
    {specialty}
  </option>
));

const ConsultationModeOptions = Object.values(ConsultationMode).map(
  (consultationMode) => (
    <option key={consultationMode} value={consultationMode}>
      {consultationMode}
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

  // Save current values when the component unmounts (clicking the Back button)
  useEffect(() => {
    return () => {
      onSave?.(getValues());
    };
  }, [getValues, onSave]);

  const onSubmit = async (data: DoctorProfileInput) => {
    setIsSubmitting(true);
    setError(null);

    const finalPayLoad = {
      ...basicData,
      ...data,
    };

    try {
      const response = await fetch(
        `${import.meta.env.VITE_API_GATEWAY_URL}/api/doctors`,
        {
          method: "PUT",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(finalPayLoad),
        },
      );
      if (!response.ok) {
        throw new Error("Failed to update profile, Please try again.");
      }
      <Navigate to="/dashboard" />;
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
        {...register("specialty_id")}
        error={errors.specialty_id?.message}
      >
        <option value="" disabled selected>
          Select specialty
        </option>
        {SpecialtyOptions}
      </Select>
      <div className="border-primary/40 relative flex flex-col justify-between gap-8 rounded-2xl border p-6">
        <span className="text-ink/60 absolute top-0 left-4 translate-y-[-50%] bg-white px-2 text-sm">
          Emergency Contact Information
        </span>
        <div className="grid grid-cols-1 gap-2 sm:grid-cols-2">
          <Input
            label="Office Address*"
            type="text"
            {...register("office_address")}
            error={errors.office_address?.message}
          />
          <Input
            label="Years of Experience*"
            type="number"
            {...register("years_experience")}
            error={errors.years_experience?.message}
          />
        </div>
        <Select
          label="Consultation Mode*"
          {...register("consultation_mode")}
          error={errors.consultation_mode?.message}
        >
          <option value="" disabled selected>
            Select consultation mode
          </option>
          {ConsultationModeOptions}
        </Select>
      </div>
    </form>
  );
}
