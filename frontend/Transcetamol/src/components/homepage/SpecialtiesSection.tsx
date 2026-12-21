import { Link } from "react-router";
import SpecialtyCard from "../cards/SpecialtyCard.tsx";
import Button from "../ui/Button.tsx";
import Pending from "../ui/Pending.tsx";
import { useSpecialties } from "../../hooks/useSpecialties.ts";
import {
  ArrowRight,
  Baby,
  Bone,
  Stethoscope,
  type LucideIcon,
} from "lucide-react";
import cardiologyIcon from "../../assets/svg/Cardiology.svg";
import dermatologyIcon from "../../assets/svg/Dermatology.svg";
import neurologyIcon from "../../assets/svg/Neurology.svg";

const FEATURED_SPECIALTIES = [
  "general medicine",
  "cardiology",
  "dermatology",
  "neurology",
  "orthopedics",
  "gynecology and obstetrics",
];

const specialtyIcons: Record<string, string | LucideIcon> = {
  "general medicine": Stethoscope,
  cardiology: cardiologyIcon,
  dermatology: dermatologyIcon,
  neurology: neurologyIcon,
  orthopedics: Bone,
  "gynecology and obstetrics": Baby,
};

export default function SpecialtiesSection() {
  const { data, isPending, isError, isFetching, refetch } = useSpecialties();
  const allSpecialties = data ?? [];
  const featured = FEATURED_SPECIALTIES.map((name) =>
    allSpecialties.find((s) => s.name.toLowerCase() === name),
  ).filter((s) => s !== undefined);
  const remaining = allSpecialties.filter(
    (s) => !FEATURED_SPECIALTIES.includes(s.name.toLowerCase()),
  );
  const specialties = [...featured, ...remaining].slice(0, 6);

  return (
    <section className="w-full bg-white py-16 lg:py-24">
      <article className="mx-auto max-w-7xl px-6 lg:px-8">
        <h5 className="font-heading text-primary mb-6 text-sm font-bold sm:text-sm">
          WHAT ARE YOU LOOKING FOR?
        </h5>
        <div className="flex flex-wrap items-center justify-between gap-6">
          <h2 className="font-heading text-ink mb-6 justify-start text-3xl font-bold sm:text-4xl">
            Browse by specialty.
          </h2>
          <Link
            to="/doctors"
            className="text-primary mb-4 flex items-center justify-end gap-1 text-sm font-semibold hover:underline"
          >
            View all specialties
            <ArrowRight className="ms-1 inline h-4 w-4" />
          </Link>
        </div>
      </article>
      <article className="mx-auto grid max-w-7xl grid-cols-1 gap-6 px-6 sm:grid-cols-2 lg:grid-cols-6 lg:px-8">
        {isPending ? (
          <div className="border-border col-span-full rounded-3xl border bg-white p-6 shadow-sm">
            <Pending rows={2} label="Loading specialties" />
          </div>
        ) : isError ? (
          <div className="border-border col-span-full space-y-3 rounded-3xl border bg-white p-6 shadow-sm">
            <p role="alert" className="text-ink/70 text-sm">
              Couldn&apos;t load specialties right now.
            </p>
            <Button
              type="button"
              variant="outline"
              size="sm"
              onClick={() => refetch()}
              disabled={isFetching}
            >
              Retry
            </Button>
          </div>
        ) : specialties.length === 0 ? (
          <p className="text-ink/70 col-span-full text-sm leading-relaxed">
            No specialties available right now.
          </p>
        ) : (
          specialties.map((specialty, index) => (
            <SpecialtyCard
              key={specialty.id}
              //   for mobile version
              className={index >= 2 ? "hidden lg:block" : ""}
              title={specialty.name}
              description={specialty.description || "Browse specialists"}
              icon={specialtyIcons[specialty.name.toLowerCase()]}
              href={`/doctors?specialty=${encodeURIComponent(specialty.name)}`}
            />
          ))
        )}
      </article>
    </section>
  );
}
