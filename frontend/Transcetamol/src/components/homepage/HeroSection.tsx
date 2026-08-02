import { useState } from "react";
import heroImage from "../../assets/images/hero-doctor.png";
import aiImg from "../../assets/svg/ai.svg";
import Button from "../ui/Button.tsx";

export default function HeroSection() {
  const [searchQuery, setSearchQuery] = useState("");
  const handleSearch = () => {
    // TODO: Implement search functionality after backend is ready.
  };
  return (
    <section className="bg-ink relative w-full overflow-hidden pt-24 pb-16 lg:pt-32 lg:pb-24">
      <div className="absolute inset-0 z-0">
        <img
          src={heroImage}
          alt="Smiling doctor in consultation room"
          className="h-full w-full object-cover object-[center_35%] opacity-40"
        />
        <div className="from-ink/95 via-ink/80 absolute inset-0 bg-linear-to-r to-transparent"></div>
      </div>
      <div className="relative z-10 mx-auto max-w-7xl px-6 lg:px-8">
        <div className="max-w-2xl">
          <div className="mb-6 inline-flex items-center gap-2 rounded-full border border-white/20 bg-white/10 px-4 py-1.5 text-sm font-semibold text-white backdrop-blur-md">
            <img src={aiImg} alt="Robot icon" className="size-5 shrink-0" />
            <span>AI-POWERED HEALTHCARE</span>
          </div>
          <h1 className="font-heading mb-6 text-5xl font-black tracking-tight text-white sm:text-7xl">
            Your health, understood
          </h1>
          <p className="text-border/50 mb-10 max-w-xl text-lg leading-8">
            Transcetamol connects you with verified doctors and uses AI to keep
            your care seamless, safe, and personal.
          </p>
          <form
            className="mb-12 flex w-full max-w-3xl flex-col items-center gap-2 rounded-3xl bg-white p-2 shadow-xl sm:flex-row sm:rounded-full"
            onSubmit={(e) => {
              e.preventDefault();
              handleSearch();
            }}
            role="search"
          >
            <div className="border-border flex w-full flex-1 items-center border-b px-4 py-2 sm:border-r sm:border-b-0">
              <label htmlFor="doctor" className="sr-only">
                Search for doctor
              </label>
              <input
                type="search"
                id="doctor"
                placeholder="Search for doctor..."
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                className="text-ink placeholder:text-ink/50 w-full bg-transparent outline-none"
              />
            </div>
            <Button
              variant="primary"
              size="md"
              className="w-full sm:w-auto sm:px-8"
            >
              Search
            </Button>
          </form>
          <div className="grid grid-cols-2 gap-8 border-t border-white/20 pt-8 sm:grid-cols-3">
            <div className="hidden sm:block">
              <p className="font-heading text-3xl font-black text-white">
                12,000+
              </p>
              <span className="text-border/50 mt-3 text-sm">
                VERIFIED DOCTORS
              </span>
            </div>
            <div className="hidden sm:block">
              <p className="font-heading text-3xl font-black text-white">
                2.4M
              </p>
              <span className="text-border/50 mt-3 text-sm">
                APPOINTMENTS BOOKED
              </span>
            </div>
            <div className="hidden sm:block">
              <p className="font-heading text-3xl font-black text-white">98%</p>
              <span className="text-border/50 mt-3 text-sm">
                SATISFACTION RATE
              </span>
            </div>
          </div>
        </div>
      </div>
    </section>
  );
}
