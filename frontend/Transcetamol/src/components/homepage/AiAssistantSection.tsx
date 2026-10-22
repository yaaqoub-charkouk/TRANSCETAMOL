import { CheckCircle2 } from "lucide-react";
import type { ChatMessage } from "../features/AiChatWidget";
import AiChatWidget from "../features/AiChatWidget";

export default function AiAssistantSection() {
  const features = [
    "Predictive risk alerts",
    "Medication interaction checks",
    "Personalized care summaries",
    "Multilingual support",
  ];
  const messages: ChatMessage[] = [
    {
      id: "1",
      sender: "user",
      text: "I was just prescribed Amoxicillin for my infection.",
    },
    {
      id: "2",
      sender: "ai",
      isAlert: true,
      text: "Our records show a documented penicillin allergy. I've flagged this for your doctor's review before the prescription is finalized.",
    },
  ];

  return (
    <section className="w-full bg-white py-16 lg:py-24">
      <div className="mx-auto flex max-w-7xl flex-col items-center gap-16 px-6 lg:flex-row lg:px-8">
        <div className="flex-1 lg:pe-8">
          <h5 className="font-heading text-primary mb-4 text-sm font-bold tracking-widest">
            AI ASSISTANT
          </h5>
          <h2 className="font-heading text-ink mb-6 text-4xl leading-tight font-bold sm:text-5xl">
            A second opinion, always on standby.
          </h2>
          <p className="text-ink/70 mb-10 text-lg leading-relaxed">
            Our AI assistant reviews your history before every visit, flags
            potential issues, and helps you prepare — so you get the most out of
            your time with a doctor.
          </p>
          <ul className="space-y-5">
            {features.map((feature) => (
              <li
                key={feature}
                className="text-ink flex items-center gap-3 font-semibold"
              >
                <CheckCircle2 className="fill-primary h-6 w-6 text-white" />
                {feature}
              </li>
            ))}
          </ul>
        </div>
        <div className="w-full max-w-lg flex-1 lg:max-w-none">
          <AiChatWidget messages={messages} readOnly={true} />
        </div>
      </div>
    </section>
  );
}
