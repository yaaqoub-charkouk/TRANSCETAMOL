import { Link } from "react-router";

export interface SpecialtyCardProps {
  title: string;
  description: string;
  icon: string;
  href: string;
}

export default function SpecialtyCard({
  title,
  description,
  icon,
  href,
  className
}: SpecialtyCardProps & { className?: string }) {
  return (
    <Link
      to={href}
      className={`group ring-ink/5 hover:ring-ink/30 hover:bg-primary flex flex-col items-start rounded-2xl bg-white p-6 shadow-sm ring-1 transition-all hover:shadow-md ${className || ""}`}
    >
      <div className="bg-primary/10 group-hover:bg-primary mb-4 flex h-12 w-12 items-center justify-center rounded-xl transition-colors">
        <img
          src={icon}
          alt=""
          area-hidden="true"
          className="h-6 w-6 transition-all group-hover:brightness-0 group-hover:invert"
        />
      </div>
      <h3 className="font-heading text-ink mb-2 text-lg font-bold transition-colors group-hover:text-white">
        {title}
      </h3>
      <p className="text-ink/40 text-sm leading-relaxed">{description + " doctors"}</p>
    </Link>
  );
}
