import { zodResolver } from "@hookform/resolvers/zod";
import type { UserProfileInput } from "./BasicProfileForm";
import { useForm } from "react-hook-form";
import { useState, useEffect } from "react";
import { useNavigate } from "react-router";
import Select from "../components/ui/Select";
import z from "zod";
import { BloodType, BloodTypeLabels, ResponsibleRelationship } from "../types";
import Input from "../components/ui/Input";
import { secureFetch } from "../services/api";
import { useQueryClient } from "@tanstack/react-query";

interface PatientProfileFormProps {
  id: string;
  basicData: UserProfileInput;
  patientData?: Partial<PatientProfileInput>;
  onSave?: (data: Partial<PatientProfileInput>) => void;
  setIsSubmitting: (isSubmitting: boolean) => void;
}

const PatientProfileSchema = z.object({
  bloodType: z.enum(Object.values(BloodType), "Blood type is required"),
  emergencyContactName: z.string().min(1, "Emergency contact name is required"),
  emergencyContactPhone: z.string().refine((val) => {
    const digits = val.replace(/\D/g, "");
    return digits.length >= 7 && digits.length <= 15;
  }, "Phone number must be between 7 and 15 digits"),
  emergencyContactRelationship: z.enum(
    Object.values(ResponsibleRelationship),
    "Emergency contact relationship is required",
  ),
});

export type PatientProfileInput = z.infer<typeof PatientProfileSchema>;

const BloodTypeOptions = Object.values(BloodType).map((bloodType) => (
  <option key={bloodType} value={bloodType}>
    {BloodTypeLabels[bloodType]}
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
  const queryClient = useQueryClient();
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

  const { profilePicture, ...restBasicData } = basicData;

  const onSubmit = async (data: PatientProfileInput) => {
    setIsSubmitting(true);
    setError(null);
    let profilePictureId: string | null = null;
    try {
      if (profilePicture) {
        const formData = new FormData();
        formData.append("file", profilePicture);

        const uploadResponse = await secureFetch("/files/upload", {
          method: "POST",
          body: formData,
        });
        profilePictureId = uploadResponse.id;
      }
    } catch (error) {
      console.log("Error uploading profile picture: ", error);
    }

    const finalPayLoad = {
      ...restBasicData,
      profilePictureId: profilePictureId,
      ...data,
    };

    try {
      // TODO: should it be patients or just users
      await secureFetch("/user/patients/me/complete-profile", {
        method: "PUT",
        body: JSON.stringify(finalPayLoad),
      });
      await queryClient.invalidateQueries({ queryKey: ["currentUser"] });
      navigate(`/patient/dashboard`);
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
        {...register("bloodType")}
        error={errors.bloodType?.message}
        aria-invalid={!!errors.bloodType}
        aria-describedby={
          errors.bloodType?.message ? `${errors.bloodType?.message}` : undefined
        }
      >
        <option value="" disabled>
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
            {...register("emergencyContactName")}
            error={errors.emergencyContactName?.message}
            aria-invalid={!!errors.emergencyContactName}
            aria-describedby={
              errors.emergencyContactName?.message ? `${errors.emergencyContactName?.message}` : undefined
            }
          />
          <Input
            label="Phone*"
            type="tel"
            {...register("emergencyContactPhone")}
            error={errors.emergencyContactPhone?.message}
            aria-invalid={!!errors.emergencyContactPhone}
            aria-describedby={
              errors.emergencyContactPhone?.message ? `${errors.emergencyContactPhone?.message}` : undefined
            }
          />
        </div>
        <Select
          label="Relationship*"
          {...register("emergencyContactRelationship")}
          error={errors.emergencyContactRelationship?.message}
          aria-invalid={!!errors.emergencyContactRelationship}
          aria-describedby={
            errors.emergencyContactRelationship?.message ? `${errors.emergencyContactRelationship?.message}` : undefined
          }
        >
          <option value="" disabled>
            Select relationship
          </option>
          {ResponsibleRelationshipOptions}
        </Select>
      </div>
    </form>
  );
}
