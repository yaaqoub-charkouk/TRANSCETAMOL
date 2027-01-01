import { PlayCircle, Ghost } from "lucide-react";
import NavBar from "../components/navigation/NavBar";
import PublicNavbar from "../components/navigation/PublicNavbar";
import Button from "../components/ui/Button";
import { useAuth } from "../context/AuthContext";
import { doctorSidebarSections } from "../features/doctor/doctorNav";
import { patientSidebarSections } from "../features/patient/PatientNav";
import { ROLES } from "../types";
import type { NavSection } from "../types/nav";
import { Link } from "react-router";

export default function NotFound() {
  const { isAuthenticated, role } = useAuth();
  const demo: NavSection[] = [
    {
      title: "Demo",
      links: [
        { label: "Dashboard", href: "/doctor/dashboard", icon: PlayCircle },
      ],
    },
  ];
  const section: NavSection[] | undefined =
    role === ROLES.PATIENT
      ? patientSidebarSections
      : role === ROLES.DOCTOR
        ? doctorSidebarSections
        : role === ROLES.DOCTOR_APPLICANT
          ? undefined
          : demo;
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
          <div className="bg-primary/10 text-primary flex h-24 w-24 items-center justify-center rounded-full">
            <Ghost size={48} className="animate-[bounce_2s_infinite]" />
          </div>

          <div className="space-y-3">
            <h1 className="text-primary font-heading text-4xl font-bold">
              404
            </h1>
            <h2 className="text-ink text-2xl font-semibold">Page Not Found</h2>
            <p className="text-ink/60 text-lg leading-relaxed">
              Oops! It looks like you took a wrong turn. The page you're looking
              for doesn't exist or has been moved.
            </p>
          </div>

          <div className="mt-4 flex gap-4">
            <Button
              variant="outline"
              size="lg"
              className="hover:scale-105"
              onClick={() => window.history.back()}
            >
              Go Back
            </Button>
            <Button variant="primary" size="lg" className="hover:scale-105">
              <Link to="/">Take Me Home</Link>
            </Button>
          </div>
        </div>
      </div>
    </>
  );
}
