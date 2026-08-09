import TestimonialCard from "../ui/TestimonialCard";

export default function TestimonialSection() {
  const testimonies = [
    {
      id: 1,
      starsNumber: 5,
      text: "I had a prescription conflict flagged by the AI before my pharmacist even noticed. Genuinely could have saved my life.",
      firstName: "Miriam",
      lastName: "L",
      role: "Patient",
      className: "bg-[#0bb29a]",
    },
    {
      id: 2,
      starsNumber: 5,
      text: "The queue management alone saves me 45 minutes a day. My patients get better care because I'm less overwhelmed.",
      firstName: "Amir",
      lastName: "K",
      role: "Cardiologist",
      className: "bg-[#a855f7]",
    },
    {
      id: 3,
      starsNumber: 5,
      text: "Finally found a GP who speaks my language and is available on weekends. The booking took 30 seconds.",
      firstName: "Pray",
      lastName: "S",
      role: "Patient",
      className: "bg-[#3b82f6]",
    },
  ];
  return (
    <section id="community" className="bg-canvas w-full py-16 lg:py-24">
      <article className="mx-auto max-w-7xl px-6 lg:px-8">
        <div className="mb-16 flex flex-col items-center text-center">
          <h5 className="font-heading text-primary mb-4 text-sm font-bold tracking-widest">
            TESTIMONIALS
          </h5>
          <h2 className="font-heading text-ink text-4xl leading-tight font-bold sm:text-5xl">
            Hear from our community
          </h2>
        </div>
        <div className="hide-scrollbar grid w-full grid-cols-1 gap-8 md:grid-cols-3">
          {testimonies.map((testimony) => (
            <TestimonialCard
              key={testimony.id}
              starsNumber={testimony.starsNumber}
              text={testimony.text}
              firstName={testimony.firstName}
              lastName={testimony.lastName}
              role={testimony.role}
              className={testimony.className}
            />
          ))}
        </div>
      </article>
    </section>
  );
}
