import type { ReactNode } from "react";

interface FeaturesCardProps {
  title: string;
  description: string;
  icon: ReactNode;
}

export default function FeaturesCard({
  title,
  description,
  icon,
}: FeaturesCardProps) {
  return (
    <div className="ring-border flex h-full w-[90vw] shrink-0 snap-start flex-col rounded-3xl bg-white p-8 shadow-sm ring-1 transition-all ring-inset hover:shadow-md sm:w-auto">
      <div className="bg-primary/10 mb-6 flex h-14 w-14 items-center justify-center rounded-2xl">
        {icon}
      </div>
      <h3 className="text-ink font-heading mb-3 text-xl font-bold">{title}</h3>
      <p className="text-ink/70 text-base leading-relaxed">{description}</p>
    </div>
  );
}
