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
    <div className="w-full space-y-6">
      <h2 className="font-heading text-primary/80 text-2xl font-bold">
        Patient Profile
      </h2>
      <form
        onSubmit={handleSubmit(onSubmit)}
        className="mb-6 flex w-full flex-col flex-wrap items-center gap-4"
      >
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
        <div className="flex flex-col justify-between gap-6 p-4">
          <h5 className="font-heading text-primary/80 text-lg font-bold">
            Emergency Contact Information
          </h5>
          <div className="grid grid-cols-2 gap-2">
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
        <div className="flex items-center gap-3">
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
    </div>
  );
}
