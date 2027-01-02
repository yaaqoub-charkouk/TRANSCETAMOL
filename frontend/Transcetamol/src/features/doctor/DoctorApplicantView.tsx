import type { ReactNode } from "react";
import { Outlet } from "react-router";
import NavBar from "../../components/navigation/NavBar";
import { ROLES } from "../../types";

export default function DoctorApplicantView({
  children,
}: {
  children?: ReactNode;
}) {
  return (
    <div className="bg-canvas flex min-h-screen flex-col">
      <NavBar role={ROLES.DOCTOR_APPLICANT} hideSearchBar />
      <main className="mx-auto w-full max-w-5xl flex-1 p-6 lg:p-8">
        {children ?? <Outlet />}
      </main>
    </div>
  );
}
