import { Star } from "lucide-react";
import Avatar from "../ui/Avatar";

interface TestimonialCardProps {
  starsNumber: number;
  text: string;
  role: "Patient" | string;
  firstName: string;
  lastName: string;
}

export default function TestimonialCard({
  starsNumber,
  text,
  role,
  firstName,
  lastName,
}: TestimonialCardProps & { className?: string }) {
  return (
    <article className="flex h-full flex-col justify-between rounded-[2.5rem] bg-white p-8 shadow-sm">
      <div className="mb-6 flex items-center gap-1.5">
        {Array.from({ length: starsNumber }).map((_, index) => (
          <Star key={index} className="h-5 w-5 fill-amber-500 text-amber-500" />
        ))}
      </div>
      <blockquote className="text-ink/90 mb-8 text-base leading-relaxed italic sm:text-lg">
        {text}
      </blockquote>
      <div className="flex items-center gap-4">
        {/* <div
          className={`flex h-11 w-11 shrink-0 items-center justify-center rounded-full text-sm font-bold text-white ${className}`}
        >
          {firstName[0].toUpperCase()}
          {lastName[0].toUpperCase()}
        </div> */}
        <Avatar
          src={undefined}
          alt={`${firstName} ${lastName}`}
          firstName={firstName}
          lastName={lastName}
          className={
            "flex h-11 w-11 shrink-0 items-center justify-center rounded-full text-sm font-bold text-white"
          }
        />
        <div className="flex flex-col">
          <span className="text-ink text-sm font-bold sm:text-base">
            {role !== "Patient" ? "Dr. " : ""}
            {firstName} {lastName}.
          </span>

          <span className="text-ink/60 text-sm">{role}</span>
        </div>
      </div>
    </article>
  );
}
