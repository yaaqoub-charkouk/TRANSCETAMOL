import { formatLabel } from "../utils/formatDisplay";
import { CheckIcon, Loader } from "lucide-react";
import { useAuth } from "../context/AuthContext";
import { ROLES } from "../types";
import { useState } from "react";
import BasicProfileForm, {
  type UserProfileInput,
} from "../forms/BasicProfileForm";
import Button from "../components/ui/Button";
import PatientProfileForm from "../forms/PatientProfileForm";
import { Gender, PreferredLanguage } from "../types";
import NavBar from "../components/navigation/NavBar";
import type { PatientProfileInput } from "../forms/utils/PatientProfileSchema";
import type { DoctorProfileInput } from "../forms/utils/DoctorProfileSchema";
import DoctorProfileForm from "../forms/DoctorProfileForm";

export default function ProfileCompletionLayout() {
  const { role, isLoading } = useAuth();
  const [currentStep, setCurrenStep] = useState(1);
  const [basicFormData, setBasicFormData] = useState<UserProfileInput>({
    gender: Gender.MALE,
    dateOfBirth: "",
    addressLine: "",
    phoneNumber: "",
    city: "",
    postalCode: "",
    country: "",
    preferredLanguage: PreferredLanguage.EN,
    timezone: Intl.DateTimeFormat().resolvedOptions().timeZone,
    profilePicture: undefined,
  });
  const [patientFormData, setPatientFormData] = useState<
    Partial<PatientProfileInput>
  >({});
  const [doctorFormData, setDoctorFormData] = useState<
    Partial<DoctorProfileInput>
  >({});
  const [isSubmitting, setIsSubmitting] = useState<boolean>(false);
  const [isPhoneVerified, setIsPhoneVerified] = useState(false);

  const handleStepOneComplete = (formData: UserProfileInput) => {
    setBasicFormData(formData);
    setCurrenStep(2);
  };

  if (isLoading) return <Loader />;
  const isDoctorRole = role === ROLES.DOCTOR || role === ROLES.DOCTOR_APPLICANT;
  const activeRole = isDoctorRole ? "DOCTOR" : role?.toUpperCase() || "DOCTOR";
  // REMOVE IT WHEN THE PROTECTED ROUTE IS READY!
  // if (!user) return <Loader />;
  return (
    <>
      <NavBar role={role} hideSearchBar={true} />
      <div className="bg-canvas flex min-h-screen items-center justify-center p-6">
        <section className="w-full max-w-3xl rounded-3xl bg-white p-8 shadow-sm sm:p-10">
          <article className="mb-6">
            <h1 className="font-heading text-ink text-2xl font-bold">
              Complete your profile
            </h1>
            <p className="text-ink/60 mt-2 text-sm">
              We need a few more details to finalize your{" "}
              <span className="font-bold lowercase">{activeRole}</span> account
              before you can access all the features.
            </p>
          </article>
          <article className="border-border mb-8 flex flex-col items-center border-b pb-6">
            <div className="flex w-full max-w-sm items-center">
              <div className="flex flex-col items-center">
                <div
                  className={`flex h-8 w-8 items-center justify-center rounded-full text-sm font-bold transition-colors ${currentStep >= 1 ? "bg-primary text-white" : "bg-gray-100 text-gray-400"} `}
                >
                  {currentStep > 1 ? <CheckIcon className="h-5 w-5" /> : "1"}
                </div>
                <span className="text-ink mt-2 text-xs font-medium">
                  Basic info
                </span>
              </div>
              <div
                className={`text-ink mx-4 h-1 flex-1 rounded-full transition-colors ${currentStep === 2 ? "bg-primary" : "bg-gray-100"}`}
              />
              <div className="flex flex-col items-center">
                <div
                  className={`flex h-8 w-8 items-center justify-center rounded-full text-sm font-bold transition-colors ${currentStep === 2 ? "bg-primary text-white" : "bg-gray-100 text-gray-400"}`}
                >
                  2
                </div>
                <span className="text-ink mt-2 text-xs font-medium">
                  {formatLabel(activeRole)} Details
                </span>
              </div>
            </div>
          </article>
          <div className="mt-4 min-h-75">
            {currentStep === 1 && (
              <BasicProfileForm
                id="profile-form-step-1"
                basicData={basicFormData}
                onNext={handleStepOneComplete}
                isPhoneVerified={isPhoneVerified}
                onPhoneVerified={(verifiedPhoneNumber) => {
                  setBasicFormData((prev) => ({
                    ...prev,
                    phoneNumber: verifiedPhoneNumber,
                  }));
                  setIsPhoneVerified(true);
                }}
              />
            )}
            {currentStep === 2 && role === ROLES.PATIENT && (
              <PatientProfileForm
                id="profile-form-step-2"
                basicData={basicFormData}
                patientData={patientFormData}
                onSave={setPatientFormData}
                setIsSubmitting={setIsSubmitting}
              />
            )}
            {currentStep === 2 && isDoctorRole && (
              <DoctorProfileForm
                id="profile-form-step-2"
                basicData={basicFormData}
                doctorData={doctorFormData}
                onSave={setDoctorFormData}
                setIsSubmitting={setIsSubmitting}
              />
            )}

            {/* {currenStep === 2 && role === ROLES.SECRETARY && <SecretaryProfileForm basicData={basicFormData} setIsSubmitting={setIsSubmitting} />} */}
          </div>
          <div className="border-border mt-2 flex items-center justify-between border-t pt-4">
            {currentStep === 2 ? (
              <Button
                type="button"
                variant="outline"
                onClick={() => {
                  setCurrenStep(1);
                }}
                disabled={isSubmitting}
              >
                Back
              </Button>
            ) : (
              <div />
            )}
            <Button
              type="submit"
              variant="primary"
              form={`profile-form-step-${currentStep}`}
              disabled={isSubmitting}
            >
              {isSubmitting
                ? "Saving..."
                : currentStep === 1
                  ? "Next"
                  : "Complete Profile"}
            </Button>
          </div>
        </section>
      </div>
    </>
  );
}
