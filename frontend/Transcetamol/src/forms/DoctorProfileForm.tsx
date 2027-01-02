import { zodResolver } from "@hookform/resolvers/zod";
import type { UserProfileInput } from "./BasicProfileForm";
import { useForm } from "react-hook-form";
import { useState, useEffect } from "react";
import { useNavigate } from "react-router";
import Select from "../components/ui/Select";
import Input from "../components/ui/Input";
import clsx from "clsx";
import { secureFetch } from "../services/api";
import { useSpecialties } from "../hooks/useSpecialties";
import { useQueryClient } from "@tanstack/react-query";
import { useAuth } from "../context/AuthContext";
import { getRoleHomePath } from "../types";
import {
  ConsultationModeOptions,
  DoctorProfileSchema,
  type DoctorProfileInput,
} from "./utils/DoctorProfileSchema";

interface DoctorProfileFormProps {
  id: string;
  basicData: UserProfileInput;
  doctorData?: Partial<DoctorProfileInput>;
  onSave?: (data: Partial<DoctorProfileInput>) => void;
  setIsSubmitting: (isSubmitting: boolean) => void;
}

// const DoctorProfileSchema = z.object({
//   specialtyId: z.string().uuid("Please select a valid specialty"),
//   officeAddress: z.string().min(5, "Address must be at least 5 characters"),
//   licenseNumber: z.string().min(1, "License number is required"),
//   yearsExperience: z
//     .number({ error: "Years of experience must be a number" })
//     .nonnegative("Years of experience must be 0 or more"),
//   consultationMode: z.enum(Object.values(ConsultationMode)),
//   biography: z.string().min(200, "Biography must be at least 200 characters"),
// });

// export type DoctorProfileInput = z.infer<typeof DoctorProfileSchema>;

// const SpecialtyOptions = tempSpecialties.map((specialty) => (
//   <option key={specialty} value={specialty}>
//     {specialty}
//   </option>
// ));

// const ConsultationModeOptions = Object.values(ConsultationMode).map(
//   (consultationMode) => (
//     <option key={consultationMode} value={consultationMode}>
//       {consultationMode[0] +
//         consultationMode.slice(1).toLowerCase().replaceAll("_", " ")}
//     </option>
//   ),

export default function DoctorProfileForm({
  id,
  basicData,
  doctorData,
  onSave,
  setIsSubmitting,
}: DoctorProfileFormProps) {
  const navigate = useNavigate();
  const queryClient = useQueryClient();
  const { role } = useAuth();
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

    const { profilePicture, ...restBasicData } = basicData;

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
      console.error("Error uploading profile picture: ", error);
    }

    const finalPayLoad = {
      ...restBasicData,
      profilePictureId: profilePictureId,
      ...data,
    };

    try {
      // TODO: should it be doctors or just users
      await secureFetch("/user/doctors/me/complete-profile", {
        method: "PUT",
        body: JSON.stringify(finalPayLoad),
      });
      await queryClient.invalidateQueries({ queryKey: ["currentUser"] });
      navigate(role ? getRoleHomePath(role) : "/doctor/verify");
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
        {...register("specialtyId")}
        error={errors.specialtyId?.message}
        aria-invalid={!!errors.specialtyId}
        aria-describedby={
          errors.specialtyId?.message
            ? `${errors.specialtyId?.message}`
            : undefined
        }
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
          {...register("officeAddress")}
          error={errors.officeAddress?.message}
          aria-invalid={!!errors.officeAddress}
          aria-describedby={
            errors.officeAddress?.message
              ? `${errors.officeAddress?.message}`
              : undefined
          }
        />
        <Input
          label="License Number*"
          type="text"
          {...register("licenseNumber")}
          error={errors.licenseNumber?.message}
          aria-invalid={!!errors.licenseNumber}
          aria-describedby={
            errors.licenseNumber?.message
              ? `${errors.licenseNumber?.message}`
              : undefined
          }
        />
        <Input
          label="Years of Experience*"
          type="number"
          min={0}
          {...register("yearsExperience", { valueAsNumber: true })}
          error={errors.yearsExperience?.message}
          aria-invalid={!!errors.yearsExperience}
          aria-describedby={
            errors.yearsExperience?.message
              ? `${errors.yearsExperience?.message}`
              : undefined
          }
        />
      </div>
      <Select
        label="Consultation Mode*"
        {...register("consultationMode")}
        error={errors.consultationMode?.message}
        aria-invalid={!!errors.consultationMode}
        aria-describedby={
          errors.consultationMode?.message
            ? `${errors.consultationMode?.message}`
            : undefined
        }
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
          aria-invalid={!!errors.biography}
          aria-describedby={
            errors.biography?.message
              ? `${errors.biography?.message}`
              : undefined
          }
        />
        {errors.biography?.message && (
          <p className="text-sm text-red-600">{errors.biography.message}</p>
        )}
      </div>
    </form>
  );
}
