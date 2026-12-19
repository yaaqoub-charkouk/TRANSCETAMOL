import { HeartPulse } from "lucide-react";
import DashboardCard from "../../components/cards/DashboardCard";
import { Controller, useForm } from "react-hook-form";
import type { Patient } from "../../types";
import {
  BloodTypeOptions,
  PatientProfileSchema,
  ResponsibleRelationshipOptions,
  type PatientProfileInput,
} from "../utils/PatientProfileSchema";
import { zodResolver } from "@hookform/resolvers/zod";
import { useUpdatePatient } from "../../hooks/useUser";
import Button from "../../components/ui/Button";
import Select from "../../components/ui/Select";
import Input from "../../components/ui/Input";

export default function PatientProfileSettingsForm({
  profile,
}: {
  profile: Patient | null;
}) {
  const patient = profile;

  const {
    control,
    register,
    handleSubmit,
    reset,
    formState: { isDirty, dirtyFields, errors, isSubmitting },
  } = useForm<PatientProfileInput>({
    resolver: zodResolver(PatientProfileSchema),
    defaultValues: {
      bloodType: patient?.bloodType || "UNKNOWN",
      emergencyContactName: patient?.emergencyContactName || "",
      emergencyContactPhone: patient?.emergencyContactPhone || "",
      emergencyContactRelationship:
        patient?.emergencyContactRelationship || "FATHER",
    },
  });

  const {
    mutate: updatePatient,
    isPending: isUpdatingPatient,
    error: updatePatientError,
  } = useUpdatePatient(patient?.id ?? "");

  const onSubmit = (data: PatientProfileInput) => {
    const payload: Partial<PatientProfileInput> = {};

    for (const key of Object.keys(
      dirtyFields,
    ) as (keyof PatientProfileInput)[]) {
      payload[key] = data[key] as never;
    }
    updatePatient(payload as PatientProfileInput, {
      onSuccess: (updatedP) => {
        reset({
          bloodType: updatedP.bloodType ?? "",
          emergencyContactName: updatedP.emergencyContactName ?? "",
          emergencyContactPhone: updatedP.emergencyContactPhone ?? "",
          emergencyContactRelationship:
            updatedP.emergencyContactRelationship ?? "",
        });
      },
    });
  };
  const handleCancel = () => {
    reset({
      bloodType: patient?.bloodType || "UNKNOWN",
      emergencyContactName: patient?.emergencyContactName || "",
      emergencyContactPhone: patient?.emergencyContactPhone || "",
      emergencyContactRelationship:
        patient?.emergencyContactRelationship || "FATHER",
    });
  };

  if (!patient)
    return (
      <div className="flex h-full w-full items-center justify-center">
        loading ...
      </div>
    );

  return (
    <DashboardCard className="border-border space-y-6 border">
      <div className="flex items-center gap-3">
        <div className="bg-primary/10 text-primary rounded-xl p-2.5">
          <HeartPulse size={22} />
        </div>

        <h2 className="font-heading text-ink text-xl font-bold">
          Patient Profile
        </h2>
      </div>
      <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
        <div className="grid gap-4 sm:grid-cols-2">
          <Select
            label="Blood Type*"
            {...register("bloodType")}
            error={errors.bloodType?.message}
            aria-invalid={!!errors.bloodType}
            aria-describedby={
              errors.bloodType?.message
                ? `${errors.bloodType?.message}`
                : undefined
            }
            isProfileSettingForm={true}
          >
            <option value="" disabled>
              Select blood type
            </option>
            {BloodTypeOptions}
          </Select>
        </div>
        <div className="border-border space-y-4 border-t pt-5">
          <h3 className="font-heading text-ink font-semibold">
            Emergency Contact
          </h3>
          <div className="grid gap-4 sm:grid-cols-2">
            <Input
              label="Full Name*"
              type="text"
              {...register("emergencyContactName")}
              error={errors.emergencyContactName?.message}
              aria-invalid={!!errors.emergencyContactName}
              aria-describedby={
                errors.emergencyContactName?.message
                  ? `${errors.emergencyContactName?.message}`
                  : undefined
              }
              isProfileSettingForm={true}
            />
            <Controller
              control={control}
              name="emergencyContactPhone"
              render={({ field, fieldState }) => (
                <Input
                  {...field}
                  value={field.value ?? ""}
                  label="Phone*"
                  type="tel"
                  error={fieldState.error?.message}
                  aria-invalid={!!errors.emergencyContactPhone}
                  aria-describedby={
                    errors.emergencyContactPhone?.message
                      ? `${errors.emergencyContactPhone?.message}`
                      : undefined
                  }
                  isProfileSettingForm={true}
                />
              )}
            />
          </div>
          <Select
            label="Relationship*"
            {...register("emergencyContactRelationship")}
            error={errors.emergencyContactRelationship?.message}
            aria-invalid={!!errors.emergencyContactRelationship}
            aria-describedby={
              errors.emergencyContactRelationship?.message
                ? `${errors.emergencyContactRelationship?.message}`
                : undefined
            }
            isProfileSettingForm={true}
          >
            <option value="" disabled>
              Select relationship
            </option>
            {ResponsibleRelationshipOptions}
          </Select>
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
          {updatePatientError && (
            <p className="text-sm font-semibold text-red-600">
              {updatePatientError.message}
            </p>
          )}
          <Button
            variant="primary"
            type="submit"
            disabled={!isDirty || isUpdatingPatient || isSubmitting}
          >
            {isSubmitting ? "Saving..." : "Save Changes"}
          </Button>
        </div>
      </form>
    </DashboardCard>
  );
}
