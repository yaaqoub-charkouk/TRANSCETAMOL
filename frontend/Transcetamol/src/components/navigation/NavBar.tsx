import { useState } from "react";
import { Link, NavLink, useNavigate } from "react-router";
import logo from "../../assets/svg/logo.svg";
import menuIcon from "../../assets/svg/menu.svg";
import closeIcon from "../../assets/svg/close.svg";
import { BellIcon, LogOut } from "lucide-react";
import { SearchBar } from "../ui/SearchBar.tsx";
import SearchAutocomplete from "../ui/SearchAutocomplete.tsx";
import DoctorAvatar from "../cards/DoctorAvatar.tsx";
import PersonAvatar from "../features/appointments/PersonAvatar.tsx";
import Avatar from "../ui/Avatar.tsx";
import AdminAvatar from "../../pages/admin/AdminAvatar.tsx";
import type { Role, User } from "../../types/index.ts";
import type { NavSection } from "../../types/nav.ts";
import type {
  DoctorPatientResponse,
  DoctorPublicResponse,
} from "../../types/medical.ts";
import type { DoctorPatientsPage } from "../../hooks/useDoctorPatients.ts";
import type { Page } from "../../hooks/usePagination.ts";
import { useCurrentUser } from "../../hooks/useUser.ts";
import Button from "../ui/Button.tsx";
import { useAuth } from "../../context/AuthContext.ts";
import { ROLES } from "../../types/index.ts";
import { useProfilePicture } from "../../hooks/useProfilePicture.ts";
import { formatFullName } from "../../utils/formatDisplay.ts";

interface ProfileContent {
  id: string;
  label: string;
  url: string;
}

function ProfileMenuLinks({
  profileContent,
  onNavigate,
  onLogout,
  linkHoverClass = "hover:bg-gray-50",
}: {
  profileContent: ProfileContent[];
  onNavigate: () => void;
  onLogout: () => void;
  linkHoverClass?: string;
}) {
  return (
    <>
      <ul className="flex flex-col gap-1">
        {profileContent.map((pr) => (
          <li key={pr.id}>
            <NavLink
              to={pr.url}
              className={`text-ink hover:text-primary block rounded-lg px-3 py-2 text-sm font-semibold transition-colors ${linkHoverClass}`}
              onClick={onNavigate}
            >
              {pr.label}
            </NavLink>
          </li>
        ))}
      </ul>
      <div className="gap-2 border-t border-gray-100 pt-2">
        <Button
          variant="ghost"
          className="text-ink w-full justify-start gap-2 text-sm font-semibold transition-colors hover:bg-red-50 hover:text-red-600"
          size="sm"
          onClick={onLogout}
        >
          <LogOut size={15} aria-hidden="true" />
          Logout
        </Button>
      </div>
    </>
  );
}

export default function NavBar({
  role,
  sections,
  hideSearchBar = false,
}: {
  role: Role | null;
  sections?: NavSection[] | undefined;
  hideSearchBar?: boolean;
}): React.ReactElement {
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const setFalse = () => setMobileMenuOpen(false);
  const [profileOpen, setProfileOpen] = useState<boolean>(false);
  const [mobileProfileOpen, setMobileProfileOpen] = useState(false);
  const navigate = useNavigate();
  const {
    user: authUser,
    isMockAuth,
    logout,
    role: authRole,
    setMockRole,
  } = useAuth();
  const { data: dbUser } = useCurrentUser({ enabled: !isMockAuth });
  const isDoctorApplicant =
    role === ROLES.DOCTOR_APPLICANT || authRole === ROLES.DOCTOR_APPLICANT;
  const shouldHideSearchBar = hideSearchBar || isDoctorApplicant;
  const formattedRole = role?.replaceAll("_", " ").toLowerCase();

  const profileContent: ProfileContent[] = [
    {
      id: "Profile",
      label: authRole === ROLES.ADMIN ? "Dashboard" : "Profile",
      url:
        authRole === ROLES.ADMIN
          ? "/admin/dashboard"
          : isDoctorApplicant
            ? "/doctor/verify/profile"
            : `/${authRole?.toLowerCase()}/profile`,
    },
  ];
  const switchMockRole = (nextRole: Role) => {
    setMockRole?.(nextRole);
    navigate(`/${nextRole.toLowerCase()}/dashboard`);
  };

  // Prefer dbUser for extra fields like profile_picture_id
  const user = dbUser || authUser;
  let placeHolder = "";
  switch (role) {
    case "PATIENT":
      placeHolder = "Search for a doctor...";
      break;
    case "DOCTOR":
      placeHolder = "Search for patients...";
      break;
    case "SECRETARY":
      placeHolder = "Search for patients, prescriptions, etc...";
      break;
    case "ADMIN":
      placeHolder = "Search users...";
      break;
  }
  const { data: pictureSrc } = useProfilePicture(user?.profilePictureId);

  function renderNavSearch(inputClassName = "") {
    if (role === ROLES.PATIENT) {
      return (
        <SearchAutocomplete<DoctorPublicResponse>
          endpoint="/user/doctors/search"
          placeholder={placeHolder}
          variant="navbar"
          className="w-full lg:w-72"
          inputClassName={inputClassName}
          getOptionKey={(doctor) => doctor.userId}
          renderOption={(doctor) => (
            <div className="flex min-w-0 cursor-pointer items-center gap-3">
              <DoctorAvatar doctor={doctor} />
              <div className="min-w-0">
                <p className="text-ink truncate text-sm font-semibold">
                  Dr. {doctor.firstName} {doctor.lastName}
                </p>
                <p className="text-ink/60 truncate text-xs">
                  {doctor.specialtyName}
                </p>
              </div>
            </div>
          )}
          onSelect={(doctor) => {
            setFalse();
            navigate(`/doctors/${doctor.userId}`);
          }}
          onSubmit={(query) => {
            setFalse();
            navigate(
              query
                ? `/patient/search?name=${encodeURIComponent(query)}`
                : "/patient/search",
            );
          }}
        />
      );
    }
    if (role === ROLES.DOCTOR) {
      return (
        <SearchAutocomplete<DoctorPatientResponse>
          endpoint="/user/doctors/me/patients?status=ACTIVE&size=5"
          paramName="search"
          authenticated
          placeholder={placeHolder}
          variant="navbar"
          className="w-full lg:w-72"
          inputClassName={inputClassName}
          extractItems={(data) =>
            (data as DoctorPatientsPage | undefined)?.content ?? []
          }
          getOptionKey={(patient) => patient.patientId}
          renderOption={(patient) => {
            const fullName =
              `${patient.patientFirstName ?? ""} ${patient.patientLastName ?? ""}`.trim() ||
              "Unnamed patient";
            return (
              <span className="flex min-w-0 cursor-pointer items-center gap-3">
                <PersonAvatar
                  profilePictureId={patient.patientProfilePictureId}
                  firstName={patient.patientFirstName}
                  lastName={patient.patientLastName}
                  alt={fullName}
                  className="h-9 w-9 text-xs"
                />
                <span className="min-w-0">
                  <span className="text-ink block truncate text-sm font-semibold">
                    {fullName}
                  </span>
                  <span className="text-ink/60 block truncate text-xs">
                    {patient.primaryDoctor
                      ? "Primary doctor"
                      : "Active patient"}
                  </span>
                </span>
              </span>
            );
          }}
          onSelect={(patient) => {
            setFalse();
            navigate(`/doctor/patients/${patient.patientId}/folder`);
          }}
          onSubmit={(query) => {
            setFalse();
            navigate(
              query
                ? `/doctor/patients?search=${encodeURIComponent(query)}`
                : "/doctor/patients",
            );
          }}
        />
      );
    }
    if (role === ROLES.ADMIN) {
      return (
        <SearchAutocomplete<User>
          endpoint="/user/admin/users?size=5"
          paramName="q"
          authenticated
          placeholder={placeHolder}
          variant="navbar"
          className="w-full lg:w-72"
          inputClassName={inputClassName}
          extractItems={(data) =>
            (data as Page<User> | undefined)?.content ?? []
          }
          getOptionKey={(item) => item.id}
          renderOption={(item) => {
            const fullName = formatFullName(
              item.firstName,
              item.lastName,
              "Unnamed user",
            );
            return (
              <span className="flex min-w-0 cursor-pointer items-center gap-3">
                <AdminAvatar
                  userId={item.id}
                  name={formatFullName(item.firstName, item.lastName, "")}
                  className="h-9 w-9 text-xs"
                />
                <span className="min-w-0">
                  <span className="text-ink block truncate text-sm font-semibold">
                    {fullName}
                  </span>
                  <span className="text-ink/60 block truncate text-xs">
                    {item.email || "Dependent profile"}
                  </span>
                </span>
              </span>
            );
          }}
          onSelect={(item) => {
            setFalse();
            navigate(`/admin/users/${item.id}`);
          }}
          onSubmit={(query) => {
            setFalse();
            navigate(
              query
                ? `/admin/users?q=${encodeURIComponent(query)}`
                : "/admin/users",
            );
          }}
        />
      );
    }
    return <SearchBar placeholder={placeHolder} className={inputClassName} />;
  }

  return (
    <header className="sticky top-0 z-50 w-full bg-white py-4">
      <div className="mx-auto flex items-center justify-between px-6 lg:px-8">
        <div className="flex lg:flex-1">
          <Link
            to={isDoctorApplicant ? "/doctor/verify" : "/"}
            className="-m-1.5 flex items-center gap-2 p-1.5"
          >
            <img
              src={logo}
              alt="Transcetamol Homepage"
              className="h-12 w-auto"
            />
          </Link>
        </div>
        <nav className="hidden lg:flex lg:gap-x-12" aria-label="Global">
          {!shouldHideSearchBar && renderNavSearch("bg-canvas")}
        </nav>
        <div className="hidden lg:flex lg:flex-1 lg:items-center lg:justify-end lg:gap-4">
          {!isDoctorApplicant && <BellIcon className="text-ink h-5 w-5" />}
          {isMockAuth && (
            <div className="flex items-center gap-1 rounded-lg bg-gray-100 p-1 text-xs font-semibold">
              <button
                type="button"
                onClick={() => switchMockRole(ROLES.PATIENT)}
                className={`rounded-md px-2 py-1 ${authRole === ROLES.PATIENT ? "text-primary bg-white shadow-sm" : "text-gray-500"}`}
              >
                Patient
              </button>
              <button
                type="button"
                onClick={() => switchMockRole(ROLES.DOCTOR)}
                className={`rounded-md px-2 py-1 ${authRole === ROLES.DOCTOR ? "text-primary bg-white shadow-sm" : "text-gray-500"}`}
              >
                Doctor
              </button>
              <button
                type="button"
                onClick={() => switchMockRole(ROLES.ADMIN)}
                className={`rounded-md px-2 py-1 ${authRole === ROLES.ADMIN ? "text-primary bg-white shadow-sm" : "text-gray-500"}`}
              >
                Admin
              </button>
            </div>
          )}
          {/* TODO: Replace this with the user's avatar */}
          <div className="relative hidden lg:flex lg:flex-col lg:items-center lg:gap-4">
            <Avatar
              src={pictureSrc}
              firstName={user?.firstName || ""}
              lastName={user?.lastName || ""}
              className="h-10 w-10 cursor-pointer text-sm"
              onClick={() => setProfileOpen(!profileOpen)}
            />
            {profileOpen && (
              <>
                <div
                  className="fixed inset-0 z-40"
                  onClick={() => setProfileOpen(false)}
                />
                <div className="absolute top-full right-0 z-50 mt-2 flex min-w-60 flex-col gap-4 rounded-xl border border-gray-100 bg-white p-4 shadow-lg">
                  <div className="flex items-center gap-4 border-b border-gray-100 pb-4">
                    <Avatar
                      src={pictureSrc}
                      firstName={user?.firstName || ""}
                      lastName={user?.lastName || ""}
                      className="h-20 w-20 text-sm"
                    />
                    <div className="flex flex-col">
                      <h4 className="text-ink font-heading text-lg font-bold">
                        {user?.firstName} {user?.lastName}
                      </h4>
                      <span className="text-xs text-gray-500 capitalize">
                        {formattedRole}
                      </span>
                    </div>
                  </div>
                  <ProfileMenuLinks
                    profileContent={profileContent}
                    onNavigate={() => setProfileOpen(false)}
                    onLogout={logout}
                  />
                </div>
              </>
            )}
          </div>
        </div>
        {/* For Mobile Menu */}
        <div className="flex lg:hidden">
          <button
            type="button"
            className="text-ink -m-2.5 inline-flex items-center justify-center rounded-md p-2.5"
            onClick={() => setMobileMenuOpen(true)}
            aria-expanded={mobileMenuOpen}
          >
            <span className="sr-only">Open main menu</span>
            <img src={menuIcon} alt="" aria-hidden="true" className="h-6 w-6" />
          </button>
        </div>
      </div>
      {mobileMenuOpen && (
        <div className="lg:hidden" role="dialog" aria-modal="true">
          <div
            className="bg-ink/20 fixed inset-0 z-50 backdrop-blur-sm"
            onClick={setFalse}
          />
          <div className="sm:ring-ink/10 fixed inset-y-0 right-0 z-50 w-full overflow-y-auto bg-white px-6 py-4 sm:max-w-sm sm:ring-1">
            <div className="flex items-center justify-between">
              <Link
                to={isDoctorApplicant ? "/doctor/verify" : "/"}
                className="-m-1.5 p-1.5"
                onClick={setFalse}
              >
                <img
                  src={logo}
                  alt="Transcetamol Homepage"
                  className="h-12 w-auto"
                />
              </Link>
              <button
                type="button"
                className="text-ink -m-2.5 rounded-md p-2.5"
                onClick={setFalse}
              >
                <span className="sr-only">Close main menu</span>
                <img
                  src={closeIcon}
                  alt=""
                  aria-hidden="true"
                  className="h-6 w-6"
                />
              </button>
            </div>
            <div className="mt-6 flow-root">
              <div className="mb-4 flex flex-col items-center justify-around gap-4">
                {isMockAuth && (
                  <div className="flex w-full gap-2">
                    <Button
                      variant="secondary"
                      className="flex-1"
                      onClick={() => switchMockRole(ROLES.PATIENT)}
                    >
                      Patient view
                    </Button>
                    <Button
                      variant="secondary"
                      className="flex-1"
                      onClick={() => switchMockRole(ROLES.DOCTOR)}
                    >
                      Doctor view
                    </Button>
                    <Button
                      variant="secondary"
                      className="flex-1"
                      onClick={() => switchMockRole(ROLES.ADMIN)}
                    >
                      Admin view
                    </Button>
                  </div>
                )}
                <div className="flex w-full items-center gap-3">
                  <Avatar
                    src={pictureSrc}
                    firstName={user?.firstName || ""}
                    lastName={user?.lastName || ""}
                    className="h-10 w-10 cursor-pointer text-sm"
                    onClick={() => setMobileProfileOpen(!mobileProfileOpen)}
                  />
                  <div
                    className="flex flex-1 cursor-pointer flex-col"
                    onClick={() => setMobileProfileOpen(!mobileProfileOpen)}
                  >
                    <span className="text-ink text-sm font-bold">
                      {user?.firstName} {user?.lastName}
                    </span>
                    <span className="text-xs text-gray-500 capitalize">
                      {formattedRole}
                    </span>
                  </div>
                  {!isDoctorApplicant && (
                    <button className="relative rounded-full p-2 hover:bg-gray-100">
                      <BellIcon className="text-ink h-5 w-5" />
                    </button>
                  )}
                </div>
                {mobileProfileOpen ? (
                  <div className="flex w-full flex-col gap-1 rounded-xl border border-gray-100 bg-gray-50 p-3">
                    <ProfileMenuLinks
                      profileContent={profileContent}
                      onNavigate={setFalse}
                      onLogout={logout}
                      linkHoverClass="hover:bg-white"
                    />
                  </div>
                ) : (
                  <>{!shouldHideSearchBar && renderNavSearch("bg-canvas")}</>
                )}
              </div>
              {!mobileProfileOpen && (
                <div className="flex flex-col gap-8">
                  {sections?.map((section) => (
                    <div key={section.title}>
                      <h4 className="font-heading mb-3 text-xs font-bold tracking-wider text-gray-400 uppercase">
                        {section.title}
                      </h4>
                      <ul className="flex flex-col gap-2">
                        {section.links.map((link) => (
                          <li key={link.label}>
                            <NavLink
                              to={link.href}
                              onClick={setFalse}
                              className={({ isActive }) =>
                                `flex items-center justify-between rounded-xl px-4 py-3 text-sm font-semibold transition-colors ${isActive ? "bg-primary/10 text-primary" : "text-ink hover:bg-gray-100"}`
                              }
                            >
                              <div className="flex items-center gap-3">
                                <link.icon className="h-5 w-5" />
                                {link.label}
                              </div>
                              {link.badge !== undefined && link.badge > 0 && (
                                <span className="flex h-5 min-w-5 items-center justify-center rounded-full bg-red-500 px-1.5 text-xs font-semibold text-white">
                                  {link.badge > 99 ? "99+" : link.badge}
                                </span>
                              )}
                            </NavLink>
                          </li>
                        ))}
                      </ul>
                    </div>
                  ))}
                </div>
              )}
            </div>
          </div>
        </div>
      )}
    </header>
  );
}
