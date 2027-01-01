import { createContext, useContext } from "react";
import keycloak from "../services/keycloak";
import type { Role, User } from "../types";

interface AuthContextType {
  isAuthenticated: boolean;
  isMockAuth: boolean;
  token: string | undefined;
  user: User | null;
  role: Role | null;
  isLoading: boolean;
  login: (options?: Parameters<typeof keycloak.login>[0]) => void;
  register: (options?: Parameters<typeof keycloak.register>[0]) => void;
  logout: (options?: Parameters<typeof keycloak.logout>[0]) => void;
  refreshSession?: () => Promise<Role | null>;
  setMockRole?: (role: Role) => void;
}

export const AuthContext = createContext<AuthContextType | undefined>(
  undefined,
);

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth must be used within an AuthProvider");
  }
  return context;
}
