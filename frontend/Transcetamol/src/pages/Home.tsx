import HeroSection from "../components/homepage/HeroSection.tsx";
import SpecialtiesSection from "../components/homepage/SpecialtiesSection.tsx";
import PublicNavbar from "../components/navigation/PublicNavbar.tsx";
import DoctorSection from "../components/homepage/DoctorSection.tsx";

export default function HomePage() {
  return (
    <div className="min-h-screen bg-[#e8ebe6] text-[#0e0f0c]">
      <PublicNavbar />
      <main>
        <HeroSection />
        <SpecialtiesSection />
        <DoctorSection />
      </main>
    </div>
  );
}
