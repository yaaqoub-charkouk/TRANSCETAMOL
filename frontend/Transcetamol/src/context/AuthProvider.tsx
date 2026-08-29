import { useEffect, useRef, useState } from "react";
import { AuthContext } from "./AuthContext";
import keycloak from "../services/keycloak";
import logo from "../assets/svg/logo.svg";
import { Loader2Icon } from "lucide-react";
import { type Role, ROLES } from "../types";

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [isAuthenticated, setIsAuthenticated] = useState(false);
  const [isInitialized, setIsInitialized] = useState(false);
  const isInitializedRef = useRef(false);

  useEffect(() => {
    if (isInitializedRef.current) return;
    isInitializedRef.current = true;

    keycloak
      .init({
        onLoad: "check-sso",
        silentCheckSsoRedirectUri:
          window.location.origin + "/silent-check-sso.html",
      })
      .then((authenticated) => {
        setIsAuthenticated(authenticated);
      })
      .catch((err) => {
        console.log("Failed to initialize keycloak", err);
      })
      .finally(() => {
        setIsInitialized(true);
      });
    keycloak.onTokenExpired = () => {
      keycloak.updateToken(30).catch(() => {
        console.error("Failed to refresh token");
        keycloak.logout();
      });
    };
  }, []);

  if (!isInitialized) {
    return (
      <div className="flex min-h-screen flex-col items-center justify-center gap-12">
        <img src={logo} alt="Transcetamol Homepage" className="h-24 w-auto" />
        <div className="flex flex-row items-center gap-6">
          <Loader2Icon className="text-primary h-10 w-10 animate-spin" />
          <h1 className="font-heading text-ink text-3xl font-bold">
            Loading secure environment...
          </h1>
        </div>
      </div>
    );
  }
  const userRoles = keycloak.realmAccess?.roles || [];
  const validRoles = Object.values(ROLES) as Role[];
  const role =
    (userRoles.find((r) => validRoles.includes(r as Role)) as Role) || null;
  return (
    <AuthContext.Provider
      value={{
        isAuthenticated,
        token: keycloak.token,
        role,
        login: (options) => keycloak.login(options),
        register: (options) => keycloak.register(options),
        logout: (options) => keycloak.logout(options),
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}
