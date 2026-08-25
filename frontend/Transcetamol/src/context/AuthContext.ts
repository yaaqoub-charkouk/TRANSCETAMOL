import { createContext, useContext } from "react";
import keycloak from "../services/keycloak";
import type { Role } from "../types";

interface AuthContextType {
  isAuthenticated: boolean;
  token: string | undefined;
  role: Role | null;
  login: (options?: Parameters<typeof keycloak.login>[0]) => void;
  register: (options?: Parameters<typeof keycloak.register>[0]) => void;
  logout: (options?: Parameters<typeof keycloak.logout>[0]) => void;
}

export const AuthContext = createContext<AuthContextType | undefined>(undefined);

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth must be used within an AuthProvider");
  }
  return context;
}
