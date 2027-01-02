import { NavLink } from "react-router";
import type { NavSection } from "../../types/nav";

export default function SideBar({ sections }: { sections: NavSection[] }) {
  return (
    <div className="sticky top-0 -mt-20 hidden h-dvh shrink-0 self-start pt-20 lg:block">
      <aside className="flex h-full w-64 flex-col gap-8 overflow-y-auto border-t border-r border-gray-200 bg-white p-6">
        <div className="flex flex-col gap-8">
          {sections.map((section) => (
            <div key={section.title}>
              <h4 className="font-heading mb-4 text-xs font-bold tracking-wider text-gray-400 uppercase">
                {section.title}
              </h4>
              <ul className="flex flex-col gap-2">
                {section.links.map((link) => (
                  <li key={link.label}>
                    <NavLink
                      to={link.href}
                      className={({ isActive }) =>
                        `flex items-center justify-between rounded-xl px-4 py-3 text-sm font-semibold transition-colors ${isActive ? "bg-primary/10 text-primary" : "text-ink hover:bg-gray-100"}`
                      }
                    >
                      <div className="flex items-center gap-3">
                        <link.icon className="h-5 w-5" />
                        {link.label}
                      </div>
                      {link.badge !== undefined && link.badge > 0 && (
                        <span className="flex h-5 min-w-5 items-center justify-center rounded-full bg-red-500 px-1.5 text-xs font-semibold text-white">
                          {link.badge > 99 ? "99+" : link.badge}
                        </span>
                      )}
                    </NavLink>
                  </li>
                ))}
              </ul>
            </div>
          ))}
        </div>
      </aside>
    </div>
  );
}
