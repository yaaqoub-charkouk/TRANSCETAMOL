import type { ReactNode } from "react";
import NavBar from "../components/navigation/NavBar";
import SideBar from "../components/navigation/SideBar";
import type { Role } from "../types/index";
import type { NavSection } from "../types/nav";
import { Outlet } from "react-router";

export default function Dashboard({
  sections,
  role,
  children,
}: {
  sections: NavSection[];
  role: Role;
  children?: ReactNode;
}) {
  return (
    <div className="bg-canvas flex min-h-screen flex-col">
      <NavBar role={role} sections={sections} />
      <div className="flex flex-1">
        <SideBar sections={sections} />
        <main className="min-w-0 flex-1 p-6 lg:p-8">
          {children ?? <Outlet />}
        </main>
      </div>
    </div>
  );
}
