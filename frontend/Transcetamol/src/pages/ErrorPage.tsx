import NavBar from "../components/navigation/NavBar";
import PublicNavbar from "../components/navigation/PublicNavbar";
import Button from "../components/ui/Button";
import { useContext } from "react";
import { AuthContext } from "../context/AuthContext";
import { doctorSidebarSections } from "../features/doctor/doctorNav";
import { patientSidebarSections } from "../features/patient/PatientNav";
import { ROLES } from "../types";
import type { NavSection } from "../types/nav";
import { Link, useRouteError } from "react-router";
import { AlertTriangle } from "lucide-react";

export default function ErrorPage() {
  const auth = useContext(AuthContext);
  const isAuthenticated = auth?.isAuthenticated ?? false;
  const role = auth?.role ?? null;
  const error = useRouteError() as unknown as { message: string };

  const section: NavSection[] | undefined =
    role === ROLES.PATIENT
      ? patientSidebarSections
      : role === ROLES.DOCTOR
        ? doctorSidebarSections
        : undefined;
  //   : role === ROLES.SECRETARY ? secretarySidebarSections : adminSidebarSection; //TODO: uncomment when the admin and secretary are implemented
  return (
    <>
      {isAuthenticated ? (
        <NavBar role={role} sections={section} />
      ) : (
        <PublicNavbar />
      )}
      <div className="bg-canvas flex min-h-screen flex-col items-center justify-center p-6">
        <div className="border-border flex max-w-lg flex-col items-center gap-6 rounded-3xl bg-white p-12 text-center shadow-sm">
          <div className="flex h-24 w-24 items-center justify-center rounded-full bg-red-50 text-red-500">
            <AlertTriangle size={48} className="animate-[pulse_2s_infinite]" />
          </div>

          <div className="space-y-3">
            <h1 className="font-heading text-3xl font-bold text-red-600">
              Something went wrong!
            </h1>
            <p className="text-ink/60 text-lg leading-relaxed">
              An unexpected error occurred while loading this page.
              {error?.message && (
                <span className="mt-2 block rounded-lg bg-red-50 p-3 text-sm text-red-500">
                  {error.message}
                </span>
              )}
            </p>
          </div>

          <div className="mt-4 flex gap-4">
            <Button
              variant="outline"
              size="lg"
              className="hover:scale-105"
              onClick={() => window.location.reload()}
            >
              Try Again
            </Button>
            <Button variant="primary" size="lg" className="hover:scale-105">
              <Link to="/">Go Home</Link>
            </Button>
          </div>
        </div>
      </div>
    </>
  );
}
