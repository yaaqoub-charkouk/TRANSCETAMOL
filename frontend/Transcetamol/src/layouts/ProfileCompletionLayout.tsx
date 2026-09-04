import { Loader } from "lucide-react";
import { useAuth } from "../context/AuthContext";
import { ROLES } from "../types";
import PatientProfileForm from "../forms/PatientProfileForm";
// import DoctorProfileForm from "../forms/DoctorProfileForm";
// import SecretaryProfileForm from "../forms/SecretaryProfileForm";

export default function ProfileCompletionLayout() {
  const { role, isLoading } = useAuth();
  if (isLoading) return <Loader />;
  const activeRole = role?.toUpperCase() || "PATIENT";
  // REMOVE IT WHEN THE PROTECTED ROUTE IS READY!
  // if (!user) return <Loader />;
  return (
    <>
      <div className="bg-canvas flex min-h-screen items-center justify-center p-6">
        <section className="w-full max-w-3xl rounded-3xl bg-white p-8 shadow-sm sm:p-10">
          <article className="border-border mb-8 border-b pb-6">
            <h1 className="font-heading text-ink text-2xl font-bold">
              Complete your profile
            </h1>
            <p className="text-ink/60 mt-2 text-sm">
              We need a few more details to finalize your{" "}
              <span className="font-bold lowercase">{activeRole}</span> account
              before you can access all the features.
            </p>
          </article>
          <div className="mt-4">
            {/* {role === ROLES.DOCTOR && <DoctorProfileForm />} */}
            {<PatientProfileForm />}
            {/* {role === ROLES.SECRETARY && <SecretaryProfileForm />} */}
          </div>
        </section>
      </div>
    </>
  );
}
