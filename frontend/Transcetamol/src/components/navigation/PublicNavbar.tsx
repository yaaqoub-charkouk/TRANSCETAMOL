import { useState } from "react";
import { Link } from "react-router";
import logo from "../../assets/svg/logo.svg";
import menuIcon from "../../assets/svg/menu.svg";
import closeIcon from "../../assets/svg/close.svg";
import Button from "../ui/Button.tsx";
import { useAuth } from "../../context/AuthContext.ts";

//TODO: maybe change the about from features to an about page.
export default function PublicNavbar(): React.ReactElement {
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);
  const setFalse = () => setMobileMenuOpen(false);
  const { isAuthenticated, login, logout, role } = useAuth();
  return (
    <header className="sticky top-0 z-50 w-full bg-white py-4">
      <div className="mx-auto flex max-w-7xl items-center justify-between px-6 lg:px-8">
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
          className="hidden bg-white lg:flex lg:gap-x-12"
          aria-label="Global"
        >
          <Link
            to="/"
            className="text-ink hover:text-primary text-sm leading-6 font-semibold transition-colors"
          >
            Home
          </Link>
          <Link
            to="/#features"
            className="text-ink hover:text-primary text-sm leading-6 font-semibold transition-colors"
          >
            About
          </Link>
          <Link
            to="/#contact"
            className="text-ink hover:text-primary text-sm leading-6 font-semibold transition-colors"
          >
            Contact
          </Link>
        </nav>
        <div className="hidden lg:flex lg:flex-1 lg:items-center lg:justify-end lg:gap-3">
          {!isAuthenticated ? (
            <>
              <Button
                onClick={() => login()}
                variant="ghost"
                className="text-ink hover:text-primary text-sm leading-6 font-semibold transition-colors"
              >
                Log in
              </Button>
              <Link to="/register">
                <Button
                  variant="primary"
                  size="sm"
                  className="text-sm leading-6 font-semibold"
                >
                  Sign up
                </Button>
              </Link>
            </>
          ) : (
            <>
              {role && (
                <Link to={`/${role.toLowerCase()}/dashboard`}>
                  <Button variant="primary" size="sm">
                    Dashboard
                  </Button>
                </Link>
              )}
              <Button
                onClick={() => logout()}
                variant="ghost"
                size="sm"
                className="text-ink text-sm leading-6 font-semibold transition-colors hover:text-red-600"
              >
                Log out
              </Button>
            </>
          )}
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
            <img
              src={menuIcon}
              alt="Open menu"
              aria-hidden="true"
              className="h-6 w-6"
            />
          </button>
        </div>
      </div>
      {mobileMenuOpen && (
        <div className="lg:hidden" role="dialog" aria-modal="true">
          <div
            className="bg-ink/20 fixed inset-0 z-50 backdrop-blur-sm"
            onClick={setFalse}
          />
          <div className="bg-canvas sm:ring-ink/10 fixed inset-y-0 right-0 z-50 w-full overflow-y-auto px-6 py-4 sm:max-w-sm sm:ring-1">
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
                  alt="Close menu"
                  aria-hidden="true"
                  className="h-6 w-6"
                />
              </button>
            </div>
            <div className="mt-6 flow-root">
              <div className="divide-border -my-6 divide-y">
                <div className="space-y-2 py-6">
                  <Link
                    to="/"
                    className="text-ink -mx-3 block rounded-lg px-3 py-2 text-base leading-7 font-semibold hover:bg-white"
                    onClick={setFalse}
                  >
                    Home
                  </Link>
                  <Link
                    to="/#features"
                    className="text-ink -mx-3 block rounded-lg px-3 py-2 text-base leading-7 font-semibold hover:bg-white"
                    onClick={setFalse}
                  >
                    About
                  </Link>
                  <Link
                    to="/#contact"
                    className="text-ink -mx-3 block rounded-lg px-3 py-2 text-base leading-7 font-semibold hover:bg-white"
                    onClick={setFalse}
                  >
                    Contact
                  </Link>
                </div>
                <div className="flex flex-col gap-4 py-6">
                  {!isAuthenticated ? (
                    <>
                      <Button
                        onClick={() => {
                          setFalse();
                          login();
                        }}
                        variant="ghost"
                        className="w-full justify-start text-base"
                      >
                        Log in
                      </Button>
                      <Link to="/register">
                        <Button
                          onClick={() => {
                            setFalse();
                          }}
                          variant="primary"
                          size="lg"
                          className="w-full justify-center"
                        >
                          Sign up
                        </Button>
                      </Link>
                    </>
                  ) : (
                    <>
                      {role && (
                        <Link
                          to={`/${role.toLowerCase()}/dashboard`}
                          onClick={setFalse}
                        >
                          <Button
                            variant="primary"
                            size="lg"
                            className="w-full justify-center"
                          >
                            Go to Dashboard
                          </Button>
                        </Link>
                      )}
                      <Button
                        onClick={() => {
                          setFalse();
                          logout();
                        }}
                        variant="ghost"
                        className="w-full justify-start text-base text-red-600"
                      >
                        Log out
                      </Button>
                    </>
                  )}
                </div>
              </div>
            </div>
          </div>
        </div>
      )}
    </header>
  );
}
