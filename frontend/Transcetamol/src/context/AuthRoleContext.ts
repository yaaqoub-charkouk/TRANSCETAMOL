import { createContext, useContext } from "react";

export type UserRole = "patient" | "doctor" | "secretary";

interface AuthRoleContextType {
  activeRole: UserRole;
  setActiveRole: (role: UserRole) => void;
}

export const AuthRoleContext = createContext<AuthRoleContextType | undefined>(
  undefined,
);
export function useAuthRole() {
  const context = useContext(AuthRoleContext);
  if (!context) {
    throw new Error("useAuthRole must be used within AuthRoleProvider");
  }
  return context;
}
