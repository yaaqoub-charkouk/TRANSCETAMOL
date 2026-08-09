import { ArrowRight, type LucideIcon } from "lucide-react";
import { Link } from "react-router";

interface RoleCardProps {
  title: string;
  description: string;
  icon: LucideIcon;
  borderColor: string;
  iconBg: string;
  textColor: string;
}

export default function RoleCard({
  title,
  description,
  icon: Icon,
  iconBg,
  borderColor,
  textColor,
}: RoleCardProps) {
  return (
    <article
      className={`flex h-full flex-col rounded-4xl rounded-tr-none rounded-bl-none border-b-6 border-l-6 bg-white p-8 shadow-sm ${borderColor}`}
    >
      <div
        className={`mb-6 flex h-14 w-14 shrink-0 items-center justify-center rounded-2xl ${iconBg} ${textColor}`}
      >
        <Icon className="h-6 w-6" />
      </div>
      <h3 className="font-heading text-ink/70 mb-3 text-2xl font-bold">
        {title}
      </h3>
      <p className="text-ink/70 mb-8 flex-1 text-sm leading-relaxed">
        {description}
      </p>
      <Link
        to={`/dashboard-${title.toLowerCase()}`}
        className={`flex w-fit items-center gap-2 text-sm font-bold hover:underline hover:opacity-80 ${textColor}`}
      >
        Get Started
        <ArrowRight className="h-4 w-4" />
      </Link>
    </article>
  );
}
