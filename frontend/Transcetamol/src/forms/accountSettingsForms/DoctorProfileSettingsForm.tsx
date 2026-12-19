import { Stethoscope } from "lucide-react";
import DashboardCard from "../../components/cards/DashboardCard";
import { useForm } from "react-hook-form";
import type { Doctor } from "../../types";
import {
  ConsultationModeOptions,
  DoctorProfileSchema,
  type DoctorProfileInput,
} from "../utils/DoctorProfileSchema";
import { zodResolver } from "@hookform/resolvers/zod";
import { useUpdateDoctor } from "../../hooks/useUser";
import Button from "../../components/ui/Button";
import Select from "../../components/ui/Select";
import Input from "../../components/ui/Input";
import { useSpecialties } from "../../hooks/useSpecialties";
import clsx from "clsx";

export default function DoctorProfileSettingsForm({
  profile,
}: {
  profile: Doctor | null;
}) {
  const doctor = profile;

  const {
    register,
    handleSubmit,
    reset,
    formState: { isDirty, dirtyFields, errors, isSubmitting },
  } = useForm<DoctorProfileInput>({
    resolver: zodResolver(DoctorProfileSchema),
    defaultValues: {
      specialtyId: doctor?.specialtyId || "",
      officeAddress: doctor?.officeAddress || "",
      licenseNumber: doctor?.licenseNumber || "",
      yearsExperience: doctor?.yearsExperience || 0,
      consultationMode: doctor?.consultationMode || "BOTH",
      biography: doctor?.biography || "",
    },
  });

  const {
    mutate: updateDoctor,
    isPending: isUpdatingDoctor,
    error: updateDoctorError,
  } = useUpdateDoctor(doctor?.id ?? "");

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

  const onSubmit = (data: DoctorProfileInput) => {
    const payload: Partial<DoctorProfileInput> = {};

    for (const key of Object.keys(
      dirtyFields,
    ) as (keyof DoctorProfileInput)[]) {
      payload[key] = data[key] as never;
    }
    updateDoctor(payload as DoctorProfileInput, {
      onSuccess: (updatedP) => {
        reset({
          specialtyId: updatedP.specialtyId ?? "",
          officeAddress: updatedP.officeAddress ?? "",
          licenseNumber: updatedP.licenseNumber ?? "",
          yearsExperience: updatedP.yearsExperience ?? 0,
          consultationMode: updatedP.consultationMode || "BOTH",
          biography: updatedP.biography ?? "",
        });
      },
    });
  };

  const handleCancel = () => {
    reset({
      specialtyId: doctor?.specialtyId || "",
      officeAddress: doctor?.officeAddress || "",
      licenseNumber: doctor?.licenseNumber || "",
      yearsExperience: doctor?.yearsExperience || 0,
      consultationMode: doctor?.consultationMode || "BOTH",
      biography: doctor?.biography || "",
    });
  };

  if (!doctor)
    return (
      <div className="flex h-full w-full items-center justify-center">
        loading ...
      </div>
    );

  return (
    <DashboardCard className="border-border space-y-6 border">
      <div className="flex items-center gap-3">
        <div className="bg-primary/10 text-primary rounded-xl p-2.5">
          <Stethoscope size={22} />
        </div>

        <h2 className="font-heading text-ink text-xl font-bold">
          Doctor Profile
        </h2>
      </div>
      <form onSubmit={handleSubmit(onSubmit)} className="space-y-5">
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
          isProfileSettingForm={true}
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
        <div className="grid w-full gap-4 sm:grid-cols-2 lg:grid-cols-3">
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
            isProfileSettingForm={true}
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
            isProfileSettingForm={true}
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
            isProfileSettingForm={true}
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
          isProfileSettingForm={true}
        >
          <option value="" disabled>
            Select consultation mode
          </option>
          {ConsultationModeOptions}
        </Select>
        <div className="flex w-full flex-col gap-3">
          <label className="text-ink/60 block text-sm font-semibold">
            Biography*
          </label>
          <textarea
            {...register("biography")}
            placeholder="Tell us about your professional experience and qualifications..."
            className={clsx(
              "focus:ring-primary/80 text-ink placeholder:text-ink/30 border-border block h-32 w-full rounded-lg border bg-white px-4 py-3 text-sm shadow-sm focus:outline-none",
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
          {updateDoctorError && (
            <p className="text-sm font-semibold text-red-600">
              {updateDoctorError.message}
            </p>
          )}
          <Button
            variant="primary"
            type="submit"
            disabled={!isDirty || isUpdatingDoctor || isSubmitting}
          >
            {isSubmitting ? "Saving..." : "Save Changes"}
          </Button>
        </div>
      </form>
    </DashboardCard>
  );
}
