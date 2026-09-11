import { useEffect, useRef, useState } from "react";
import { AuthContext } from "./AuthContext";
import keycloak from "../services/keycloak";
import Loader from "../components/ui/Loader";
import { type Role, ROLES, type User } from "../types";

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [isAuthenticated, setIsAuthenticated] = useState(false);
  const [isInitialized, setIsInitialized] = useState(false);
  const [user, setUser] = useState<User | null>(null);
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
        if (authenticated && keycloak.tokenParsed) {
          setUser({
            id: keycloak.tokenParsed.sub,
            email: keycloak.tokenParsed.email,
            first_name: keycloak.tokenParsed.given_name,
            last_name: keycloak.tokenParsed.family_name,
            username: keycloak.tokenParsed.preferred_username,
          });
        }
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
    return <Loader />;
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
        isLoading: !isInitialized,
        user: user,
        login: (options) => keycloak.login(options),
        register: (options) => keycloak.register(options),
        logout: (options) => keycloak.logout(options),
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}
