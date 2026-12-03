import { ArrowLeft } from "lucide-react";
import { Link, useLocation, useParams } from "react-router";
import DashboardCard from "../components/cards/DashboardCard";
import DoctorAvatar from "../components/cards/DoctorAvatar";
import DoctorPracticeDetails from "../components/cards/DoctorPracticeDetails";
import Avatar from "../components/ui/Avatar";
import Button from "../components/ui/Button";
import { useAuth } from "../context/AuthContext";
import { useDoctorProfile } from "../hooks/usePatient";
import { ApiError } from "../services/api";
import { ROLES } from "../types";

export default function DoctorProfile() {
  const { doctorId } = useParams();
  const { state } = useLocation();
  const { isAuthenticated, isMockAuth, role } = useAuth();
  const query = useDoctorProfile(doctorId);
  const doctor = query.data;
  const tab = state?.careTeamTab;
  const fromTeam =
    isAuthenticated &&
    role === ROLES.PATIENT &&
    (tab === "past" || tab === "current");
  const missing = query.error instanceof ApiError && query.error.status === 404;

  // Todo: check if the fileservice can fetch the picture without authentication for users that are not logged in
  return (
    <main className="text-ink mx-auto max-w-3xl space-y-6 px-4 py-8 sm:px-6 sm:py-12">
      <Link
        to={fromTeam ? `/patient/my-doctors?tab=${tab}` : "/"}
        className="text-primary inline-flex items-center gap-2 font-semibold hover:underline"
      >
        <ArrowLeft size={16} aria-hidden="true" />
        {fromTeam ? "Back to My Doctors" : "Home"}
      </Link>
      {doctor ? (
        <>
          <DashboardCard className="flex items-center gap-4">
            {isAuthenticated && !isMockAuth ? (
              <DoctorAvatar doctor={doctor} />
            ) : (
              <Avatar
                firstName={doctor.firstName}
                lastName={doctor.lastName}
                className="h-12 w-12"
              />
            )}
            <header className="min-w-0">
              <h1 className="font-heading text-3xl font-bold wrap-break-word">
                Dr. {doctor.firstName} {doctor.lastName}
              </h1>
              <p className="text-gray-600">{doctor.specialtyName}</p>
            </header>
          </DashboardCard>
          {doctor.biography && (
            <DashboardCard className="space-y-3">
              <h2 className="font-heading text-xl font-semibold">
                About the doctor
              </h2>
              <p className="wrap-break-word whitespace-pre-line">
                {doctor.biography}
              </p>
            </DashboardCard>
          )}
          {(doctor.consultationMode ||
            doctor.officeAddress ||
            doctor.yearsExperience != null) && (
            <DashboardCard className="space-y-3">
              <h2 className="font-heading text-xl font-semibold">
                Practice details
              </h2>
              <DoctorPracticeDetails doctor={doctor} />
            </DashboardCard>
          )}
        </>
      ) : (
        <DashboardCard>
          {query.isError ? (
            <>
              <h1 role="alert" className="font-heading text-xl font-semibold">
                {missing
                  ? "Doctor profile not found"
                  : "Couldn’t load this doctor’s profile."}
              </h1>
              {!missing && (
                <Button
                  className="mt-4"
                  variant="outline"
                  size="sm"
                  onClick={() => query.refetch()}
                >
                  Try again
                </Button>
              )}
            </>
          ) : (
            <p role="status">Loading doctor profile…</p>
          )}
        </DashboardCard>
      )}
    </main>
  );
}
