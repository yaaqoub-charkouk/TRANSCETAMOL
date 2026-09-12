import { zodResolver } from "@hookform/resolvers/zod";
import type { UserProfileInput } from "./BasicProfileForm";
import { useForm } from "react-hook-form";
import { useState, useEffect } from "react";
import { useNavigate } from "react-router";
import Select from "../components/ui/Select";
import z from "zod";
import { BloodType, ResponsibleRelationship } from "../types";
import Input from "../components/ui/Input";

interface PatientProfileFormProps {
  id: string;
  basicData: UserProfileInput;
  patientData?: Partial<PatientProfileInput>;
  onSave?: (data: Partial<PatientProfileInput>) => void;
  setIsSubmitting: (isSubmitting: boolean) => void;
}

const PatientProfileSchema = z.object({
  blood_type: z.enum(Object.values(BloodType), "Blood type is required"),
  emergency_contact_name: z
    .string()
    .min(1, "Emergency contact name is required"),
  emergency_contact_phone: z.string().refine((val) => {
    const digits = val.replace(/\D/g, "");
    return digits.length >= 7 && digits.length <= 15;
  }, "Phone number must be between 7 and 15 digits"),
  emergency_contact_relationship: z.enum(
    Object.values(ResponsibleRelationship),
    "Emergency contact relationship is required",
  ),
});

export type PatientProfileInput = z.infer<typeof PatientProfileSchema>;

const BloodTypeOptions = Object.values(BloodType).map((bloodType) => (
  <option key={bloodType} value={bloodType}>
    {bloodType}
  </option>
));

const ResponsibleRelationshipOptions = Object.values(
  ResponsibleRelationship,
).map((relationship) => (
  <option key={relationship} value={relationship}>
    {relationship}
  </option>
));

export default function PatientProfileForm({
  id,
  basicData,
  patientData,
  onSave,
  setIsSubmitting,
}: PatientProfileFormProps) {
  const navigate = useNavigate();
  const [error, setError] = useState<string | null>(null);
  const {
    register,
    handleSubmit,
    getValues,
    formState: { errors },
  } = useForm<PatientProfileInput>({
    resolver: zodResolver(PatientProfileSchema),
    defaultValues: { ...patientData },
  });

  // Save current values when the component unmounts (clicking the Back button)
  useEffect(() => {
    return () => {
      onSave?.(getValues());
    };
  }, [getValues, onSave]);

  const onSubmit = async (data: PatientProfileInput) => {
    setIsSubmitting(true);
    setError(null);

    const finalPayLoad = {
      ...basicData,
      ...data,
    };

    try {
      const response = await fetch(
        `${import.meta.env.VITE_API_GATEWAY_URL}/api/patients`,
        {
          method: "PUT",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(finalPayLoad),
        },
      );
      if (!response.ok) {
        throw new Error("Failed to update profile, Please try again.");
      }
      navigate("/dashboard");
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
        label="Blood Type*"
        {...register("blood_type")}
        error={errors.blood_type?.message}
      >
        <option value="" disabled selected>
          Select blood type
        </option>
        {BloodTypeOptions}
      </Select>
      <div className="border-primary/40 relative flex flex-col justify-between gap-8 rounded-2xl border p-6">
        <span className="text-ink/60 absolute top-0 left-4 translate-y-[-50%] bg-white px-2 text-sm">
          Emergency Contact Information
        </span>
        <div className="grid grid-cols-2 gap-2">
          <Input
            label="Full Name*"
            type="text"
            {...register("emergency_contact_name")}
            error={errors.emergency_contact_name?.message}
          />
          <Input
            label="Phone*"
            type="tel"
            {...register("emergency_contact_phone")}
            error={errors.emergency_contact_phone?.message}
          />
        </div>
        <Select
          label="Relationship*"
          {...register("emergency_contact_relationship")}
          error={errors.emergency_contact_relationship?.message}
        >
          <option value="" disabled selected>
            Select relationship
          </option>
          {ResponsibleRelationshipOptions}
        </Select>
      </div>
    </form>
  );
}
