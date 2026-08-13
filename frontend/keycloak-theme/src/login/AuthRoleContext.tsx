import { createContext, ReactNode, useContext, useState } from "react";

export type UserRole = "patient" | "doctor" | "secretary";

interface AuthRoleContextType {
  activeRole: UserRole;
  setActiveRole: (role: UserRole) => void;
}

const AuthRoleContext = createContext<AuthRoleContextType | undefined>(
  undefined,
);

export default function AuthRoleProvider({
  children,
}: {
  children: ReactNode;
}) {
  const [activeRole, setActiveRole] = useState<UserRole>("patient");

  return (
    <AuthRoleContext.Provider value={{ activeRole, setActiveRole }}>
      {children}
    </AuthRoleContext.Provider>
  );
}

export function useAuthRole() {
    const context = useContext(AuthRoleContext);
    if (!context)
    {
        throw new Error("useAuthRole must be used within AuthRoleProvider");
    }
    return context
}
