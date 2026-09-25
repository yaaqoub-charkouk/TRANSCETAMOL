import type React from "react";
import { useAuth } from "../context/AuthContext";
import { useCurrentUser } from "../hooks/useUser";
import UserProfileForm from "../forms/UserProfilePageForm";
import Loader from "../components/ui/Loader";
import { RefreshCcw, UserRound } from "lucide-react";
import Button from "../components/ui/Button";
import { useNavigate } from "react-router";

export default function ProfilePage() {
  const { role, isAuthenticated, isMockAuth } = useAuth();
  const navigate = useNavigate();

  const {
    data: profile,
    isLoading,
    isError,
    refetch,
  } = useCurrentUser({
    enabled: isAuthenticated && !isMockAuth,
  });

  if (isLoading) return <Loader />;

  if (!profile) {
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
            <RefreshCcw className="mr-2 h-4 w-4" />
            Retry
          </Button>
          <Button
            variant="secondary"
            size="lg"
            onClick={() => navigate(`/${role?.toLowerCase()}/dashboard`)}
          >
            Go to Dashboard
          </Button>
        </div>
      </div>
    );
  }
  // eslint-disable-next-line no-unassigned-vars
  let content: React.ReactNode;
  switch (role) {
    case "PATIENT":
    // content = <ProfilePatientForm />;
    // break;
    // case "DOCTOR":
    //   content = <ProfileDoctorForm />;
    //   break;
    // case "SECRETARY":
    //   content = <ProfileSecretaryForm />;
    //   break;
    // case "ADMIN":
    //   content = <ProfileADMinForm />;
    //   break;
  }
  // const { data: user } = useCurrentUser({
  //   enabled: isAuthenticated && !isMockAuth,
  // });
  // console.log("User use current ", user);
  return (
    <div className="flex flex-col gap-3 lg:items-center">
      <UserProfileForm profile={profile} />
      <div>{content}</div>
    </div>
  );
}
