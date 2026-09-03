import { useEffect, useRef, useState } from "react";
import { AuthContext } from "./AuthContext";
import keycloak from "../services/keycloak";
import Loader from "../components/ui/Loader";
import { type Role, ROLES, type User } from "../types";
import { secureFetch } from "../services/api";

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
          const tokenParsed = keycloak.tokenParsed;
          const userId = tokenParsed.sub || "";
          secureFetch(`/users/${userId}`)
            .then((userData) => {
              setUser(userData);
            })
            .catch((err) => {
              console.error("Failed to fetch user profile backend", err);
              setUser({
                id: userId,
                email: tokenParsed.email,
                first_name: tokenParsed.given_name,
                last_name: tokenParsed.family_name,
                username: tokenParsed.preferred_username,
              } as User);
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
