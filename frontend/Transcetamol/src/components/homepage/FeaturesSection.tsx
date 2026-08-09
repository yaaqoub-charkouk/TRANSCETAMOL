import { ShieldCheck, Sparkles, Clock, Lock } from "lucide-react";
import FeaturesCard from "../ui/FeaturesCard";

export default function FeaturesSection() {
  const features = [
    {
      id: 1,
      title: "Verified Doctors",
      description:
        "Every doctor is credentialed and reviewed by our medical team before joining the platform.",
      icon: <ShieldCheck className="fill-primary h-6 w-6 text-white/70" />,
    },
    {
      id: 2,
      title: "AI Health Insights",
      description:
        "Our AI assistant reviews your history and flags prescription conflicts before they happen.",
      icon: <Sparkles className="fill-primary h-6 w-6 text-white/70" />,
    },
    {
      id: 3,
      title: "On-demand Appointments",
      description:
        "Book a same-day slot or schedule ahead. No waiting rooms, no phone queues.",
      icon: <Clock className="fill-primary h-6 w-6 text-white/70" />,
    },
    {
      id: 4,
      title: "Private & Secure",
      description:
        "Your records stay encrypted and are only shared with providers you explicitly authorize.",
      icon: <Lock className="fill-primary h-6 w-6 text-white/70" />,
    },
  ];
  return (
    <section id="features" className="w-full bg-white py-16 lg:py-24">
      <article className="mx-auto max-w-7xl px-6 lg:px-8">
        <div className="mb-16 max-w-3xl">
          <h5 className="font-heading text-primary mb-6 text-sm font-bold tracking-widest sm:text-sm">
            PLATFORM FEATURES
          </h5>
          <h2 className="font-heading text-ink text-4xl leading-tight font-bold sm:text-5xl lg:text-6xl">
            Healthcare that works for you - not against you.
          </h2>
        </div>
        <div className="hide-scrollbar flex snap-x snap-mandatory gap-6 overflow-auto py-4 sm:grid sm:grid-cols-2 lg:grid-cols-4">
          {features.map((feature) => (
            <FeaturesCard
              key={feature.id}
              title={feature.title}
              description={feature.description}
              icon={feature.icon}
            />
          ))}
        </div>
      </article>
    </section>
  );
}
