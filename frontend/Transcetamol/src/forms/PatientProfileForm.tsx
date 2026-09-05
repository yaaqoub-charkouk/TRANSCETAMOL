import { zodResolver } from "@hookform/resolvers/zod";
import type { UserProfileInput } from "./BasicProfileForm";
import { useForm } from "react-hook-form";
import { useState } from "react";
import { Navigate } from "react-router";
import Select from "../components/ui/Select";
import z from "zod";

interface PatientProfileFormProps {
  id: string;
  basicData: UserProfileInput;
  setIsSubmitting: (isSubmitting: boolean) => void;
}


const PatientProfileSchema = z.object({
    blood_type: z.string().min(1, "Blood type is required"),
})

export default function PatientProfileForm({
  id,
  basicData,
  setIsSubmitting,
}: PatientProfileFormProps) {
  const [error, setError] = useState<string | null>(null);
//   const {
//     register,
//     handleSubmit,
//     formState: { errors },
//   } = useForm<UserProfileInput>({
//     resolver: zodResolver(UserProfileSchema),
//     defaultValues: {},
//   });
  const onSubmit = async (data: UserProfileInput) => {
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
    //   onSubmit={handleSubmit(onSubmit)}
      className="flex flex-col gap-6"
    >
      {error && (
        <div className="rounded-lg border border-red-200 bg-red-50 p-3 text-sm text-red-600">
          {error}
        </div>
      )}
      <Select label="Blood Type" {...register('blood_type')} error={errors.blood_type?.message} >
        <option></option>
      </Select>
    </form>
  );
}
