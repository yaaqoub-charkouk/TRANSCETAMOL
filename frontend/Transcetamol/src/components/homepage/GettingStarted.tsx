import StepsCard from "../ui/StepsCard";

export default function GettingStarted() {
  const steps = [
    {
      number: "01",
      title: "Create your account",
      description: "Sign up as a patient in under 2 minutes.",
    },
    {
      number: "02",
      title: "Find a specialist",
      description: "Browse by specialty, language, or availability.",
    },
    {
      number: "03",
      title: "Book & consult",
      description: "Get your appointment confirmed instantly.",
    },
  ];

  return (
    <section className="bg-ink w-full py-16 lg:py-24">
      <div className="mx-auto flex max-w-7xl flex-col gap-12 px-6 lg:flex-row lg:gap-16 lg:px-8">
        <div className="flex flex-col justify-center lg:w-1/3">
          <h5 className="font-heading text-primary mb-4 text-sm font-bold tracking-widest">
            GETTING STARTED
          </h5>
          <h2 className="font-heading text-4xl leading-tight font-bold text-white">
            Up and running in minutes.
          </h2>
        </div>
        <div className="flex w-full flex-col gap-10 sm:flex-row lg:w-2/3 lg:gap-12">
          {steps.map((step) => (
            <StepsCard
              key={step.number}
              number={step.number}
              title={step.title}
              description={step.description}
            />
          ))}
        </div>
      </div>
    </section>
  );
}
