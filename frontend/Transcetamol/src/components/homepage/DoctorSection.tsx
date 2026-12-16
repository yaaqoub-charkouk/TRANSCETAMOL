import { Link } from "react-router";
import DoctorCard from "../cards/DoctorCard.tsx";
import Button from "../ui/Button.tsx";
import Pending from "../ui/Pending.tsx";
import { usePublicDoctors } from "../../hooks/useDoctorSearch.ts";
import { ArrowRight } from "lucide-react";

export default function DoctorSection() {
  const { data, isPending, isError, isFetching, refetch } = usePublicDoctors();
  const doctors = (data ?? []).slice(0, 4);

  return (
    <section className="bg-canvas w-full py-16 lg:py-24">
      <article className="mx-auto max-w-7xl px-6 lg:px-8">
        <h5 className="font-heading text-primary mb-6 text-sm font-bold sm:text-sm">
          FEATURED DOCTORS
        </h5>
        <div className="flex flex-wrap items-center justify-between gap-6">
          <h1 className="font-heading text-ink mb-6 justify-start text-3xl font-bold sm:text-4xl">
            Meet our featured doctors.
          </h1>
          <Link
            to="/doctors"
            className="text-primary mb-4 flex items-center justify-end gap-1 text-sm font-semibold hover:underline"
          >
            See all doctors
            <ArrowRight className="ms-1 inline h-4 w-4" />
          </Link>
        </div>
      </article>
      <article className="mx-auto grid max-w-7xl grid-cols-1 gap-6 px-6 sm:grid-cols-2 lg:grid-cols-4 lg:px-8">
        {isPending ? (
          <div className="col-span-full rounded-3xl bg-white p-6 shadow-sm">
            <Pending rows={2} label="Loading featured doctors" />
          </div>
        ) : isError ? (
          <div className="col-span-full space-y-3 rounded-3xl bg-white p-6 shadow-sm">
            <p role="alert" className="text-ink/70 text-sm">
              Couldn&apos;t load featured doctors right now.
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
        ) : doctors.length === 0 ? (
          <p className="text-ink/70 col-span-full text-sm leading-relaxed">
            No doctors available right now.
          </p>
        ) : (
          doctors.map((doctor, index) => (
            <DoctorCard
              key={doctor.userId}
              userId={doctor.userId}
              // for mobile
              className={index > 1 ? "hidden lg:block" : ""}
              firstName={doctor.firstName}
              lastName={doctor.lastName}
              specialtyName={doctor.specialtyName}
              profilePictureId={doctor.profilePictureId}
              yearsExperience={doctor.yearsExperience}
              consultationMode={doctor.consultationMode}
            />
          ))
        )}
      </article>
    </section>
  );
}
