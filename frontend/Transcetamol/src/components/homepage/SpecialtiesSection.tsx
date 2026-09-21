import { useState, useEffect } from "react";
import { Link } from "react-router";
import type { Specialty } from "../../types/index.ts";
import SpecialtyCard from "../cards/SpecialtyCard.tsx";
import { ArrowRight } from "lucide-react";
import cardiologyIcon from "../../assets/svg/Cardiology.svg";
import dermatologyIcon from "../../assets/svg/Dermatology.svg";
import neurologyIcon from "../../assets/svg/Neurology.svg";
import aiIcon from "../../assets/svg/ai.svg";

// TODO: Fetch specialties from backend when API is ready.
export default function SpecialtiesSection() {
  const [specialties, setSpecialties] = useState<Specialty[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    const mockSpecialties: Specialty[] = [
      {
        id: "1",
        name: "Cardiology",
        description: "Heart and blood vessel specialists.",
        display_order: 1,
        is_active: true,
        icon_url: cardiologyIcon,
        doctors_count: 10,
      },
      {
        id: "2",
        name: "Dermatology",
        description: "Skin, hair, and nail specialists.",
        display_order: 2,
        is_active: true,
        icon_url: dermatologyIcon,
        doctors_count: 8,
      },
      {
        id: "3",
        name: "Neurology",
        description: "Brain and nervous system specialists.",
        display_order: 3,
        is_active: true,
        icon_url: neurologyIcon,
        doctors_count: 5,
      },
      {
        id: "4",
        name: "Pediatrics",
        description: "Child health specialists.",
        display_order: 4,
        is_active: true,
        icon_url: aiIcon,
        doctors_count: 12,
      },
      {
        id: "5",
        name: "Cardiology",
        description: "Heart and blood vessel specialists.",
        display_order: 1,
        is_active: true,
        icon_url: cardiologyIcon,
        doctors_count: 10,
      },
      {
        id: "6",
        name: "Dermatology",
        description: "Skin, hair, and nail specialists.",
        display_order: 2,
        is_active: true,
        icon_url: dermatologyIcon,
        doctors_count: 8,
      },
    ];
    setTimeout(() => {
      setSpecialties(mockSpecialties);
      setIsLoading(false);
    }, 800);
  }, []);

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
            to="/specialties"
            className="text-primary mb-4 flex items-center justify-end gap-1 text-sm font-semibold hover:underline"
          >
            View all specialties
            <ArrowRight className="ml-1 inline h-4 w-4" />
          </Link>
        </div>
      </article>
      <article className="mx-auto grid max-w-7xl grid-cols-1 gap-6 px-6 sm:grid-cols-2 lg:grid-cols-6 lg:px-8">
        {isLoading ? (
          <p className="text-ink/70 text-sm leading-relaxed">
            Loading specialties...
          </p>
        ) : (
          specialties.map((specialty, index) => (
            <SpecialtyCard
              key={specialty.id}
              //   for mobile version
              className={index >= 2 ? "hidden lg:block" : ""}
              title={specialty.name}
              description={specialty.doctors_count?.toString() || ""}
              icon={specialty.icon_url || ""}
              href={`/specialties/${specialty.id}`}
            />
          ))
        )}
      </article>
    </section>
  );
}
