import { User } from "lucide-react";
import { cn } from "../../utils/cn";

interface AvatarProps {
  src?: string;
  firstName: string;
  lastName: string;
  alt?: string;
  className?: string;
  onClick?: () => void;
}

const BACKGROUND_COLORS = [
  "bg-red-500",
  "bg-emerald-500",
  "bg-blue-500",
  "bg-amber-500",
  "bg-purple-500",
  "bg-pink-500",
  "bg-orange-500",
  "bg-indigo-500",
  "bg-teal-500",
  "bg-cyan-500",
  "bg-rose-500",
  "bg-violet-500",
  "bg-fuchsia-500",
  "bg-sky-500",
];

function getAvatarColor(name: string) {
  let hash = 0;
  for (let i = 0; i < name.length; i++) {
    hash = name.charCodeAt(i) + ((hash << 5) - hash);
  }
  const index = Math.abs(hash) % BACKGROUND_COLORS.length;
  return BACKGROUND_COLORS[index];
}

export default function Avatar({
  src,
  alt,
  firstName,
  lastName,
  className,
  onClick,
}: AvatarProps) {
  const fullName = `${firstName} ${lastName}`;
  const backgroundColor = getAvatarColor(fullName);

  return (
    <>
      {src ? (
        <img
          src={src}
          alt={alt || fullName}
          className={cn(
            "relative flex h-16 w-16 shrink-0 items-center justify-center rounded-full object-cover text-xl font-bold text-white",
            // backgroundColor,
            className,
          )}
          onClick={onClick}
        />
      ) : firstName && lastName ? (
        <div
          className={cn(
            "relative flex h-16 w-16 shrink-0 items-center justify-center rounded-full text-xl font-bold text-white",
            backgroundColor,
            className,
          )}
          onClick={onClick}
        >
          {`${firstName.charAt(0).toUpperCase()}${lastName.charAt(0).toUpperCase()}`}
        </div>
      ) : (
        <User
          className={cn(
            "stroke-primary shrink-0 cursor-pointer items-center justify-center rounded-full object-cover",
            className,
          )}
          onClick={onClick}
        />
      )}
    </>
  );
}
