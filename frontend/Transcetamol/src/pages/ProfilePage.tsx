import type React from "react";
import { useAuth } from "../context/AuthContext";
import { useCurrentUser } from "../hooks/useUser";
import UserProfileForm from "../forms/UserProfilePageForm";
import AccountSettingsForm from "../forms/AccountSettingsForm";
import Loader from "../components/ui/Loader";
import { RefreshCcw, UserRound } from "lucide-react";
import Button from "../components/ui/Button";
import { useNavigate } from "react-router";
import PatientProfileSettingsForm from "../forms/accountSettingsForms/PatientProfileSettingsForm";
import { secureFetch } from "../services/api";
import { getRoleHomePath, ROLES, type Doctor, type Patient } from "../types";
import DoctorProfileSettingsForm from "../forms/accountSettingsForms/DoctorProfileSettingsForm";
import { useQuery } from "@tanstack/react-query";

export default function ProfilePage() {
  const { role, user, isAuthenticated, isMockAuth } = useAuth();
  const navigate = useNavigate();

  const {
    data: fetchedProfile,
    isLoading,
    isError,
    refetch,
  } = useCurrentUser({
    enabled: isAuthenticated && !isMockAuth,
  });

  const profile = isMockAuth ? user : fetchedProfile;
  const mockPatient: Patient | null =
    isMockAuth && user
      ? {
          ...user,
          bloodType: "UNKNOWN" as Patient["bloodType"],
          emergencyContactName: "ABAS",
          emergencyContactPhone: "0555555555",
          emergencyContactRelationship:
            "OTHER" as Patient["emergencyContactRelationship"],
        }
      : null;

  const roleProfileSegment =
    role === ROLES.DOCTOR_APPLICANT ? "doctor" : role?.toLowerCase();

  const { data: roleProfile, isLoading: isRoleProfileLoading } = useQuery({
    queryKey: ["roleProfile", role, profile?.id],
    queryFn: () =>
      secureFetch(`/user/${roleProfileSegment}s/me`) as Promise<
        Patient | Doctor
      >,
    enabled: !isMockAuth && !!profile?.id && !!roleProfileSegment,
  });

  const resolvedRoleProfile: Patient | Doctor | null = isMockAuth
    ? mockPatient
    : (roleProfile ?? null);

  if (isLoading && !isMockAuth) return <Loader />;

  if (isError) {
    return (
      <div className="flex h-140 flex-col items-center justify-center gap-12">
        <div className="rounded-full border-2 border-red-500 p-3">
          <UserRound className="h-40 w-40 stroke-1 text-red-500" />
        </div>
        <h1 className="font-heading text-2xl font-semibold text-red-500">
          No Profile Found
        </h1>
        <div className="flex items-center justify-center gap-3">
          <Button variant="primary" size="lg" onClick={() => refetch()}>
            <RefreshCcw className="me-2 h-4 w-4" />
            Retry
          </Button>
          <Button
            variant="secondary"
            size="lg"
            onClick={() => navigate(role ? getRoleHomePath(role) : "/")}
          >
            {role === ROLES.DOCTOR_APPLICANT
              ? "Go to Verification"
              : "Go to Dashboard"}
          </Button>
        </div>
      </div>
    );
  }

  if (!profile) return <Loader />;

  let roleContent: React.ReactNode = null;
  if (isRoleProfileLoading && !isMockAuth) {
    roleContent = <Loader />;
  } else {
    switch (role) {
      case "PATIENT":
        roleContent = (
          <PatientProfileSettingsForm
            profile={resolvedRoleProfile as Patient | null}
          />
        );
        break;
      case ROLES.DOCTOR:
      case ROLES.DOCTOR_APPLICANT:
        roleContent = (
          <DoctorProfileSettingsForm
            profile={resolvedRoleProfile as Doctor | null}
          />
        );
        break;
      // case "SECRETARY":
      //   roleContent = <SecretaryProfileForm profile={resolvedRoleProfile as Secretary | null} />;
      //   break;
    }
  }

  return (
    <section className="mx-auto flex w-full max-w-4xl flex-col gap-6">
      <header className="space-y-2">
        <h1 className="font-heading text-ink text-3xl font-bold md:text-4xl">
          My Profile
        </h1>
        <p className="text-ink/60 text-sm md:text-base">
          Manage your personal details, account security, and profile.
        </p>
      </header>

      <UserProfileForm profile={profile} />

      <AccountSettingsForm profile={profile} />

      {roleContent}
    </section>
  );
}
