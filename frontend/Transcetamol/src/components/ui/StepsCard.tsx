interface StepsCardProps {
  number: string;
  title: string;
  description: string;
}

export default function StepsCard({
  number,
  title,
  description,
}: StepsCardProps) {
  return (
    <div className="flex h-full flex-col">
      <span className="font-heading text-primary/30 mb-4 text-6xl font-black tracking-tight lg:text-7xl">
        {number}
      </span>
      <h3 className="font-heading mb-3 text-xl font-bold text-white">
        {title}
      </h3>
      <p className="text-base leading-relaxed text-white/50">{description}</p>
    </div>
  );
}
