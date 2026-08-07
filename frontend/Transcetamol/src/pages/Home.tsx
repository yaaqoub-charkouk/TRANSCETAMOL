import HeroSection from "../components/homepage/HeroSection.tsx";
import SpecialtiesSection from "../components/homepage/SpecialtiesSection.tsx";
import PublicNavbar from "../components/navigation/PublicNavbar.tsx";
import DoctorSection from "../components/homepage/DoctorSection.tsx";
import FeaturesSection from "../components/homepage/FeaturesSection.tsx";
import GettingStarted from "../components/homepage/GettingStarted.tsx";
import AiAssistantSection from "../components/homepage/AiAssistantSection.tsx";

export default function HomePage() {
  return (
    <div className="min-h-screen bg-canvas text-ink">
      <PublicNavbar />
      <main>
        <HeroSection />
        <SpecialtiesSection />
        <DoctorSection />
        <FeaturesSection />
        <GettingStarted />
        <AiAssistantSection />
      </main>
    </div>
  );
}
