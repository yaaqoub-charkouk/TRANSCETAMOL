import { Calendar, Stethoscope, UserRound } from "lucide-react";
import RoleCard from "../ui/RoleCard";

export default function RolesSection() {
  const roles = [
    {
      title: "Patient",
      description:
        "Book visits, message doctors, and track your health from one place.",
      icon: UserRound, // Or your preferred Lucide icon
      borderColor: "border-[#0bb29a]",
      iconBg: "bg-[#0bb29a]/10",
      textColor: "text-[#0bb29a]",
    },
    {
      title: "Doctor",
      description:
        "Manage patients, access AI insights, and run your practice efficiently.",
      icon: Stethoscope,
      borderColor: "border-[#3b82f6]",
      iconBg: "bg-[#3b82f6]/10",
      textColor: "text-[#3b82f6]",
    },
    {
      title: "Secretary",
      description:
        "Streamline scheduling and keep the front desk running smoothly.",
      icon: Calendar,
      borderColor: "border-[#a855f7]",
      iconBg: "bg-[#a855f7]/10",
      textColor: "text-[#a855f7]",
    },
  ];

  return (
    <section id="roles" className="bg-canvas w-full py-16 lg:py-24">
      <div className="mx-auto max-w-7xl px-6 lg:px-8">
        <div className="mb-16 flex flex-col items-center text-center">
          <h5 className="font-heading text-primary mb-4 text-sm font-bold tracking-widest">
            FOR EVERYONE
          </h5>
          <h2 className="font-heading text-ink text-4xl leading-tight font-bold sm:text-5xl">
            Built for every role
          </h2>
        </div>
        <div className="grid w-full grid-cols-1 gap-6 sm:grid-cols-3">
          {roles.map((role) => (
            <RoleCard key={role.title} {...role} />
          ))}
        </div>
      </div>
    </section>
  );
}
