import { Link } from "react-router";
import type { Specialty } from "../../types";
import SpecialtyCard from "../ui/SpecialtyCard.tsx";
import { ArrowRight } from "lucide-react";

export default function SpecialtiesSection() {
  return (
    <section className="bg-canvas w-full py-16 lg:py-24">
      <article className="mx-auto max-w-7xl px-6 lg:px-8">
        <h5 className="font-heading text-primary mb-6 text-sm font-bold sm:text-sm">
          WHAT ARE YOU LOOKING FOR?
        </h5>
        <div className="flex flex-wrap gap-6">
          <h1 className="font-heading text-ink mb-6 text-3xl font-bold sm:text-4xl">
            Browse by specialty.
          </h1>
          <Link
            to="/specialties"
            className="text-primary text-sm font-semibold hover:underline"
          >
            View all specialties
            <ArrowRight className="ml-1 inline h-4 w-4" />
          </Link>
        </div>
      </article>
    </section>
  );
}
