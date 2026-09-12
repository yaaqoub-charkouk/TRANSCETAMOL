import { useState } from "react";
import { Link, NavLink } from "react-router";
import logo from "../../assets/svg/logo.svg";
import menuIcon from "../../assets/svg/menu.svg";
import closeIcon from "../../assets/svg/close.svg";
import { BellIcon } from "lucide-react";
import { SearchBar } from "../ui/SearchBar.tsx";
import Avatar from "../ui/Avatar.tsx";
import type { Role } from "../../types/index.ts";
import type { NavSection } from "../../types/nav.ts";

export default function NavBar({
  role,
  sections,
  hideSearchBar = false,
}: {
  role: Role | null;
  sections?: NavSection[];
  hideSearchBar?: boolean;
}): React.ReactElement {
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const setFalse = () => setMobileMenuOpen(false);
  let placeHolder = "";
  if (role === "patient") {
    placeHolder = "Search Doctor, Pharmacy, etc...";
  } else if (role === "doctor") {
    placeHolder = "Search for patients, records, etc...";
  } else if (role === "secretary") {
    placeHolder = "Search for patients, prescriptions, etc...";
  } else if (role === "admin") {
    placeHolder = "Search for users, doctors, etc...";
  }
  return (
    <header className="sticky top-0 z-50 w-full bg-white py-4">
      <div className="mx-auto flex items-center justify-between px-6 lg:px-8">
        <div className="flex lg:flex-1">
          <Link to="/" className="-m-1.5 flex items-center gap-2 p-1.5">
            <img
              src={logo}
              alt="Transcetamol Homepage"
              className="h-12 w-auto"
            />
          </Link>
        </div>
        <nav
          className="bg-canvas hidden lg:flex lg:gap-x-12"
          aria-label="Global"
        >
          {!hideSearchBar && <SearchBar placeholder={placeHolder} />}
        </nav>
        <div className="hidden lg:flex lg:flex-1 lg:items-center lg:justify-end lg:gap-4">
          <BellIcon className="text-ink h-5 w-5" />
          {/* //TODO: Replace this with the user's avatar*/}
          <Avatar
            firstName="Adnane"
            lastName="Kharkhour"
            className="h-10 w-10 text-sm"
          />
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
              <Link to="/" className="-m-1.5 p-1.5" onClick={setFalse}>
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
                <div className="flex items-center gap-3">
                  <Avatar
                    firstName="Adnane"
                    lastName="Kharkhour"
                    className="h-10 w-10 text-sm"
                  />
                  <div className="flex flex-col">
                    <span className="text-ink text-sm font-bold">
                      Adnane Kharkhour
                    </span>
                    <span className="text-xs text-gray-500 capitalize">
                      {role}
                    </span>
                  </div>
                  <button className="relative rounded-full p-2 hover:bg-gray-100">
                    <BellIcon className="text-ink h-5 w-5" />
                  </button>
                </div>
                {!hideSearchBar && (
                  <SearchBar placeholder={placeHolder} className="bg-canvas" />
                )}
              </div>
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
                            {link.badge && (
                              <span className="flex h-5 w-5 items-center justify-center rounded-full bg-red-500 text-[10px] text-white">
                                {link.badge > 10 ? "10+" : link.badge}
                              </span>
                            )}
                          </NavLink>
                        </li>
                      ))}
                    </ul>
                  </div>
                ))}
              </div>
            </div>
          </div>
        </div>
      )}
    </header>
  );
}
