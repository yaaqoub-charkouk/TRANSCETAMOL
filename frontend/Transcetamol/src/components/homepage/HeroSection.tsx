import { useNavigate } from "react-router";
import heroImage from "../../assets/images/hero-doctor.png";
import DoctorAvatar from "../cards/DoctorAvatar.tsx";
import SearchAutocomplete from "../ui/SearchAutocomplete.tsx";
import type { DoctorPublicResponse } from "../../types/medical.ts";
import { Bot } from "lucide-react";

export default function HeroSection() {
  const navigate = useNavigate();
  return (
    <section className="bg-ink relative w-full overflow-x-clip pt-24 pb-16 lg:pt-32 lg:pb-24">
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
            <Bot className="text-primary h-6 w-6" />
            <span>AI-POWERED HEALTHCARE</span>
          </div>
          <h1 className="font-heading mb-6 text-5xl font-black tracking-tight text-white sm:text-7xl">
            Your health, understood
          </h1>
          <p className="text-border/50 mb-10 max-w-xl text-lg leading-8">
            Transcetamol connects you with verified doctors and uses AI to keep
            your care seamless, safe, and personal.
          </p>
          <SearchAutocomplete<DoctorPublicResponse>
            endpoint="/user/doctors/search"
            placeholder="Search for doctor..."
            label="Search for doctor"
            variant="hero"
            className="mb-12 w-full max-w-3xl"
            getOptionKey={(doctor) => doctor.userId}
            renderOption={(doctor) => (
              <div className="flex min-w-0 cursor-pointer items-center gap-3">
                <DoctorAvatar doctor={doctor} />
                <div className="min-w-0">
                  <p className="text-ink truncate text-sm font-semibold">
                    Dr. {doctor.firstName} {doctor.lastName}
                  </p>
                  <p className="text-ink/60 truncate text-xs">
                    {doctor.specialtyName}
                  </p>
                </div>
              </div>
            )}
            onSelect={(doctor) => navigate(`/doctors/${doctor.userId}`)}
            onSubmit={(query) => {
              navigate(
                query
                  ? `/doctors?name=${encodeURIComponent(query)}`
                  : "/doctors",
              );
            }}
          />
          <div className="grid grid-cols-2 gap-8 border-t border-white/20 pt-8 sm:grid-cols-3">
            <div className="sm:block">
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
            <div className="sm:block">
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
