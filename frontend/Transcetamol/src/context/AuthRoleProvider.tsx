import { useState, type ReactNode } from "react";
import { AuthRoleContext, type UserRole } from "./AuthRoleContext";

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
