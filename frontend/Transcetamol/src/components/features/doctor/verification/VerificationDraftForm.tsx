import { zodResolver } from "@hookform/resolvers/zod";
import { AlertCircle, CheckCircle2, Lock, X } from "lucide-react";
import { useEffect, useMemo } from "react";
import { Controller, useForm, useWatch } from "react-hook-form";
import { Link } from "react-router";
import { z } from "zod";
import type {
  ApplicantDoctorProfile,
  CreateVerificationApplicationPayload,
  ProfessionalCategory,
  VerificationApplicationDetail,
} from "../../../../types/verification";
import { formatDashboardDate } from "../../../../utils/formatDisplay";
import { getCountriesSorted } from "../../../../utils/getCountriesSorted";
import DashboardCard from "../../../cards/DashboardCard";
import Button from "../../../ui/Button";
import DatePicker from "../../../ui/form/DatePicker";
import Input from "../../../ui/Input";
import Select from "../../../ui/Select";

const ISO_DATE_PATTERN = /^\d{4}-\d{2}-\d{2}$/;

const verificationDraftSchema = z
  .object({
    professionalCategory: z.enum(["GENERAL_PRACTITIONER", "SPECIALIST"], {
      error: "Please select a professional category",
    }),
    licenseIssuingAuthority: z
      .string()
      .trim()
      .min(1, "Issuing authority is required")
      .max(255, "Issuing authority must be 255 characters or less"),
    licenseIssuingCountry: z
      .string()
      .trim()
      .regex(/^[A-Za-z]{2}$/, "Please select an issuing country"),
    licenseIssuedOn: z
      .string()
      .regex(ISO_DATE_PATTERN, "Issue date is required"),
    licenseExpiresOn: z
      .string()
      .refine(
        (value) => value === "" || ISO_DATE_PATTERN.test(value),
        "Select a valid expiry date",
      ),
    applicantNote: z
      .string()
      .max(2000, "Applicant note must be 2000 characters or less"),
  })
  .refine(
    (values) =>
      !values.licenseExpiresOn ||
      values.licenseExpiresOn >= values.licenseIssuedOn,
    {
      message: "Expiry date cannot precede the issue date",
      path: ["licenseExpiresOn"],
    },
  );

type DraftFormValues = z.infer<typeof verificationDraftSchema>;

export interface DraftFormStateSnapshot {
  isDirty: boolean;
  isReadyForSubmit: boolean;
  category: ProfessionalCategory;
  draftPayload: CreateVerificationApplicationPayload | null;
}

export interface VerificationDraftFormProps {
  formId: string;
  application: VerificationApplicationDetail | null;
  doctorProfile: ApplicantDoctorProfile | null;
  readOnly: boolean;
  isSubmitting: boolean;
  errorMessage: string | null;
  savedMessage: string | null;
  onSubmitDraft: (payload: CreateVerificationApplicationPayload) => void;
  onFormStateChange?: (snapshot: DraftFormStateSnapshot) => void;
}

function getDefaultValues(
  application: VerificationApplicationDetail | null,
): DraftFormValues {
  return {
    professionalCategory:
      application?.summary.professionalCategory ?? "GENERAL_PRACTITIONER",
    licenseIssuingAuthority:
      application?.professionalSnapshot.licenseIssuingAuthority ?? "",
    licenseIssuingCountry:
      application?.professionalSnapshot.licenseIssuingCountry ?? "",
    licenseIssuedOn: application?.professionalSnapshot.licenseIssuedOn ?? "",
    licenseExpiresOn: application?.professionalSnapshot.licenseExpiresOn ?? "",
    applicantNote: application?.applicantNote ?? "",
  };
}

function toPayload(
  values: DraftFormValues,
): CreateVerificationApplicationPayload {
  return {
    professionalCategory: values.professionalCategory,
    licenseIssuingAuthority: values.licenseIssuingAuthority.trim(),
    licenseIssuingCountry: values.licenseIssuingCountry.toUpperCase(),
    licenseIssuedOn: values.licenseIssuedOn,
    licenseExpiresOn: values.licenseExpiresOn || null,
    applicantNote: values.applicantNote.trim() || null,
  };
}

export default function VerificationDraftForm({
  formId,
  application,
  doctorProfile,
  readOnly,
  isSubmitting,
  errorMessage,
  savedMessage,
  onSubmitDraft,
  onFormStateChange,
}: VerificationDraftFormProps) {
  "use no memo";

  const countries = useMemo(() => getCountriesSorted(), []);
  const countryNames = useMemo(
    () => new Map(countries.map((country) => [country.code, country.name])),
    [countries],
  );

  const serverDefaults = getDefaultValues(application);
  const serverSnapshotKey = JSON.stringify([
    application?.summary.applicationId ?? null,
    application?.summary.revision ?? null,
    serverDefaults,
  ]);

  const {
    register,
    control,
    handleSubmit,
    reset,
    formState: { errors, isDirty },
  } = useForm<DraftFormValues>({
    resolver: zodResolver(verificationDraftSchema),
    mode: "onChange",
    defaultValues: serverDefaults,
  });

  useEffect(() => {
    const [, , parsedDefaults] = JSON.parse(serverSnapshotKey) as [
      string | null,
      number | null,
      DraftFormValues,
    ];
    reset(parsedDefaults);
  }, [serverSnapshotKey, reset]);

  const watchedValues = useWatch({ control });
  const activeCategory: ProfessionalCategory =
    watchedValues.professionalCategory ?? serverDefaults.professionalCategory;

  const licenceNumber =
    application?.professionalSnapshot.licenceNumber ??
    doctorProfile?.licenseNumber ??
    null;
  const specialtyName =
    application?.summary.specialtyName ?? doctorProfile?.specialtyName ?? null;

  const hasRequiredProfileLicence = Boolean(
    licenceNumber && licenceNumber.trim().length > 0,
  );
  const hasRequiredSpecialistSpecialty =
    activeCategory !== "SPECIALIST" ||
    Boolean(
      (specialtyName && specialtyName.trim().length > 0) ||
      doctorProfile?.specialtyId,
    );

  const parsedCurrent = verificationDraftSchema.safeParse({
    professionalCategory: activeCategory,
    licenseIssuingAuthority: watchedValues.licenseIssuingAuthority ?? "",
    licenseIssuingCountry: watchedValues.licenseIssuingCountry ?? "",
    licenseIssuedOn: watchedValues.licenseIssuedOn ?? "",
    licenseExpiresOn: watchedValues.licenseExpiresOn ?? "",
    applicantNote: watchedValues.applicantNote ?? "",
  });

  const payloadKey = parsedCurrent.success
    ? JSON.stringify(toPayload(parsedCurrent.data))
    : "";
  const isReadyForSubmit =
    parsedCurrent.success &&
    hasRequiredProfileLicence &&
    hasRequiredSpecialistSpecialty;

  useEffect(() => {
    onFormStateChange?.({
      isDirty,
      isReadyForSubmit,
      category: activeCategory,
      draftPayload: payloadKey
        ? (JSON.parse(payloadKey) as CreateVerificationApplicationPayload)
        : null,
    });
  }, [
    isDirty,
    isReadyForSubmit,
    activeCategory,
    payloadKey,
    onFormStateChange,
  ]);

  const handleValidSubmit = (values: DraftFormValues) => {
    onSubmitDraft(toPayload(values));
  };

  return (
    <DashboardCard className="border-border space-y-5 border">
      <header className="flex flex-wrap items-center justify-between gap-3">
        <h2 className="font-heading text-ink text-lg font-bold">
          Professional information
        </h2>
        {!readOnly && (
          <Link
            to="/doctor/verify/profile"
            className="text-primary text-xs font-semibold underline-offset-4 hover:underline"
          >
            Edit in profile
          </Link>
        )}
      </header>

      {!readOnly && !hasRequiredProfileLicence && (
        <p
          role="alert"
          className="flex items-start gap-2 rounded-xl bg-amber-50 px-3.5 py-2.5 text-xs font-medium text-amber-800"
        >
          <AlertCircle
            size={15}
            aria-hidden="true"
            className="mt-0.5 shrink-0"
          />
          <span>
            A medical license number is required in your profile before creating
            or submitting a verification application. Use Edit in profile to add
            it.
          </span>
        </p>
      )}

      {!readOnly && !hasRequiredSpecialistSpecialty && (
        <p
          role="alert"
          className="flex items-start gap-2 rounded-xl bg-amber-50 px-3.5 py-2.5 text-xs font-medium text-amber-800"
        >
          <AlertCircle
            size={15}
            aria-hidden="true"
            className="mt-0.5 shrink-0"
          />
          <span>
            Specialist applications require a declared specialty in your doctor
            profile.
          </span>
        </p>
      )}

      {readOnly && application ? (
        <dl className="grid grid-cols-1 gap-4 text-sm sm:grid-cols-2">
          <span>
            <dt className="text-ink/50 text-xs font-medium">
              Professional category
            </dt>
            <dd className="text-ink mt-0.5 font-semibold">
              {application.summary.professionalCategory === "SPECIALIST"
                ? "Specialist"
                : "General Practitioner"}
            </dd>
          </span>
          <span>
            <dt className="text-ink/50 text-xs font-medium">Licence number</dt>
            <dd className="text-ink mt-0.5 font-semibold">
              {licenceNumber ?? "-"}
            </dd>
          </span>
          <span>
            <dt className="text-ink/50 text-xs font-medium">Specialty</dt>
            <dd className="text-ink mt-0.5 font-semibold">
              {specialtyName ?? "General Medicine"}
            </dd>
          </span>
          <span>
            <dt className="text-ink/50 text-xs font-medium">
              Issuing authority
            </dt>
            <dd className="text-ink mt-0.5 font-semibold">
              {application.professionalSnapshot.licenseIssuingAuthority ?? "-"}
            </dd>
          </span>
          <span>
            <dt className="text-ink/50 text-xs font-medium">Issuing country</dt>
            <dd className="text-ink mt-0.5 font-semibold">
              {application.professionalSnapshot.licenseIssuingCountry
                ? `${countryNames.get(application.professionalSnapshot.licenseIssuingCountry) ?? application.professionalSnapshot.licenseIssuingCountry} (${application.professionalSnapshot.licenseIssuingCountry})`
                : "-"}
            </dd>
          </span>
          <span>
            <dt className="text-ink/50 text-xs font-medium">Issue date</dt>
            <dd className="text-ink mt-0.5 font-semibold">
              {application.professionalSnapshot.licenseIssuedOn ? (
                <time
                  dateTime={application.professionalSnapshot.licenseIssuedOn}
                >
                  {formatDashboardDate(
                    application.professionalSnapshot.licenseIssuedOn,
                  )}
                </time>
              ) : (
                "-"
              )}
            </dd>
          </span>
          <span>
            <dt className="text-ink/50 text-xs font-medium">Expiry date</dt>
            <dd className="text-ink mt-0.5 font-semibold">
              {application.professionalSnapshot.licenseExpiresOn ? (
                <time
                  dateTime={application.professionalSnapshot.licenseExpiresOn}
                >
                  {formatDashboardDate(
                    application.professionalSnapshot.licenseExpiresOn,
                  )}
                </time>
              ) : (
                "No expiry date"
              )}
            </dd>
          </span>
          {application.applicantNote && (
            <span className="sm:col-span-2">
              <dt className="text-ink/50 text-xs font-medium">
                Applicant note
              </dt>
              <dd className="text-ink/80 mt-1 whitespace-pre-wrap">
                {application.applicantNote}
              </dd>
            </span>
          )}
        </dl>
      ) : (
        <form
          id={formId}
          onSubmit={handleSubmit(handleValidSubmit)}
          className="space-y-4"
          noValidate
        >
          <Select
            label="Professional category"
            isProfileSettingForm
            disabled={isSubmitting}
            error={errors.professionalCategory?.message}
            {...register("professionalCategory")}
          >
            <option value="GENERAL_PRACTITIONER">General Practitioner</option>
            <option value="SPECIALIST">Specialist</option>
          </Select>

          <section className="space-y-1.5">
            <span className="text-ink/70 block text-xs font-semibold">
              Licence number
            </span>
            <p className="border-border bg-canvas text-ink/75 flex items-center justify-between rounded-xl border px-3.5 py-2.5 text-sm font-medium">
              <span>{licenceNumber ?? "Not configured in profile"}</span>
              <Lock size={14} aria-hidden="true" className="text-ink/45" />
            </p>
          </section>

          <section className="space-y-1.5">
            <span className="text-ink/70 block text-xs font-semibold">
              Specialty
            </span>
            <p className="border-border bg-canvas text-ink/75 flex items-center justify-between rounded-xl border px-3.5 py-2.5 text-sm font-medium">
              <span>{specialtyName ?? "Not configured in profile"}</span>
              <Lock size={14} aria-hidden="true" className="text-ink/45" />
            </p>
          </section>

          <section className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <Input
              label="Issuing authority"
              isProfileSettingForm
              maxLength={255}
              disabled={isSubmitting}
              placeholder="Medical Council"
              error={errors.licenseIssuingAuthority?.message}
              {...register("licenseIssuingAuthority")}
            />

            <Select
              label="Issuing country"
              isProfileSettingForm
              disabled={isSubmitting}
              error={errors.licenseIssuingCountry?.message}
              {...register("licenseIssuingCountry")}
            >
              <option value="">Select country</option>
              {countries.map((country) => (
                <option key={country.code} value={country.code}>
                  {country.name}
                </option>
              ))}
            </Select>
          </section>

          <section className="grid grid-cols-1 items-start gap-4 sm:grid-cols-2">
            <Controller
              control={control}
              name="licenseIssuedOn"
              render={({ field }) => (
                <DatePicker
                  label="Issue date"
                  value={field.value}
                  onChange={field.onChange}
                  onBlur={field.onBlur}
                  error={errors.licenseIssuedOn?.message}
                  toDate={new Date()}
                />
              )}
            />

            <Controller
              control={control}
              name="licenseExpiresOn"
              render={({ field }) => (
                <section className="space-y-1.5">
                  <DatePicker
                    label="Expiry date (optional)"
                    value={field.value}
                    onChange={field.onChange}
                    onBlur={field.onBlur}
                    error={errors.licenseExpiresOn?.message}
                  />
                  {field.value && !isSubmitting && (
                    <Button
                      type="button"
                      variant="ghost"
                      size="xs"
                      onClick={() => field.onChange("")}
                      className="text-ink/60 gap-1 px-1"
                    >
                      <X size={12} aria-hidden="true" />
                      Clear date
                    </Button>
                  )}
                </section>
              )}
            />
          </section>

          <section className="space-y-1.5">
            <label
              htmlFor="verification-applicant-note"
              className="text-ink/70 block text-xs font-semibold"
            >
              Applicant note (optional)
            </label>
            <textarea
              id="verification-applicant-note"
              rows={3}
              maxLength={2000}
              disabled={isSubmitting}
              placeholder="Optional context for the administrator reviewing your credentials..."
              className="border-border bg-canvas text-ink placeholder:text-ink/40 focus:border-primary w-full rounded-xl border px-3.5 py-2.5 text-sm focus:outline-none disabled:opacity-60"
              {...register("applicantNote")}
            />
            {errors.applicantNote?.message && (
              <p role="alert" className="text-xs font-medium text-red-600">
                {errors.applicantNote.message}
              </p>
            )}
          </section>

          {errorMessage && (
            <p
              role="alert"
              className="bg-status-severe-bg text-status-severe-text flex items-start gap-2 rounded-xl px-3.5 py-2.5 text-xs font-medium"
            >
              <AlertCircle
                size={15}
                aria-hidden="true"
                className="mt-0.5 shrink-0"
              />
              <span>{errorMessage}</span>
            </p>
          )}

          {savedMessage && (
            <p
              role="status"
              className="bg-status-active-bg text-status-active-text flex items-center gap-2 rounded-xl px-3.5 py-2.5 text-xs font-medium"
            >
              <CheckCircle2 size={15} aria-hidden="true" className="shrink-0" />
              <span>{savedMessage}</span>
            </p>
          )}
        </form>
      )}
    </DashboardCard>
  );
}
