import { Link } from "react-router";
import { Star, BadgeCheck } from "lucide-react";
import Avatar from "../ui/Avatar";
import Button from "../ui/Button";

export interface DoctorCardProps {
  id: string;
  firstName: string;
  lastName: string;
  specialtyName: string;
  imageUrl?: string;
  rating: number;
  reviewsCount: number;
}

export default function DoctorCard({
  id,
  firstName,
  lastName,
  specialtyName,
  imageUrl,
  rating,
  reviewsCount,
  className,
}: DoctorCardProps & { className?: string }) {
  return (
    <div
      className={`ring-border flex flex-col justify-between overflow-hidden rounded-3xl bg-white p-6 shadow-sm ring-1 transition-all hover:shadow-md ${className || ""}`}
    >
      <div className="flex items-start gap-4">
        <div className="relative flex h-16 w-16 shrink-0 items-center justify-center rounded-full bg-indigo-500 text-xl font-bold text-white">
          {/* {imageUrl ? (
            <img
              src={imageUrl}
              alt={`Dr. ${firstName} ${lastName}`}
              className="h-full w-full rounded-full object-cover"
            />
          ) : (
            <span>
              {firstName[0].toUpperCase()}
              {lastName[0].toUpperCase()}
            </span>
          )} */}
          <Avatar
            src={imageUrl}
            alt={`Dr. ${firstName} ${lastName}`}
            firstName={firstName}
            lastName={lastName}
            className="h-full w-full rounded-full object-cover"
          />
          <span className="absolute top-0 right-0 h-4 w-4 rounded-full border-2 border-white bg-green-500"></span>
        </div>
        <div className="flex min-w-0 flex-col">
          <div className="flex items-center gap-1">
            <h3 className="text-ink truncate text-lg font-bold">
              Dr. {firstName} {lastName}
            </h3>
            <BadgeCheck className="h-5 w-5 shrink-0 fill-blue-500 text-white" />
          </div>
          <p className="text-ink/70 text-sm">{specialtyName}</p>
          <div className="mt-1 flex items-center gap-1 text-sm">
            <Star className="h-4 w-4 fill-amber-400 text-amber-400" />
            <span className="font-bold text-amber-500">
              {rating.toFixed(2)}
            </span>
            <span className="text-ink/50 font-normal">
              ({reviewsCount} reviews)
            </span>
          </div>
        </div>
      </div>
      <div className="mt-6 flex justify-end">
        <Link to={`/doctors/${id}`}>
          <Button
            variant="outline"
            className="hover:bg-primary/10 hover:text-primary w-full"
          >
            Book
          </Button>
        </Link>
      </div>
    </div>
  );
}
