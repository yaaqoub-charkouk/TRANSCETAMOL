import NavBar from "../components/navigation/NavBar";
import SideBar from "../components/navigation/SideBar";
import type { Role } from "../types/index";
import type { NavSection } from "../types/nav";

export default function Dashboard({
  sections,
  role,
}: {
  sections: NavSection[];
  role: Role;
}) {
  return (
    <>
      <NavBar role={role} sections={sections} />
      <SideBar sections={sections} />
    </>
  );
}
