import { useState, useEffect } from "react";
import { Link } from "react-router";
import type { DoctorSummary } from "../../types/index.ts";
import DoctorCard from "../cards/DoctorCard.tsx";
import { ArrowRight } from "lucide-react";

// TODO: Fetch Doctors from backend when API is ready.
export default function DoctorSection() {
  const [doctors, setDoctors] = useState<DoctorSummary[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  useEffect(() => {
    const mockDoctors: DoctorSummary[] = [
      {
        id: "d1",
        firstName: "Sarah",
        lastName: "Jenkins",
        specialtyName: "Cardiology",
        imageUrl:
          "https://images.unsplash.com/photo-1559839734-2b71ea197ec2?auto=format&fit=crop&q=80&w=600",
        rating: 4.9,
        reviewsCount: 128,
        consultationMode: "BOTH",
      },
      {
        id: "d2",
        firstName: "Marcus",
        lastName: "Chen",
        specialtyName: "Neurology",
        imageUrl:
          "https://images.unsplash.com/photo-1612349317150-e413f6a5b16d?auto=format&fit=crop&q=80&w=600",
        rating: 4.8,
        reviewsCount: 93,
        consultationMode: "ONLINE",
      },
      {
        id: "d3",
        firstName: "Elena",
        lastName: "Rodriguez",
        specialtyName: "Dermatology",
        imageUrl: "",
        rating: 5.0,
        reviewsCount: 312,
        consultationMode: "IN_PERSON",
      },
      {
        id: "d4",
        firstName: "James",
        lastName: "Wilson",
        specialtyName: "Pediatrics",
        imageUrl:
          "https://images.unsplash.com/photo-1622253692010-333f2da6031d?auto=format&fit=crop&q=80&w=600",
        rating: 4.7,
        reviewsCount: 84,
        consultationMode: "BOTH",
      },
    ];
    setTimeout(() => {
      setDoctors(mockDoctors);
      setIsLoading(false);
    }, 800);
  }, []);

  return (
    <section className="bg-canvas w-full py-16 lg:py-24">
      <article className="mx-auto max-w-7xl px-6 lg:px-8">
        <h5 className="font-heading text-primary mb-6 text-sm font-bold sm:text-sm">
          TOP RATED
        </h5>
        <div className="flex flex-wrap items-center justify-between gap-6">
          <h1 className="font-heading text-ink mb-6 justify-start text-3xl font-bold sm:text-4xl">
            Meet our featured doctors.
          </h1>
          <Link
            to="/specialties"
            className="text-primary mb-4 flex items-center justify-end gap-1 text-sm font-semibold hover:underline"
          >
            See all doctors
            <ArrowRight className="ml-1 inline h-4 w-4" />
          </Link>
        </div>
      </article>
      <article className="mx-auto grid max-w-7xl grid-cols-1 gap-6 px-6 sm:grid-cols-2 lg:grid-cols-4 lg:px-8">
        {isLoading ? (
          <p className="text-ink/70 text-sm leading-relaxed">
            Loading doctors...
          </p>
        ) : (
          doctors.map((doctor, index) => (
            <DoctorCard
              key={doctor.id}
              id={doctor.id}
              // for mobile
              className={index > 1 ? "hidden lg:block" : ""}
              firstName={doctor.firstName}
              lastName={doctor.lastName}
              specialtyName={doctor.specialtyName}
              imageUrl={doctor.imageUrl}
              rating={doctor.rating}
              reviewsCount={doctor.reviewsCount}
            />
          ))
        )}
      </article>
    </section>
  );
}
